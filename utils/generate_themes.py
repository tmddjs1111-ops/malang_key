#!/usr/bin/env python3
"""
말랑키 기본 테마를 색 토큰 하나에서 만든다.

    python3 utils/generate_themes.py                 # 스타일시트·extension.json·그라데이션 그림을 다시 쓴다
    python3 utils/generate_themes.py --check         # 다시 쓰지 않고, 파일이 지금 토큰과 같은지만 본다
    python3 utils/generate_themes.py --preview a.png # 모든 테마를 키보드 모양으로 그려 한 장에 모은다 (Pillow 필요)

테마마다 같은 규칙(글자키·기능키·엔터, 눌림, 힌트, 팝업, 스마트바)을 갖도록 손으로 고치지 말고 여기서 고친다.
과일 테마의 무늬 그림은 utils/theme_patterns.py 가 그린다 (Pillow 필요).
테마 id 는 사용자 설정(dayThemeId 등)과 저장한 내 테마(baseTheme)에 남아 있으므로 바꾸지 않는다.

키 코드는 app/src/main/kotlin/dev/malangkey/ime/text/key/KeyCode.kt 를 따른다.
(예전 테마의 key[code=-1]/key[code=-5] 는 CTRL/FN 이라 쉬프트·지우기에 먹지 않았다. 쉬프트는 -11, 지우기는 -7.)
"""

import argparse
import json
import math
import os
import sys
import zlib
import struct

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
THEME_DIR = os.path.join(ROOT, "app", "src", "main", "assets", "ime", "theme")
SCHEMA = "https://schemas.florisboard.org/snygg/v2/stylesheet"

# 기능키: 쉬프트·지우기·기호/숫자 전환·키보드 숨기기·언어(지구본)·이모지·클립보드, 일본어 자판의 옆줄 키.
# 쉼표·마침표·스페이스는 천지인 같은 격자 자판에서 글자 키 사이에 있어서 글자 키 색으로 둔다.
FN_CODES = [
    -11,    # SHIFT
    -7,     # DELETE
    -8,     # DELETE_WORD
    -201,   # VIEW_CHARACTERS (가/ABC)
    -202,   # VIEW_SYMBOLS (?123)
    -203,   # VIEW_SYMBOLS2 (1/2)
    -204,   # VIEW_NUMERIC (123)
    -205,   # VIEW_NUMERIC_ADVANCED
    -206,   # VIEW_PHONE
    -207,   # VIEW_PHONE2
    -208,   # EXIT_NUMERIC
    -212,   # IME_UI_MODE_MEDIA (이모지)
    -213,   # IME_UI_MODE_CLIPBOARD
    -227,   # LANGUAGE_SWITCH (지구본)
    -232,   # IME_HIDE_UI (⌨)
    -9701, -9702, -9703,  # 전각/반각
    -9710, -9711, -9712, -9713,  # 가나 전환
    -9714,  # JAPANESE_VIEW_NUMERIC
    -9715,  # JAPANESE_VIEW_SYMBOLS
    -9716,  # JAPANESE_SPACE (20키의 옆줄 공백 키)
    -9718,  # JAPANESE_CONVERT (変換)
]
ENTER_CODES = [10, -9717]  # ENTER, JAPANESE_ENTER
# 천지인 모음키(ㅣ ㆍ ㅡ)는 작게 보이므로 크게 그린다. (TextKeyboardLayout 이 천지인에서만 적용)
CHEONJIIN_VOWEL_SIZES = {12643: "26sp", 183: "32sp", 12641: "26sp"}

SHAPE = "rounded-corner(12dp, 12dp, 12dp, 12dp)"


# ---------------------------------------------------------------------------
# 테마 토큰
#
#   bg        판(키보드 바탕)과 스마트바. 그라데이션 테마는 그림이 깔리고, 이 색은 소프트바 자리·팝업 바탕에 쓴다.
#   key/fg    글자 키 바탕/글자
#   pressed   눌린 글자 키
#   fn/fn_fg/fn_pressed   기능키
#   accent/accent_fg/accent_pressed   엔터
#   popup     키를 누르면 뜨는 말풍선·클립보드 메뉴 바탕 (불투명)
#   border    키 외곽선 (없으면 None)
#   shadow    (높이 dp, 그림자 색)
#   gradient  그라데이션 그림 정의 (없으면 단색 테마)
# ---------------------------------------------------------------------------

LIGHT, DARK, GRADIENT, FRUIT = "light", "dark", "gradient", "fruit"


def rgba(r, g, b, a):
    return (r, g, b, a)


