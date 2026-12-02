"""
과일 테마의 배경 무늬 그림. utils/generate_themes.py 가 부른다. (Pillow 필요)

그림은 키보드(스마트바 + 자판) 한 장 크기다. 높이를 266dp 로 보고 1dp = U px 로 그리며,
가로는 높이의 2배로 넉넉히 그린다. 테마는 content-scale: crop 으로 깔아서 휴대폰에서는 높이에 맞추고
양옆을 잘라 쓴다. 무늬가 늘어나 찌그러지지 않고, 위(꼭지·덩굴)와 아래(껍질) 장식은 늘 보인다.

스마트바 아이콘 뒤(위쪽 46dp)는 무늬를 비워 아이콘이 잘 보이게 한다.
"""

import math
import random

from PIL import Image, ImageDraw, ImageFilter

U = 3                # 1dp 의 px
IH = 266 * U         # 그림 높이 = 스마트바 + 자판
IW = 2 * IH          # 그림 너비 (가로가 넓은 화면을 위해 넉넉히)
SB = 46 * U          # 스마트바 띠


def hx(c, a=255):
    c = c.lstrip("#")
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), a)


def scatter(rng, spacing, jitter=0.35, top=None, bottom=IH):
    """엇갈린 격자에 흔들림을 준 점들. [top] 위(스마트바 띠)는 비운다."""
    top = SB - 4 * U if top is None else top
    pts = []
    for r in range(int(bottom / spacing) + 2):
        for c in range(int(IW / spacing) + 2):
            x = (c + (0.5 if r % 2 else 0)) * spacing + rng.uniform(-jitter, jitter) * spacing
            y = r * spacing * 0.9 + rng.uniform(-jitter, jitter) * spacing
            if top < y < bottom + spacing:
                pts.append((x, y))
    return pts


def seed(d, x, y, size, color, angle):
    """물방울 모양 씨앗."""
    pts = []
    ca, sa = math.cos(angle), math.sin(angle)
    for i in range(24):
        t = i / 24 * 2 * math.pi
        px = size * 0.42 * (1 - 0.35 * math.sin(t)) * math.cos(t)
        py = size * 0.62 * math.sin(t)
        pts.append((x + px * ca - py * sa, y + px * sa + py * ca))
    d.polygon(pts, fill=color)


# ---------------------------------------------------------------- 과일별 무늬

def strawberry(img):
    d = ImageDraw.Draw(img)
    rng = random.Random(3)
    for x, y in scatter(rng, 21 * U):
        seed(d, x, y, 5.2 * U, hx("#FFE59A", 235), rng.uniform(-0.5, 0.5))
    # 위쪽 꼭지: 둥근 잎을 가장자리에 늘어놓는다
    n = round(IW / (27.7 * U))
    for i in range(n):
        cx = (i + 0.5) * IW / n
        r = 13 * U
        d.ellipse([cx - r * 1.05, -r * 1.25, cx + r * 1.05, r * 0.72], fill=hx("#5DBB63"))
        d.ellipse([cx - r * 0.3, -r * 0.6, cx + r * 0.3, r * 0.35], fill=hx("#4CA552"))


def watermelon(img):
    d = ImageDraw.Draw(img)
    rng = random.Random(7)
    for x, y in scatter(rng, 34 * U, jitter=0.3, bottom=IH - 30 * U):
        seed(d, x, y, 8.5 * U, hx("#2A2523", 240), rng.uniform(-0.35, 0.35))
    # 아래쪽 껍질: 흰 속껍질 → 연두 → 초록 줄무늬
    y0 = IH - 22 * U
    d.rectangle([0, y0 - 6 * U, IW, y0], fill=hx("#F3FBE6"))
    d.rectangle([0, y0, IW, y0 + 6 * U], fill=hx("#B8E39E"))
    d.rectangle([0, y0 + 6 * U, IW, IH], fill=hx("#3D9A4D"))
    for i in range(0, IW, 26 * U):
        d.polygon([(i, IH), (i + 6 * U, y0 + 6 * U), (i + 13 * U, IH)], fill=hx("#2F7F3E"))


def _lemon_slice(d, x, y, r, rot):
    d.ellipse([x - r, y - r, x + r, y + r], fill=hx("#FFD84D"))
    d.ellipse([x - r * 0.86, y - r * 0.86, x + r * 0.86, y + r * 0.86], fill=hx("#FFF7D1"))
    d.ellipse([x - r * 0.78, y - r * 0.78, x + r * 0.78, y + r * 0.78], fill=hx("#FFE873"))
    for k in range(8):
        a = rot + k * math.pi / 4
        d.line([(x, y), (x + r * 0.78 * math.cos(a), y + r * 0.78 * math.sin(a))], fill=hx("#FFF7D1"), width=max(1, round(1.3 * U)))
    d.ellipse([x - r * 0.12, y - r * 0.12, x + r * 0.12, y + r * 0.12], fill=hx("#FFF7D1"))


