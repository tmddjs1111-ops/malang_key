#!/usr/bin/env bash
# 브라우저(크롬)를 막 연 직후 주소창에서 한글 자판 4개(두벌식·천지인·연타형·획추가형)로 앞 글자와 합쳐지는 입력을 쳐서,
# 보통 입력칸(연락처)에서 친 결과와 같은지 본다.
# 커밋 메시지에 [emu-browser] 가 있으면 build_apk.yml 이 돌린다. 여러 번 되풀이해 결과를 log.txt 에 남긴다.
set -u
source "$(dirname "$0")/lib.sh"

CHROME=com.android.chrome
if ! adb shell pm path $CHROME | grep -q package; then
  log "NO CHROME on this image"
  adb shell pm list packages | grep -i -E "browser|chrome|webview" | tee -a "$OUT/log.txt"
  exit 0
fi
# 첫 실행 안내 화면을 건너뛴다.
adb shell 'echo "_ --disable-fre --no-default-browser-check --no-first-run" > /data/local/tmp/chrome-command-line'
adb shell am set-debug-app --persistent $CHROME

# 자판 선택 화면에서 이름에 [1]이 들어 있는 카드의 체크 칸을 누른다. (fold_check.sh 와 같음)
toggle_card() {
  read x1 y1 x2 y2 <<< "$(bounds_contains "$1")"
  if [ -n "${y2:-}" ]; then
    if [ "$x1" -lt 540 ]; then x=468; else x=1008; fi
    log "toggle card '$1' at $x $(((y1 + y2) / 2))"
    adb shell input tap $x $(((y1 + y2) / 2))
    sleep 2
  else
    log "NOT FOUND card: '$1'"
  fi
}

install_and_enable
open_route settings/about/input-lab
tap_text "진단 기록 켜기"

url_bar_pos() {
  dump_ui
  python3 - <<'PY'
import re, xml.etree.ElementTree as ET
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    raise SystemExit
for n in root.iter('node'):
    rid = n.get('resource-id') or ''
    if rid.endswith('url_bar') or rid.endswith('search_box_text') or rid.endswith('search_box'):
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
        print((x1 + x2) // 2, (y1 + y2) // 2)
        break
PY
}

url_text() {
  dump_ui
  python3 - <<'PY'
import xml.etree.ElementTree as ET
root = ET.parse('/tmp/ui.xml').getroot()
for n in root.iter('node'):
    if (n.get('resource-id') or '').endswith('url_bar'):
        print(repr(n.get('text')))
        break
PY
}

# 자판마다 '앞 글자와 합쳐지는' 입력을 친다. 좌표는 1080x2400, 기본 키 높이 기준.
#   두벌식  : ㄱ ㅏ        → 가
#   천지인  : ㅈㅊ ㅈㅊ    → ㅊ
#   연타형  : ㅈㅊ ㅈㅊ    → ㅊ
#   획추가형: ㄱ 획        → ㅋ
seq_for() {
  case $1 in
    두벌식)   echo "378,1856 862,1974";;
    천지인)   echo "756,2094 756,2094";;
    연타형)   echo "324,2214 324,2214";;
    획추가형) echo "324,1856 324,2214";;
  esac
}
type_seq() { for xy in $1; do adb shell input tap ${xy/,/ }; done; }

edit_text() {
  dump_ui
  python3 - <<'PY'
import xml.etree.ElementTree as ET
root = ET.parse('/tmp/ui.xml').getroot()
for n in root.iter('node'):
    if n.get('class') == 'android.widget.EditText' and n.get('focused') == 'true':
        print(repr(n.get('text')))
        break
PY
}

# 한 자판만 켜 둔 상태에서: 보통 입력칸(연락처)에서 친 결과를 기준으로 삼고, 크롬을 막 연 직후 주소창 결과와 비교한다.
test_layout() {
  name=$1
  seq=$(seq_for "$name")
  show_keyboard
  shot "b_${name}_keyboard"
  type_seq "$seq"
  sleep 1.5
  want=$(edit_text)
  shot "b_${name}_reference"
  log "[$name] reference (contacts) = $want"
  ok=0; bad=0
  for trial in 1 2 3 4; do
    adb shell am force-stop $CHROME
    sleep 1
    adb shell am start -n $CHROME/com.google.android.apps.chrome.Main -a android.intent.action.MAIN -c android.intent.category.LAUNCHER >/dev/null
    pos=""
    for i in $(seq 1 30); do
      pos=$(url_bar_pos)
      [ -n "$pos" ] && break
      sleep 0.3
    done
    if [ -z "$pos" ]; then log "[$name] trial $trial: no url bar"; continue; fi
    adb shell input tap $pos
    sleep 0.8
    type_seq "$seq"
    sleep 2
    got=$(url_text)
    if [ "$got" = "$want" ]; then ok=$((ok+1)); r=OK; else bad=$((bad+1)); r=BAD; shot "b_${name}_trial${trial}_bad"; fi
    log "[$name] trial $trial: url_bar=$got $r"
  done
  log "[$name] RESULT ok=$ok bad=$bad (want $want)"
  echo "$name ok=$ok bad=$bad want=$want" >> "$OUT/summary.txt"
}

# 크롬을 한 번 켜서 처음 화면을 지나 둔다.
adb shell am start -W -n $CHROME/com.google.android.apps.chrome.Main -d about:blank >/dev/null
sleep 8
shot b00_chrome_first

# 1) 두벌식 (처음 설치하면 두벌식만 켜져 있다)
test_layout 두벌식

# 2) 그다음 자판을 켜고 앞 자판을 끈다. (fold_check.sh 처럼 화면을 새로 열어 가며 누른다)
prev=두벌식
for next in 천지인 연타형 획추가형; do
  open_route settings/keyboard/selection
  tap_text "한국어"
  toggle_card "$next"
  sleep 3
  show_keyboard
  open_route settings/keyboard/selection
  tap_text "한국어"
  toggle_card "$prev"
  sleep 3
  test_layout "$next"
  prev=$next
done
cat "$OUT/summary.txt" | tee -a "$OUT/log.txt"

adb shell input keyevent KEYCODE_BACK
open_route settings/about/input-lab
shot b99_diagnostics
# 진단 기록 글을 화면 정보에서 그대로 꺼내 남긴다.
for i in 1 2 3 4 5 6 7 8; do
  dump_ui
  python3 - <<'PY' >> "$OUT/diag.txt"
import xml.etree.ElementTree as ET
root = ET.parse('/tmp/ui.xml').getroot()
for n in root.iter('node'):
    t = n.get('text') or ''
    if 'CHAR' in t or 'SEL ' in t or 'START' in t:
        print(t)
PY
  adb shell input swipe 540 1900 540 900 400
  sleep 1
done
adb logcat -d | grep -E "FATAL EXCEPTION|ANR in dev.malangkey" -A 25 > "$OUT/fatal_log.txt" 2>&1
log "done"