THEMES = [
    # ---- 밝은 테마 ----
    dict(
        ext="dev.malangkey.colors", id="vanilla", label="말랑키 바닐라 (Vanilla)", category=LIGHT,
        bg="#FCF5D6", key="#FCF5D6", fg="#311D18", pressed="#EDE4BF",
        fn="#F1E7C1", fn_fg="#311D18", fn_pressed="#E2D6A9",
        accent="#311D18", accent_fg="#FCF5D6", accent_pressed="#4A2D25",
        popup="#FFFBEA", border="#E3D7AE", shadow=("1dp", rgba(49, 29, 24, 0.10)),
    ),
    dict(
        ext="dev.malangkey.colors", id="white", label="화이트 (White)", category=LIGHT,
        bg="#F7F1E3", key="#FFFFFF", fg="#2E211C", pressed="#EDE5D3",
        fn="#E9E0CB", fn_fg="#2E211C", fn_pressed="#DCD0B5",
        accent="#5D4037", accent_fg="#FFFFFF", accent_pressed="#7A574B",
        popup="#FFFFFF", border="#E6DCC6", shadow=("1dp", rgba(46, 33, 28, 0.12)),
    ),
    dict(
        # 사진 첨부색: 라벤더 바탕 #D6CCE7, 하트 선 #2D2441, 음악 위젯 #55525D
        ext="dev.malangkey.pastel", id="lavender", label="라벤더 (Lavender)", category=LIGHT,
        bg="#D6CCE7", key="#F5F2FA", fg="#2D2441", pressed="#E4DDF0",
        fn="#C3B7DB", fn_fg="#2D2441", fn_pressed="#B1A3CF",
        accent="#55525D", accent_fg="#FFFFFF", accent_pressed="#6B6874",
        popup="#F5F2FA", border=None, shadow=("1dp", rgba(45, 36, 65, 0.14)),
    ),
    dict(
        ext="dev.malangkey.pastel", id="pink", label="파스텔 핑크", category=LIGHT,
        bg="#F9DCE4", key="#FFF7F9", fg="#4A2B36", pressed="#F6E3E9",
        fn="#F0C3D0", fn_fg="#4A2B36", fn_pressed="#E6ADBE",
        accent="#DB6A8B", accent_fg="#FFFFFF", accent_pressed="#C95A7B",
        popup="#FFF7F9", border=None, shadow=("1dp", rgba(74, 43, 54, 0.12)),
    ),
    dict(
        ext="dev.malangkey.pastel", id="peach", label="피치 (Peach)", category=LIGHT,
        bg="#FADCCB", key="#FFF8F3", fg="#4A2C22", pressed="#F6E6DB",
        fn="#F2C4AB", fn_fg="#4A2C22", fn_pressed="#E8B093",
        accent="#E0744D", accent_fg="#FFFFFF", accent_pressed="#CF6440",
        popup="#FFF8F3", border=None, shadow=("1dp", rgba(74, 44, 34, 0.12)),
    ),
    dict(
        ext="dev.malangkey.pastel", id="yellow", label="바나나 옐로우", category=LIGHT,
        bg="#FAEDB5", key="#FFFDF0", fg="#463B17", pressed="#F6EFCB",
        fn="#F0DC8A", fn_fg="#463B17", fn_pressed="#E6CF6C",
        accent="#F2C230", accent_fg="#463B17", accent_pressed="#E3B11B",
        popup="#FFFDF0", border=None, shadow=("1dp", rgba(70, 59, 23, 0.12)),
    ),
    dict(
        ext="dev.malangkey.pastel", id="mint", label="민트 그린", category=LIGHT,
        bg="#CDEBDD", key="#F5FBF8", fg="#1E3B30", pressed="#E0F1E8",
        fn="#ADDCC7", fn_fg="#1E3B30", fn_pressed="#97D0B7",
        accent="#3F9C79", accent_fg="#FFFFFF", accent_pressed="#338868",
        popup="#F5FBF8", border=None, shadow=("1dp", rgba(30, 59, 48, 0.12)),
    ),
    dict(
        ext="dev.malangkey.pastel", id="sky", label="스카이 블루", category=LIGHT,
        bg="#D0E5F7", key="#F6FAFE", fg="#1C3450", pressed="#E2EDF9",
        fn="#AFCDEB", fn_fg="#1C3450", fn_pressed="#98BEE3",
        accent="#4A8ED3", accent_fg="#FFFFFF", accent_pressed="#3B7CC0",
        popup="#F6FAFE", border=None, shadow=("1dp", rgba(28, 52, 80, 0.12)),
    ),

    # ---- 어두운 테마 ----
    dict(
        ext="dev.malangkey.colors", id="black", label="블랙 (Black)", category=DARK,
        bg="#1C1B1D", key="#2E2D31", fg="#F4F1EA", pressed="#45434A",
        fn="#252427", fn_fg="#DEDAD2", fn_pressed="#3A383E",
        accent="#F4F1EA", accent_fg="#1C1B1D", accent_pressed="#D6D2C8",
        popup="#2E2D31", border="#3D3B41", shadow=("1dp", rgba(0, 0, 0, 0.40)),
    ),
    dict(
        ext="dev.malangkey.pastel", id="chocolate", label="초콜릿 다크", category=DARK,
        bg="#3A2622", key="#533A33", fg="#FFF5E6", pressed="#68493F",
        fn="#45302A", fn_fg="#F0DFC8", fn_pressed="#5A3F37",
        accent="#FFC983", accent_fg="#3A2622", accent_pressed="#FFB65C",
        popup="#533A33", border=None, shadow=("1dp", rgba(0, 0, 0, 0.35)),
    ),
    dict(
        ext="dev.malangkey.pastel", id="lavender_night", label="라벤더 나이트 (Lavender Night)", category=DARK,
        bg="#211B30", key="#372E4C", fg="#EFEAF9", pressed="#4A3F63",
        fn="#2B2440", fn_fg="#D8CFEC", fn_pressed="#3D3456",
        accent="#B9A7E8", accent_fg="#211B30", accent_pressed="#A48DDE",
        popup="#372E4C", border=None, shadow=("1dp", rgba(0, 0, 0, 0.35)),
    ),
    dict(
        ext="dev.malangkey.pastel", id="midnight", label="미드나잇 (Midnight)", category=DARK,
        bg="#131A2B", key="#243048", fg="#E9EEF9", pressed="#33415E",
        fn="#1B2336", fn_fg="#C8D3E8", fn_pressed="#2A3650",
        accent="#86ACF5", accent_fg="#131A2B", accent_pressed="#6E98EE",
        popup="#243048", border=None, shadow=("1dp", rgba(0, 0, 0, 0.35)),
    ),

    # ---- 그라데이션 ----
    # 키는 반투명 흰색이라 그림이 비친다. 그림자는 반투명 키 아래로 비치면 지저분해서 없앤다.
    dict(
        ext="dev.malangkey.gradient", id="lavender_dream", label="라벤더 드림 (Lavender Dream)", category=GRADIENT,
        key=rgba(255, 255, 255, 0.62), fg="#33264A", pressed=rgba(255, 255, 255, 0.88),
        fn=rgba(255, 255, 255, 0.30), fn_fg="#33264A", fn_pressed=rgba(255, 255, 255, 0.60),
        accent="#8D73C8", accent_fg="#FFFFFF", accent_pressed="#7A5FB8",
        popup="#FAF6FD", border=rgba(255, 255, 255, 0.70), shadow=None,
        gradient=dict(base=("#D9CCF0", "#F7D7E4"), blobs=[
            ((0.05, 0.00), 0.75, "#CFC2EE"),
            ((0.95, 0.15), 0.60, "#F3D3EC"),
            ((0.70, 1.00), 0.70, "#FBDCE3"),
            ((0.15, 0.95), 0.55, "#E2D2F3"),
        ]),
    ),
    dict(
        ext="dev.malangkey.gradient", id="peach_sunset", label="피치 선셋 (Peach Sunset)", category=GRADIENT,
        key=rgba(255, 255, 255, 0.62), fg="#4A2A26", pressed=rgba(255, 255, 255, 0.88),
        fn=rgba(255, 255, 255, 0.30), fn_fg="#4A2A26", fn_pressed=rgba(255, 255, 255, 0.60),
        accent="#E26B59", accent_fg="#FFFFFF", accent_pressed="#D05A48",
        popup="#FFF7F3", border=rgba(255, 255, 255, 0.70), shadow=None,
        gradient=dict(base=("#FFE3C8", "#F4C3D6"), blobs=[
            ((0.00, 0.05), 0.70, "#FFE7C2"),
            ((1.00, 0.10), 0.65, "#FFCFC0"),
            ((0.30, 1.00), 0.70, "#F7C4CF"),
            ((1.00, 1.00), 0.60, "#E9C6E6"),
        ]),
    ),
    dict(
        ext="dev.malangkey.gradient", id="soda", label="소다 (Soda)", category=GRADIENT,
        key=rgba(255, 255, 255, 0.62), fg="#173447", pressed=rgba(255, 255, 255, 0.88),
        fn=rgba(255, 255, 255, 0.30), fn_fg="#173447", fn_pressed=rgba(255, 255, 255, 0.60),
        accent="#3B98C7", accent_fg="#FFFFFF", accent_pressed="#2E85B3",
        popup="#F5FBFE", border=rgba(255, 255, 255, 0.70), shadow=None,
        gradient=dict(base=("#CDEFEA", "#CFDDF8"), blobs=[
            ((0.00, 0.00), 0.70, "#C6F0E3"),
            ((1.00, 0.05), 0.65, "#CFE3FA"),
            ((0.25, 1.00), 0.65, "#D2E6FB"),
            ((0.95, 0.95), 0.55, "#DCD6F7"),
        ]),
    ),
    dict(
        ext="dev.malangkey.gradient", id="aurora", label="오로라 (Aurora)", category=GRADIENT, night=True,
        key=rgba(255, 255, 255, 0.13), fg="#EAF6F5", pressed=rgba(255, 255, 255, 0.28),
        fn=rgba(255, 255, 255, 0.06), fn_fg="#CBE3E3", fn_pressed=rgba(255, 255, 255, 0.20),
        accent="#6CD6C2", accent_fg="#0F1E2A", accent_pressed="#55C4AF",
        popup="#1D2C42", border=rgba(255, 255, 255, 0.10), shadow=None,
        gradient=dict(base=("#0F1830", "#0D1A2A"), blobs=[
            ((0.10, 0.00), 0.75, "#1A4F5F"),
            ((0.85, 0.10), 0.70, "#33296A"),
            ((0.55, 0.55), 0.55, "#1C4363"),
            ((0.05, 1.00), 0.60, "#132A40"),
            ((1.00, 1.00), 0.60, "#2A2258"),
        ]),
    ),
    dict(
        ext="dev.malangkey.gradient", id="dawn", label="새벽 (Dawn)", category=GRADIENT, night=True,
        key=rgba(255, 255, 255, 0.13), fg="#F4EDFA", pressed=rgba(255, 255, 255, 0.28),
        fn=rgba(255, 255, 255, 0.06), fn_fg="#DCD0EC", fn_pressed=rgba(255, 255, 255, 0.20),
        accent="#F2A9C6", accent_fg="#1F1733", accent_pressed="#EB91B4",
        popup="#2B2347", border=rgba(255, 255, 255, 0.10), shadow=None,
        gradient=dict(base=("#16163A", "#3B2352"), blobs=[
            ((0.00, 0.00), 0.70, "#141C42"),
            ((0.90, 0.20), 0.60, "#2E2560"),
            ((0.20, 0.95), 0.65, "#44285C"),
            ((1.00, 1.00), 0.55, "#552B58"),
        ]),
    ),

    # ---- 과일 ----
    # 판에 무늬 그림(theme_patterns.py)을 깔고, 키는 흰 바탕에 과일색 테두리. 판 색(bg)은 그림 맨 아래 색이다.
    # board_fg 는 판 위에 바로 놓이는 스마트바 아이콘·추천 글자의 색.
    dict(
        ext="dev.malangkey.fruit", id="strawberry", label="딸기 (Strawberry)", category=FRUIT, pattern="strawberry",
        board="#F46A80", board_fg="#4E0F1E",
        key="#FFF5F6", fg="#7A2234", pressed="#FFE1E7", fn="#FFD7DE", fn_fg="#7A2234", fn_pressed="#FFC2CD",
        accent="#3F9A4B", accent_fg="#FFFFFF", accent_pressed="#35863F", popup="#FFF5F6", border="#FFC9D3",
    ),
    dict(
        ext="dev.malangkey.fruit", id="watermelon", label="수박 (Watermelon)", category=FRUIT, pattern="watermelon",
        board="#FF7A80", board_fg="#5A1420",
        key="#FFF3F2", fg="#6B1F2A", pressed="#FFE0DF", fn="#FFD6D4", fn_fg="#6B1F2A", fn_pressed="#FFC2BF",
        accent="#3D9A4D", accent_fg="#FFFFFF", accent_pressed="#338541", popup="#FFF3F2", border="#FFC4C4",
    ),
    dict(
        ext="dev.malangkey.fruit", id="grape", label="포도 (Grape)", category=FRUIT, pattern="grape",
        board="#C6B1F3",
        key="#FCFAFF", fg="#3E2670", pressed="#EFE8FD", fn="#E6DBFB", fn_fg="#3E2670", fn_pressed="#D6C6F7",
        accent="#6E46C6", accent_fg="#FFFFFF", accent_pressed="#5D37B0", popup="#FCFAFF", border="#D8C8F6",
    ),
    dict(
        ext="dev.malangkey.fruit", id="peach", label="복숭아 (Peach)", category=FRUIT, pattern="peach",
        board="#FFE0D3",
        key="#FFF9F5", fg="#6B3A2E", pressed="#FFEDE5", fn="#FFD9CC", fn_fg="#6B3A2E", fn_pressed="#FFC8B7",
        accent="#DE5F55", accent_fg="#FFFFFF", accent_pressed="#C94F46", popup="#FFF9F5", border="#FFD2C3",
    ),
    dict(
        ext="dev.malangkey.fruit", id="lemon", label="레몬 (Lemon)", category=FRUIT, pattern="lemon",
        board="#FFF3B0",
        key="#FFFEF5", fg="#5A4A12", pressed="#FFF6CC", fn="#FFE98C", fn_fg="#5A4A12", fn_pressed="#FFE070",
        accent="#5A9E34", accent_fg="#FFFFFF", accent_pressed="#4C8A2B", popup="#FFFEF5", border="#F2DE84",
    ),
    dict(
        ext="dev.malangkey.fruit", id="blueberry", label="블루베리 (Blueberry)", category=FRUIT, pattern="blueberry",
        board="#CBD5F6",
        key="#F8F9FF", fg="#262E5E", pressed="#E6EAFB", fn="#DDE3FB", fn_fg="#262E5E", fn_pressed="#C9D1F5",
        accent="#4B5BB7", accent_fg="#FFFFFF", accent_pressed="#3E4DA3", popup="#F8F9FF", border="#C2CBF0",
    ),
    dict(
        ext="dev.malangkey.fruit", id="kiwi", label="키위 (Kiwi)", category=FRUIT, pattern="kiwi",
        board="#D9EFB4",
        key="#FBFFF0", fg="#2E4418", pressed="#EEF7DA", fn="#E4F4C4", fn_fg="#2E4418", fn_pressed="#D3EBA8",
        accent="#8B6B47", accent_fg="#FFFFFF", accent_pressed="#765A3B", popup="#FBFFF0", border="#D5EDAE",
    ),
    dict(
        ext="dev.malangkey.fruit", id="cherry", label="체리 (Cherry)", category=FRUIT, pattern="cherry",
        board="#FFF4E6",
        key="#FFFFFF", fg="#5B2A2A", pressed="#FBEDE5", fn="#FCE3DA", fn_fg="#5B2A2A", fn_pressed="#F7D2C6",
        accent="#E2405A", accent_fg="#FFFFFF", accent_pressed="#CC3149", popup="#FFFFFF", border="#F4D9C6",
    ),
    dict(
        ext="dev.malangkey.fruit", id="mint_choco", label="민트초코 (Mint Choco)", category=FRUIT, pattern="mint_choco",
        board="#A9E7D2",
        key="#F3FFF9", fg="#3B2A22", pressed="#DDF6EC", fn="#5A3A2C", fn_fg="#C3F5E2", fn_pressed="#6E4A39",
        accent="#4A2C21", accent_fg="#C3F5E2", accent_pressed="#5E3A2C", popup="#F3FFF9", border="#8FD8BD",
    ),
]