def lemon(img):
    d = ImageDraw.Draw(img)
    rng = random.Random(11)
    for x, y in scatter(rng, 52 * U, jitter=0.25):
        _lemon_slice(d, x, y, 10.5 * U, rng.uniform(0, 1))


def _blueberry(d, x, y, r):
    d.ellipse([x - r, y - r, x + r, y + r], fill=hx("#5867C4"))
    d.ellipse([x - r * 0.55, y - r * 0.7, x - r * 0.05, y - r * 0.2], fill=hx("#8C98E0"))
    pts = []
    for k in range(10):
        a = -math.pi / 2 + k * math.pi / 5
        rr = r * (0.32 if k % 2 == 0 else 0.14)
        pts.append((x + r * 0.2 + rr * math.cos(a), y - r * 0.25 + rr * math.sin(a)))
    d.polygon(pts, fill=hx("#36428F"))


def blueberry(img):
    d = ImageDraw.Draw(img)
    rng = random.Random(5)
    for x, y in scatter(rng, 30 * U, jitter=0.35, bottom=IH - 14 * U):
        if rng.random() < 0.75:
            _blueberry(d, x, y, rng.uniform(4.5, 6.5) * U)
    # 아래쪽에 블루베리를 줄지어 둔다. 바닥선 위에 올려 두어야 그림 맨 아래(소프트바와 닿는 곳)가 바탕색으로 남는다.
    x = 4 * U
    while x < IW + 10 * U:
        r = rng.uniform(6.5, 8.0) * U
        _blueberry(d, x, IH - 8.5 * U - 1, r)
        x += r * 1.75


def _kiwi_slice(d, x, y, r, rot):
    d.ellipse([x - r, y - r, x + r, y + r], fill=hx("#8B6B47"))
    d.ellipse([x - r * 0.9, y - r * 0.9, x + r * 0.9, y + r * 0.9], fill=hx("#8CC152"))
    d.ellipse([x - r * 0.55, y - r * 0.55, x + r * 0.55, y + r * 0.55], fill=hx("#B8DD7A"))
    for k in range(9):
        a = rot + k * 2 * math.pi / 9
        seed(d, x + r * 0.42 * math.cos(a), y + r * 0.42 * math.sin(a), r * 0.2, hx("#2E2A1E"), a + math.pi / 2)
    d.ellipse([x - r * 0.24, y - r * 0.18, x + r * 0.24, y + r * 0.18], fill=hx("#FFF6D8"))


def kiwi(img):
    d = ImageDraw.Draw(img)
    rng = random.Random(9)
    for x, y in scatter(rng, 46 * U, jitter=0.25, bottom=IH - 24 * U):
        _kiwi_slice(d, x, y, 9.5 * U, rng.uniform(0, 1))
    # 아래쪽 갈색 껍질
    d.rectangle([0, IH - 12 * U, IW, IH], fill=hx("#8B6B47"))
    for i in range(0, IW, 5 * U):
        d.line([(i, IH - 12 * U), (i + 2 * U, IH - 15 * U)], fill=hx("#8B6B47"), width=U)


def _peach(d, x, y, r):
    d.ellipse([x - r, y - r * 0.92, x + r, y + r * 0.92], fill=hx("#FFAFA0"))
    d.ellipse([x - r * 0.75, y - r * 0.7, x + r * 0.15, y + r * 0.35], fill=hx("#FFC7B8"))
    d.arc([x - r * 0.5, y - r * 0.9, x + r * 0.5, y + r * 0.9], 260, 320, fill=hx("#F08F80"), width=max(1, round(1.2 * U)))
    d.ellipse([x + r * 0.05, y - r * 1.35, x + r * 0.9, y - r * 0.8], fill=hx("#7CC47F"))


