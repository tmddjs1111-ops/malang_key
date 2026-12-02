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


GRAPE_BERRY = ["#5B2C9E", "#6A3BBA", "#7B50CC"]
GRAPE_LEAF = ["#77C17A", "#5FAF63"]


def _grape_berry(d, x, y, r, color):
    """윤곽과 반짝이는 점이 있는 포도알."""
    d.ellipse([x - r, y - r, x + r, y + r], fill=hx("#47207F"))
    d.ellipse([x - r * 0.9, y - r * 0.9, x + r * 0.9, y + r * 0.9], fill=hx(color))
    d.ellipse([x - r * 0.55, y - r * 0.6, x - r * 0.15, y - r * 0.2], fill=hx("#FFFFFF", 200))


def _grape_leaf(d, x, y, s, rot, color):
    """다섯 갈래로 출렁이는 포도잎과 잎맥."""
    pts = []
    for k in range(60):
        a = k / 60 * 2 * math.pi
        rr = s * (0.78 + 0.22 * math.cos(5 * a)) * (0.92 if math.sin(a) > 0.6 else 1.0)
        pts.append((x + rr * math.cos(a + rot), y + rr * math.sin(a + rot)))
    d.polygon(pts, fill=hx(color))
    for k in range(5):
        a = rot - math.pi / 2 + (k - 2) * 0.62
        d.line([(x, y), (x + s * 0.7 * math.cos(a), y + s * 0.7 * math.sin(a))], fill=hx("#4E9A52"), width=max(1, round(0.9 * U)))


def _tendril(d, x, y, s, flip):
    """돌돌 말린 덩굴손."""
    pts = []
    for k in range(40):
        t = k / 39 * 3.2 * math.pi
        rr = s * (1 - k / 46)
        pts.append((x + flip * rr * math.cos(t) * 0.8, y + rr * math.sin(t) * 0.8 + k * 0.05 * U))
    d.line(pts, fill=hx("#6E9B3F"), width=max(1, round(1.1 * U)), joint="curve")


def _grape_bunch(d, rng, x, y, r):
    """줄기·잎이 달린 포도송이. 위에서 아래로 좁아지는 4-3-3-2-1 또는 3-3-2-1 알."""
    d.line([(x, y - r * 1.4), (x + r * 0.5, y - r * 2.6)], fill=hx("#6B5A2E"), width=max(2, round(1.5 * U)))
    _grape_leaf(d, x + r * 1.5, y - r * 2.4, r * 1.25, rng.uniform(-0.6, 0.2), rng.choice(GRAPE_LEAF))
    rows = [(0, 4), (1, 3), (2, 3), (3, 2), (4, 1)] if rng.random() < 0.5 else [(0, 3), (1, 3), (2, 2), (3, 1)]
    for row, n in rows:
        for k in range(n):
            bx = x + (k - (n - 1) / 2) * r * 1.72 + rng.uniform(-0.12, 0.12) * r
            by = y + row * r * 1.5 + rng.uniform(-0.1, 0.1) * r
            _grape_berry(d, bx, by, r, rng.choice(GRAPE_BERRY))


def grape(img):
    """
    포도밭: 위는 연보라에서 아래로 조금 진해지는 바탕에 포도송이를 촘촘히(일부는 잎만) 엇갈려 놓는다.
    키 사이 틈(줄 사이 약 11dp)과 둘째 줄 양옆에도 송이가 걸리게 간격을 잡았다.
    위쪽 가장자리는 굵은 덩굴·큰 잎·매달린 알, 아래쪽은 포도알 더미.
    """
    grad = Image.new("RGBA", img.size)
    gd = ImageDraw.Draw(grad)
    top, bottom = hx("#C6B1F3"), hx("#A98DE5")
    for yy in range(IH):
        t = yy / (IH - 1)
        gd.line([(0, yy), (IW, yy)], fill=tuple(round(top[i] * (1 - t) + bottom[i] * t) for i in range(3)) + (255,))
    img.alpha_composite(grad)
    d = ImageDraw.Draw(img)
    rng = random.Random(29)
    # 잎을 먼저 깔아 송이 뒤로 초록이 비치게 한다
    for r_i in range(10):
        for c_i in range(18):
            x = c_i * 64 * U + (32 * U if r_i % 2 else 0) + rng.uniform(-10, 10) * U
            y = SB + 8 * U + r_i * 44 * U + rng.uniform(-8, 8) * U
            if y < IH - 20 * U and rng.random() < 0.55:
                _grape_leaf(d, x, y, rng.uniform(8, 11) * U, rng.uniform(0, 6.28), rng.choice(GRAPE_LEAF))
    sx, sy = 34 * U, 30 * U
    r_i = 0
    y = SB + 2 * U
    while y < IH - 16 * U:
        x = -10 * U + (sx / 2 if r_i % 2 else 0)
        while x < IW + 10 * U:
            if rng.random() < 0.8:
                _grape_bunch(d, rng, x + rng.uniform(-5, 5) * U, y + rng.uniform(-4, 4) * U, rng.uniform(4.0, 4.6) * U)
            else:
                _grape_leaf(d, x, y + 6 * U, rng.uniform(7, 9) * U, rng.uniform(0, 6.28), rng.choice(GRAPE_LEAF))
            if rng.random() < 0.35:
                _tendril(d, x + 9 * U, y - 6 * U, 4.5 * U, rng.choice([-1, 1]))
            x += sx
        y += sy
        r_i += 1
    # 아래쪽 포도알 더미 (맨 아래 줄은 바탕색으로 남겨 소프트바 자리와 이어지게)
    for row, yoff in enumerate([13, 7]):
        x = (4 if row else 0) * U
        while x < IW + 6 * U:
            r = rng.uniform(4.6, 5.4) * U
            _grape_berry(d, x, IH - yoff * U, r, rng.choice(GRAPE_BERRY))
            x += r * 1.8
    # 위쪽 가장자리: 굵은 덩굴, 큰 잎, 덩굴에 매달린 작은 알, 덩굴손
    vine = [(xx, 5 * U + 2.8 * U * math.sin(xx / (16 * U))) for xx in range(0, IW + 1, 3)]
    d.line(vine, fill=hx("#6B8E3A"), width=max(2, round(2.4 * U)), joint="curve")
    n = round(IW / (34 * U))
    for i in range(n):
        lx = (i + 0.5) * IW / n
        ly = 5 * U + 2.8 * U * math.sin(lx / (16 * U))
        if i % 3 == 2:
            for k, (dx, dy) in enumerate([(-2.2, 4), (2.2, 4), (0, 7.6)]):
                _grape_berry(d, lx + dx * U, ly + dy * U, 2.6 * U, GRAPE_BERRY[k % 3])
        else:
            _grape_leaf(d, lx, ly + 3 * U, rng.uniform(7.5, 9.5) * U, rng.uniform(-0.5, 0.5), GRAPE_LEAF[i % 2])
        if i % 4 == 1:
            _tendril(d, lx + 7 * U, ly + 2 * U, 3.5 * U, 1)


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