# 과일 테마 공통: 키 테두리 1.5dp, 불투명한 키 아래 옅은 그림자.
for _t in THEMES:
    if _t.get("pattern"):
        _t.setdefault("border_width", "1.5dp")
        _t.setdefault("shadow", ("1dp", rgba(0, 0, 0, 0.12)))

# 예전부터 팩에 있던 테마. 앱의 테마 목록에는 없지만, 예전에 고른 사람의 설정이 깨지지 않게 남긴다. (파일은 건드리지 않는다)
LEGACY = {
    "dev.malangkey.colors": [
        ("red", "레드 (Red)"), ("orange", "오렌지 (Orange)"), ("yellow", "옐로우 (Yellow)"),
        ("green", "그린 (Green)"), ("blue", "블루 (Blue)"), ("indigo", "네이비 (Indigo)"), ("purple", "퍼플 (Purple)"),
    ],
}

PACKS = {
    "dev.malangkey.colors": dict(
        title="말랑키 기본 색상 테마",
        description="말랑키의 기본 색상 테마 패키지입니다.",
        order=["vanilla", "white", "black", "red", "orange", "yellow", "green", "blue", "indigo", "purple"],
    ),
    "dev.malangkey.pastel": dict(
        title="말랑키 파스텔 테마",
        description="말랑키의 파스텔·다크 색상 테마 패키지입니다.",
        order=["lavender", "pink", "peach", "yellow", "mint", "sky", "chocolate", "lavender_night", "midnight"],
    ),
    "dev.malangkey.gradient": dict(
        title="말랑키 그라데이션 테마",
        description="부드러운 그라데이션 배경을 깐 말랑키 테마 패키지입니다.",
        order=["lavender_dream", "peach_sunset", "soda", "aurora", "dawn"],
    ),
    "dev.malangkey.fruit": dict(
        title="말랑키 과일 테마",
        description="딸기·수박·포도처럼 귀여운 과일 무늬를 깐 말랑키 테마 패키지입니다.",
        order=["strawberry", "watermelon", "grape", "peach", "lemon", "blueberry", "kiwi", "cherry", "mint_choco"],
    ),
}