def peach(img):
    # 아래로 갈수록 볼터치처럼 분홍빛
    blush = Image.new("RGBA", img.size, (0, 0, 0, 0))
    bd = ImageDraw.Draw(blush)
    for i in range(40):
        t = i / 39
        y = IH * (0.35 + 0.65 * t)
        bd.rectangle([0, y, IW, IH], fill=hx("#FFB4A8", int(150 * t * t) // 6))
    img.alpha_composite(blush.filter(ImageFilter.GaussianBlur(12 * U)))
    d = ImageDraw.Draw(img)
    rng = random.Random(13)
    for x, y in scatter(rng, 44 * U, jitter=0.3):
        if rng.random() < 0.8:
            _peach(d, x, y, 7.5 * U)


def _cherry(d, x, y, r):
    stem = hx("#6E9B3F")
    d.line([(x - r * 0.9, y), (x + r * 0.2, y - r * 2.4)], fill=stem, width=max(1, round(1.4 * U)))
    d.line([(x + r * 1.1, y + r * 0.2), (x + r * 0.2, y - r * 2.4)], fill=stem, width=max(1, round(1.4 * U)))
    d.ellipse([x + r * 0.2, y - r * 2.9, x + r * 1.5, y - r * 2.1], fill=hx("#7CB84A"))
    for cx, cy in [(x - r * 0.9, y), (x + r * 1.1, y + r * 0.2)]:
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=hx("#E2405A"))
        d.ellipse([cx - r * 0.55, cy - r * 0.6, cx - r * 0.15, cy - r * 0.2], fill=hx("#FF9AA8"))


def cherry(img):
    d = ImageDraw.Draw(img)
    rng = random.Random(17)
    for x, y in scatter(rng, 48 * U, jitter=0.3, top=SB + 8 * U):
        if rng.random() < 0.85:
            _cherry(d, x, y + 8 * U, 5.2 * U)


def mint_choco(img):
    d = ImageDraw.Draw(img)
    rng = random.Random(19)
    # 위쪽 가장자리에 초코가 흘러내린 띠
    d.rectangle([0, 0, IW, 4 * U], fill=hx("#4A2C21"))
    x = 0
    while x < IW:
        w = rng.uniform(7, 14) * U
        h = rng.uniform(5, 11) * U
        d.rounded_rectangle([x, 0, x + w, h], radius=w / 2, fill=hx("#4A2C21"))
        x += w + rng.uniform(3, 12) * U
    for x, y in scatter(rng, 24 * U, jitter=0.4):
        if rng.random() < 0.8:
            r = rng.uniform(3.2, 5.5) * U
            n = rng.randint(4, 6)
            a0 = rng.uniform(0, 6.28)
            pts = [(x + r * rng.uniform(0.7, 1.15) * math.cos(a0 + k * 2 * math.pi / n),
                    y + r * rng.uniform(0.7, 1.15) * math.sin(a0 + k * 2 * math.pi / n)) for k in range(n)]
            d.polygon(pts, fill=hx("#4A2C21", 245))


def _grape_bunch(d, x, y, r):
    d.line([(x, y - r * 2.2), (x + r * 0.4, y - r * 3.1)], fill=hx("#6B8E3A"), width=max(2, round(1.6 * U)))
    d.ellipse([x + r * 0.2, y - r * 3.5, x + r * 1.7, y - r * 2.5], fill=hx("#7CC47F"))
    for row_y, n in [(-1.0, 3), (0.0, 3), (1.0, 2), (2.0, 1)]:
        for k in range(n):
            gx = x + (k - (n - 1) / 2) * r * 1.75
            gy = y + row_y * r * 1.5 - r * 0.8
            d.ellipse([gx - r, gy - r, gx + r, gy + r], fill=hx("#6A42C0"))
            d.ellipse([gx - r * 0.55, gy - r * 0.6, gx - r * 0.1, gy - r * 0.15], fill=hx("#A88BEA"))


def grape(img):
    d = ImageDraw.Draw(img)
    rng = random.Random(23)
    for x, y in scatter(rng, 50 * U, jitter=0.25, top=SB + 10 * U):
        if rng.random() < 0.85:
            _grape_bunch(d, x, y, 4.2 * U)
    # 위쪽 가장자리를 따라 포도 덩굴과 잎
    vine = hx("#6B8E3A")
    pts = [(x, 4 * U + 2.5 * U * math.sin(x / (18 * U))) for x in range(0, IW + 1, 4)]
    d.line(pts, fill=vine, width=max(2, round(1.6 * U)))
    n = round(IW / (40 * U))
    for i in range(n):
        lx = (i + 0.5) * IW / n
        ly = 4 * U + 2.5 * U * math.sin(lx / (18 * U))
        r = 6.5 * U
        leaf = [(lx + r * 0.95 * math.cos(a) * (1 + 0.18 * math.cos(5 * a)),
                 ly + r * 0.75 * math.sin(a) * (1 + 0.18 * math.cos(5 * a)) + r * 0.35)
                for a in [k * 2 * math.pi / 40 for k in range(40)]]
        d.polygon(leaf, fill=hx("#7CC47F" if i % 2 else "#6DB56D"))


PATTERNS = {
    "strawberry": strawberry,
    "watermelon": watermelon,
    "lemon": lemon,
    "blueberry": blueberry,
    "kiwi": kiwi,
    "peach": peach,
    "cherry": cherry,
    "mint_choco": mint_choco,
    "grape": grape,
}


def render(name, board):
    """[name] 무늬를 [board] 색 위에 그린 RGB 그림."""
    img = Image.new("RGBA", (IW, IH), hx(board))
    PATTERNS[name](img)
    return img.convert("RGB")


def floor_color(img):
    """맨 아래 줄에서 가장 흔한 색. 창 바탕색(소프트바 자리)으로 쓴다."""
    row = [img.getpixel((x, IH - 1)) for x in range(0, IW, 2)]
    return max(set(row), key=row.count)
