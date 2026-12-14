#!/usr/bin/env bash
# 브라우저(크롬)를 막 연 직후 주소창에 천지인으로 ㅈ 키를 두 번 빠르게 쳐서 ㅊ 이 되는지 본다.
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

# 천지인만 켠다 (fold_check.sh 와 같은 순서)
open_route settings/keyboard/selection
tap_text "한국어"
toggle_card "천지인"
sleep 3
show_keyboard
open_route settings/keyboard/selection
tap_text "한국어"
toggle_card "두벌식"
sleep 3
show_keyboard
shot b01_cheonjiin

# 천지인 좌표 (1080x2400, 5칸, 기본 키 높이): ㅈㅊ = 셋째 줄 넷째 칸
JX="756 2094"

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

# 크롬을 한 번 켜서 처음 화면을 지나 둔다.
adb shell am start -W -n $CHROME/com.google.android.apps.chrome.Main -d about:blank >/dev/null
sleep 8
shot b00_chrome_first
for t in "No thanks" "No, thanks" "Accept & continue" "Got it"; do tap_text "$t" >/dev/null 2>&1 || true; done

ok=0; bad=0
for trial in 1 2 3 4 5 6; do
  adb shell am force-stop $CHROME
  sleep 1
  adb shell am start -n $CHROME/com.google.android.apps.chrome.Main -a android.intent.action.MAIN -c android.intent.category.LAUNCHER >/dev/null
  pos=""
  for i in $(seq 1 30); do
    pos=$(url_bar_pos)
    [ -n "$pos" ] && break
    sleep 0.3
  done
  if [ -z "$pos" ]; then log "trial $trial: no url bar"; shot "b_trial${trial}_nourl"; continue; fi
  adb shell input tap $pos
  sleep 0.6
  adb shell input tap $JX
  adb shell input tap $JX
  sleep 2
  txt=$(url_text)
  log "trial $trial: url_bar=$txt"
  case "$txt" in
    *ㅊ*) ok=$((ok+1));;
    *) bad=$((bad+1)); shot "b_trial${trial}_bad";;
  esac
  [ "$trial" = 1 ] && shot b_trial1
done
log "RESULT ok=$ok bad=$bad"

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