# ---------------------------------------------------------------------------
# 색 다루기
# ---------------------------------------------------------------------------

def parse(c):
    """'#RRGGBB' 또는 (r, g, b, a) → (r, g, b, a)"""
    if isinstance(c, tuple):
        return c
    c = c.lstrip("#")
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), 1.0)


def css(c):
    """Snygg 가 읽는 색 글자. 불투명하면 #RRGGBB, 아니면 rgba(r, g, b, a)."""
    r, g, b, a = parse(c)
    if a >= 1.0:
        return "#%02X%02X%02X" % (r, g, b)
    alpha = ("%.3f" % a).rstrip("0").rstrip(".")
    if alpha in ("", "0"):
        alpha = "0"
    return "rgba(%d, %d, %d, %s)" % (r, g, b, alpha)


def over(top, bottom):
    """top 을 불투명한 bottom 위에 얹은 색."""
    r1, g1, b1, a = parse(top)
    r2, g2, b2, _ = parse(bottom)
    return (round(r1 * a + r2 * (1 - a)), round(g1 * a + g2 * (1 - a)), round(b1 * a + b2 * (1 - a)), 1.0)


def with_alpha(c, alpha):
    r, g, b, a = parse(c)
    return (r, g, b, round(a * alpha, 3))


def luminance(c):
    r, g, b, _ = parse(c)

    def ch(v):
        v /= 255
        return v / 12.92 if v <= 0.03928 else ((v + 0.055) / 1.055) ** 2.4

    return 0.2126 * ch(r) + 0.7152 * ch(g) + 0.0722 * ch(b)


def contrast(a, b):
    la, lb = luminance(a), luminance(b)
    hi, lo = max(la, lb), min(la, lb)
    return (hi + 0.05) / (lo + 0.05)


# ---------------------------------------------------------------------------
# 스타일시트
# ---------------------------------------------------------------------------

def stylesheet(t):
    is_gradient = t.get("gradient") is not None
    is_pattern = t.get("pattern") is not None
    has_picture = is_gradient or is_pattern
    hint = with_alpha(t["fg"], 0.55)
    defines = {
        # --bg 는 키 팝업 말풍선 등 불투명해야 하는 곳의 바탕에도 쓴다 (FlorisImeTheme 의 팝업 기본값).
        "--bg": css(t["bg"]),
        "--key-bg": css(t["key"]),
        "--key-fg": css(t["fg"]),
        "--key-bg-pressed": css(t["pressed"]),
        "--fn-bg": css(t["fn"]),
        "--fn-fg": css(t["fn_fg"]),
        "--fn-bg-pressed": css(t["fn_pressed"]),
        "--action-bg": css(t["accent"]),
        "--action-fg": css(t["accent_fg"]),
        "--action-bg-pressed": css(t["accent_pressed"]),
        "--popup-bg": css(t["popup"]),
        "--hint-fg": css(hint),
        # 판 위에 바로 놓이는 스마트바 아이콘·추천 글자·패널 글자의 색
        "--board-fg": css(t.get("board_fg", t["fg"])),
        "--shape": SHAPE,
    }
    s = {"$schema": SCHEMA, "@defines": defines}

    window = {"background": "var(--bg)", "foreground": "var(--board-fg)"}
    if is_gradient:
        window["background-image"] = "uri(`flex:/images/%s.png`)" % t["id"]
        # 그림을 키보드 크기에 맞춰 늘린다. 그라데이션이라 늘려도 티가 나지 않고, 위아래 끝 색이 늘 보인다.
        window["content-scale"] = "fill-bounds"
    elif is_pattern:
        window["background-image"] = "uri(`flex:/images/%s.png`)" % t["id"]
        # 무늬는 늘리면 찌그러지므로 비율을 지켜 채우고 넘치는 쪽을 자른다. 그림이 가로로 넓어서
        # 휴대폰에서는 높이에 맞춰지고(위·아래 장식이 보임) 양옆이 잘린다.
        window["content-scale"] = "crop"
    s["window"] = window
    s["keyboard"] = {"background": "transparent" if has_picture else "var(--bg)"}

    key = {
        "background": "var(--key-bg)",
        "foreground": "var(--key-fg)",
        "font-size": "20sp",
        "shape": "var(--shape)",
    }
    if t.get("border"):
        key["border-width"] = t.get("border_width", "1dp")
        key["border-color"] = css(t["border"])
    if t.get("shadow"):
        key["shadow-elevation"] = t["shadow"][0]
        key["shadow-color"] = css(t["shadow"][1])
    else:
        key["shadow-elevation"] = "0dp"
    s["key"] = key
    s["key:pressed"] = {"background": "var(--key-bg-pressed)"}

    for code, size in CHEONJIIN_VOWEL_SIZES.items():
        s["key[code=%d]" % code] = {"font-size": size}
    s["key[code=32]"] = {"background": "var(--key-bg)", "foreground": "var(--key-fg)"}
    for code in FN_CODES:
        s["key[code=%d]" % code] = {"background": "var(--fn-bg)", "foreground": "var(--fn-fg)"}
    for code in ENTER_CODES:
        s["key[code=%d]" % code] = {"background": "var(--action-bg)", "foreground": "var(--action-fg)"}
    for code in FN_CODES:
        s["key[code=%d]:pressed" % code] = {"background": "var(--fn-bg-pressed)"}
    for code in ENTER_CODES:
        s["key[code=%d]:pressed" % code] = {"background": "var(--action-bg-pressed)"}

    s["key-hint"] = {"font-size": "12sp", "foreground": "var(--hint-fg)"}
    # 말풍선의 글꼴 크기·모양·테두리는 FlorisImeTheme 이 채운다. 바탕은 키처럼 밝게 (반투명 키 테마도 불투명하게).
    s["key-popup-box"] = {"background": "var(--popup-bg)", "foreground": "var(--key-fg)"}

    s["smartbar"] = {"background": "transparent" if has_picture else "var(--bg)"}
    for element in [
        "smartbar-action-key", "smartbar-action-tile", "smartbar-action-tile-icon", "smartbar-action-tile-text",
        "smartbar-shared-actions-toggle", "smartbar-extended-actions-toggle",
    ]:
        s[element] = {"foreground": "var(--board-fg)"}
    s["smartbar-candidate-word"] = {"foreground": "var(--board-fg)", "padding": "10dp 0dp", "margin": "4dp"}

    s["clipboard-item-popup"] = {
        "background": "var(--popup-bg)", "foreground": "var(--key-fg)", "shape": "var(--shape)", "shadow-elevation": "4dp",
    }
    s["clipboard-item-actions"] = {
        "background": "var(--popup-bg)", "foreground": "var(--key-fg)", "shape": "var(--shape)", "shadow-elevation": "4dp",
    }
    for element in ["clipboard-item-action", "clipboard-item-action-icon", "clipboard-item-action-text"]:
        s[element] = {"foreground": "var(--key-fg)"}
    return s


def is_night(t):
    return t.get("night", t["category"] == DARK)


def extension_json(ext_id):
    pack = PACKS[ext_id]
    by_id = {t["id"]: t for t in THEMES if t["ext"] == ext_id}
    legacy = dict(LEGACY.get(ext_id, []))
    themes = []
    for theme_id in pack["order"]:
        if theme_id in by_id:
            t = by_id[theme_id]
            label, night = t["label"], is_night(t)
        else:
            label, night = legacy[theme_id], False
        themes.append({
            "id": theme_id,
            "label": label,
            "authors": ["Malang Key"],
            "isNight": night,
            "stylesheet": "stylesheets/%s.json" % theme_id,
        })
    return {
        "$": "ime.extension.theme",
        "meta": {
            "id": ext_id,
            "version": "2.0.0",
            "title": pack["title"],
            "description": pack["description"],
            "maintainers": ["Malang Key"],
            "license": "apache-2.0",
        },
        "themes": themes,
    }


def dump(obj):
    return json.dumps(obj, ensure_ascii=False, indent=2) + "\n"


# ---------------------------------------------------------------------------
# 그라데이션 그림 (작게 만들고 키보드가 늘려 그린다. 늘릴 때 부드럽게 이어 그리므로 작아도 된다)
# ---------------------------------------------------------------------------

GRADIENT_SIZE = (120, 90)
# 그림 아래쪽 이만큼은 한 가지 색(바닥색)으로 모은다. 그림은 소프트바 위에서 끝나고 소프트바 자리는
# 창 바탕색(= 바닥색)으로 칠해지므로, 이렇게 해야 경계 없이 이어진다.
GRADIENT_FLOOR_FADE = 0.16


def _raw_gradient(g, size):
    w, h = size
    top, bottom = parse(g["base"][0]), parse(g["base"][1])
    blobs = [((x, y), radius, parse(color)) for (x, y), radius, color in g["blobs"]]
    rows = []
    for j in range(h):
        v = j / (h - 1)
        row = []
        for i in range(w):
            u = i / (w - 1)
            # 위에서 아래로 바탕을 섞고, 그 위에 부드러운 색 덩어리를 얹는다.
            t = v * v * (3 - 2 * v)
            c = [top[k] * (1 - t) + bottom[k] * t for k in range(3)]
            for (bx, by), radius, color in blobs:
                # 키보드는 가로로 넓어서 가로 거리를 줄여 덩어리가 둥글게 보이게 한다.
                d = math.hypot((u - bx) * (w / h) * 0.75, v - by) / radius
                if d < 1:
                    a = (1 - d * d) ** 2
                    c = [c[k] * (1 - a) + color[k] * a for k in range(3)]
            row.append(c)
        rows.append(row)
    return rows


def gradient_floor(g, size=GRADIENT_SIZE):
    """그림 맨 아래 줄의 평균색. 창 바탕색(소프트바 자리)으로 쓴다."""
    last = _raw_gradient(g, size)[-1]
    return tuple(round(sum(px[k] for px in last) / len(last)) for k in range(3)) + (1.0,)


def gradient_pixels(g, size=GRADIENT_SIZE):
    w, h = size
    rows = _raw_gradient(g, size)
    floor = gradient_floor(g, size)
    out = []
    for j, row in enumerate(rows):
        v = j / (h - 1)
        f = max(0.0, (v - (1 - GRADIENT_FLOOR_FADE)) / GRADIENT_FLOOR_FADE)
        f = f * f * (3 - 2 * f)
        out.append([
            tuple(max(0, min(255, round(px[k] * (1 - f) + floor[k] * f))) for k in range(3))
            for px in row
        ])
    return out


def png_bytes(rows):
    """Pillow 없이 RGB PNG 를 만든다. (돌릴 때마다 같은 바이트가 나와서 --check 로 비교할 수 있다)"""
    h, w = len(rows), len(rows[0])
    raw = b"".join(b"\x00" + bytes(v for px in row for v in px) for row in rows)

    def chunk(kind, data):
        body = kind + data
        return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 2, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    return png


# 그라데이션 테마의 판 색(bg)은 그림 바닥색으로 정한다.
for _t in THEMES:
    if _t.get("gradient"):
        _t["bg"] = css(gradient_floor(_t["gradient"]))


# ---------------------------------------------------------------------------
# 파일 쓰기 / 확인
# ---------------------------------------------------------------------------

_PATTERN_IMAGES = {}


def pattern_image(t):
    """과일 테마 무늬 그림 (Pillow Image). 판 색(bg)도 그림 맨 아래 색으로 정한다."""
    if t["id"] not in _PATTERN_IMAGES:
        import theme_patterns
        img = theme_patterns.render(t["pattern"], t["board"])
        _PATTERN_IMAGES[t["id"]] = img
        t["bg"] = css(theme_patterns.floor_color(img) + (1.0,))
    return _PATTERN_IMAGES[t["id"]]


def pattern_png(t):
    """무늬 그림 PNG. 색이 256가지 이하면 손실 없는 팔레트 PNG 로 저장해 크기를 줄인다."""
    import io
    from PIL import Image, ImageChops
    img = pattern_image(t)
    if img.getcolors(maxcolors=256) is not None:
        palette = img.quantize(colors=256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
        if ImageChops.difference(img, palette.convert("RGB")).getbbox() is None:
            img = palette
    buf = io.BytesIO()
    img.save(buf, format="PNG", optimize=True)
    return buf.getvalue()


def outputs():
    """(경로, 내용 바이트) 목록. 무늬 그림은 Pillow 버전에 따라 바이트가 달라질 수 있어 따로 돌려준다."""
    files = []
    for t in THEMES:
        if t.get("pattern"):
            pattern_image(t)  # bg 를 먼저 정한다
        path = os.path.join(THEME_DIR, t["ext"], "stylesheets", t["id"] + ".json")
        files.append((path, dump(stylesheet(t)).encode()))
        if t.get("gradient"):
            path = os.path.join(THEME_DIR, t["ext"], "images", t["id"] + ".png")
            files.append((path, png_bytes(gradient_pixels(t["gradient"]))))
    for ext_id in PACKS:
        files.append((os.path.join(THEME_DIR, ext_id, "extension.json"), dump(extension_json(ext_id)).encode()))
    return files


def pattern_outputs():
    return [(os.path.join(THEME_DIR, t["ext"], "images", t["id"] + ".png"), t) for t in THEMES if t.get("pattern")]


def check_contrast():
    """글자가 잘 읽히는지 본다. 반투명 키는 판 위에 얹은 색으로 재고, 그라데이션은 가장 나쁜 곳을 잰다."""
    problems = []
    for t in THEMES:
        if t.get("gradient"):
            boards = {px + (1.0,) for row in gradient_pixels(t["gradient"]) for px in row}
        elif t.get("pattern"):
            boards = {parse(t["board"])}  # 과일 테마의 키는 불투명하다
        else:
            boards = {parse(t["bg"])}
        # 반투명 유리 키는 아래 그림에 따라 대비가 달라져서, 가장 나쁜 곳에서 AA(4.5) 를 넘으면 된다.
        pairs = [
            ("key", t["key"], t["fg"], 4.5 if t.get("gradient") else 7.0),
            ("fn", t["fn"], t["fn_fg"], 4.5),
            ("enter", t["accent"], t["accent_fg"], 3.0),
        ]
        for name, back, front, need in pairs:
            ratio = min(contrast(over(back, board), front) for board in boards)
            if ratio < need:
                problems.append("%s/%s %s: %.2f < %.1f" % (t["ext"], t["id"], name, ratio, need))
        # 스마트바 아이콘·추천 글자는 판(무늬 테마는 무늬 바탕색) 위에 바로 놓인다.
        board = (t["board"] if "board" in t else t["bg"]) if not t.get("gradient") else None
        if board is not None:
            ratio = contrast(board, t.get("board_fg", t["fg"]))
            if ratio < 4.5:
                problems.append("%s/%s board text: %.2f < 4.5" % (t["ext"], t["id"], ratio))
    return problems


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", action="store_true", help="파일을 쓰지 않고 지금 파일과 같은지 확인한다")
    ap.add_argument("--preview", metavar="PNG", help="모든 테마의 키보드 미리보기를 그린다")
    args = ap.parse_args()

    problems = check_contrast()
    for p in problems:
        print("contrast:", p)

    if args.preview:
        render_preview(args.preview)
        return

    stale = []
    for path, data in outputs():
        old = open(path, "rb").read() if os.path.exists(path) else None
        if old == data:
            continue
        stale.append(os.path.relpath(path, ROOT))
        if not args.check:
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, "wb") as f:
                f.write(data)
    # 무늬 그림은 Pillow 로 그려서 버전마다 바이트가 조금씩 다를 수 있다. --check 는 있는지만 보고,
    # 쓸 때는 늘 새로 그린다.
    for path, t in pattern_outputs():
        if args.check:
            if not os.path.exists(path):
                stale.append(os.path.relpath(path, ROOT))
            continue
        data = pattern_png(t)
        old = open(path, "rb").read() if os.path.exists(path) else None
        if old != data:
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, "wb") as f:
                f.write(data)
            stale.append(os.path.relpath(path, ROOT))
    if args.check:
        if stale or problems:
            for p in stale:
                print("stale:", p)
            sys.exit(1)
        print("themes up to date")
    else:
        for p in stale:
            print("wrote", p)


# ---------------------------------------------------------------------------
# 미리보기 (디자인 확인용)
# ---------------------------------------------------------------------------

def render_preview(out):
    from PIL import Image, ImageDraw, ImageFont

    font_dir = os.path.join(ROOT, "app", "src", "main", "res", "font")
    f_key = ImageFont.truetype(os.path.join(font_dir, "pretendard.ttf"), 34)
    f_small = ImageFont.truetype(os.path.join(font_dir, "pretendard.ttf"), 22)
    f_hint = ImageFont.truetype(os.path.join(font_dir, "pretendard.ttf"), 17)
    f_title = ImageFont.truetype(os.path.join(font_dir, "jua.ttf"), 40)

    W, KH, GAP, SB = 720, 92, 10, 70
    rows = [
        [("ㅂ", "1"), ("ㅈ", "2"), ("ㄷ", "3"), ("ㄱ", "4"), ("ㅅ", "5"), ("ㅛ", "6"), ("ㅕ", "7"), ("ㅑ", "8"), ("ㅐ", "9"), ("ㅔ", "0")],
        [("ㅁ", ""), ("ㄴ", ""), ("ㅇ", ""), ("ㄹ", ""), ("ㅎ", ""), ("ㅗ", ""), ("ㅓ", ""), ("ㅏ", ""), ("ㅣ", "")],
        [("⇧", "fn"), ("ㅋ", ""), ("ㅌ", ""), ("ㅊ", ""), ("ㅍ", ""), ("ㅠ", ""), ("ㅜ", ""), ("ㅡ", ""), ("⌫", "fn")],
        [("?123", "fn"), (",", ""), ("한국어", "space"), (".", ""), ("↵", "enter")],
    ]
    H = SB + 4 * KH + 5 * GAP + 30

    def kb(t):
        img = Image.new("RGB", (W, H), parse(t["bg"])[:3])
        if t.get("gradient"):
            g = gradient_pixels(t["gradient"])
            small = Image.new("RGB", GRADIENT_SIZE)
            small.putdata([px for row in g for px in row])
            img = small.resize((W, H - 30), Image.BILINEAR)
            full = Image.new("RGB", (W, H), parse(t["bg"])[:3])
            full.paste(img, (0, 0))
            img = full
        img = img.convert("RGBA")
        layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(layer)
        fg = parse(t["fg"])
        # 스마트바 아이콘 자리
        for i, x in enumerate([40, 120, 200, 280, 360]):
            d.rounded_rectangle([x, 22, x + 30, 52], 8, outline=fg[:3] + (200,), width=3)
        y = SB
        for r, row in enumerate(rows):
            weights = []
            for label, kind in row:
                weights.append({"space": 4.0, "enter": 1.5}.get(kind, 1.5 if kind == "fn" else 1.0))
            if r == 1:
                pad = (W - GAP) / 10 / 2
            else:
                pad = 0
            unit = (W - 2 * pad - GAP * (len(row) + 1)) / sum(weights)
            x = pad + GAP
            for (label, kind), wgt in zip(row, weights):
                kw = unit * wgt
                if kind == "fn":
                    bgc, fgc = t["fn"], t["fn_fg"]
                elif kind == "enter":
                    bgc, fgc = t["accent"], t["accent_fg"]
                else:
                    bgc, fgc = t["key"], t["fg"]
                bc = parse(bgc)
                box = [x, y, x + kw, y + KH]
                if t.get("shadow"):
                    sc = parse(t["shadow"][1])
                    d.rounded_rectangle([x, y + 2, x + kw, y + KH + 2], 14, fill=sc[:3] + (int(sc[3] * 255),))
                d.rounded_rectangle(box, 14, fill=bc[:3] + (int(bc[3] * 255),))
                if t.get("border"):
                    brc = parse(t["border"])
                    d.rounded_rectangle(box, 14, outline=brc[:3] + (int(brc[3] * 255),), width=2)
                fc = parse(fgc)
                font = f_small if kind in ("space", "fn") and len(label) > 1 else f_key
                d.text((x + kw / 2, y + KH / 2), label, fill=fc[:3] + (255,), font=font, anchor="mm")
                if kind not in ("fn", "enter", "space") and kind:
                    hc = with_alpha(t["fg"], 0.55)
                    d.text((x + kw - 10, y + 8), kind, fill=hc[:3] + (int(hc[3] * 255),), font=f_hint, anchor="rt")
                x += kw + GAP
            y += KH + GAP
        return Image.alpha_composite(img, layer).convert("RGB")

    cols = 3
    titled = []
    for t in THEMES:
        k = kb(t)
        card = Image.new("RGB", (W, H + 70), (250, 247, 240))
        cd = ImageDraw.Draw(card)
        cd.text((10, 14), "%s  ·  %s" % (t["label"].split(" (")[0], t["category"]), fill=(49, 29, 24), font=f_title)
        card.paste(k, (0, 70))
        titled.append(card)
    rows_n = (len(titled) + cols - 1) // cols
    sheet = Image.new("RGB", (cols * (W + 30) + 30, rows_n * (H + 100) + 30), (250, 247, 240))
    for i, c in enumerate(titled):
        sheet.paste(c, (30 + (i % cols) * (W + 30), 30 + (i // cols) * (H + 100)))
    sheet.save(out)
    print("preview:", out)


if __name__ == "__main__":
    main()
