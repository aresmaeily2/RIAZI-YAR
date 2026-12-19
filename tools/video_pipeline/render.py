# -*- coding: utf-8 -*-
"""Frame renderer for G1-L15 film in the RYAZI-YAR-SIX-2 lesson-video style.
Stage: warm workshop/garden background + Hana cutout at left + white teaching panel at right.
All coordinates are in 1280x720 design units; output is 1920x1080 (K=1.5)."""
import math, os, functools
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import arabic_reshaper
from bidi.algorithm import get_display

W, H = 1280, 720
K = 1.5
OW, OH = int(W * K), int(H * K)
HERE = os.path.dirname(os.path.abspath(__file__))
FONT_R = os.path.join(HERE, 'fonts', 'Vazirmatn-Regular.ttf')
FONT_B = os.path.join(HERE, 'fonts', 'Vazirmatn-Bold.ttf')
FONT_TOK = os.environ.get('FONT_TOK', os.path.join(HERE, 'fonts', 'Vazirmatn-Bold.ttf'))
ASSETS = os.environ.get('HANA_ASSETS', os.path.join(HERE, 'assets'))
_reshaper = arabic_reshaper.ArabicReshaper()

@functools.lru_cache(None)
def font(size, bold=False):
    return ImageFont.truetype(FONT_B if bold else FONT_R, int(size), layout_engine=ImageFont.Layout.BASIC)

def shape(s):
    return get_display(_reshaper.reshape(s))

def clamp(x, a=0.0, b=1.0):
    return max(a, min(b, x))

def ease(u):
    u = clamp(u)
    return u * u * (3 - 2 * u)

def ease_back(u):
    u = clamp(u); c1 = 1.70158; c3 = c1 + 1
    return 1 + c3 * (u - 1) ** 3 + c1 * (u - 1) ** 2

def pdig(n):
    return str(n).translate(str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹'))

class Cv:
    """Supersampled RGBA canvas in 1280x720 design units, rendered at K x design size."""
    def __init__(s, w, h, S=2, bg=(0, 0, 0, 0)):
        s.w, s.h, s.S = w, h, S
        s.px = K * S
        s.im = Image.new('RGBA', (int(round(w * s.px)), int(round(h * s.px))), bg)
        s.d = ImageDraw.Draw(s.im, 'RGBA')
    def _p(s, x, y):
        return (x * s.px, y * s.px)
    def _b(s, box):
        return [c * s.px for c in box]
    def rr(s, box, r, fill=None, outline=None, width=1):
        s.d.rounded_rectangle(s._b(box), r * s.px, fill=fill, outline=outline, width=max(1, int(width * s.px)) if outline else 0)
    def ell(s, box, fill=None, outline=None, width=1):
        s.d.ellipse(s._b(box), fill=fill, outline=outline, width=max(1, int(width * s.px)) if outline else 0)
    def circ(s, x, y, r, fill=None, outline=None, width=1):
        s.ell((x - r, y - r, x + r, y + r), fill, outline, width)
    def poly(s, pts, fill=None, outline=None):
        s.d.polygon([(x * s.px, y * s.px) for x, y in pts], fill=fill, outline=outline)
    def line(s, pts, fill, width, round_caps=True):
        P = [(x * s.px, y * s.px) for x, y in pts]
        s.d.line(P, fill=fill, width=int(width * s.px), joint='curve')
        if round_caps:
            r = width * s.px / 2
            for (x, y) in (P[0], P[-1]):
                s.d.ellipse((x - r, y - r, x + r, y + r), fill=fill)
    def arc(s, box, a0, a1, fill, width):
        s.d.arc(s._b(box), a0, a1, fill=fill, width=int(width * s.px))
    def text(s, xy, txt, size, fill, anchor='mm', bold=False, rtl=True):
        f = font(size * s.px, bold)
        t = shape(txt) if rtl else txt
        s.d.text((xy[0] * s.px, xy[1] * s.px), t, font=f, fill=fill, anchor=anchor)
    def img_tl(s, spr, x, y, scale=1.0, alpha=1.0):
        """Paste a sprite (designed in output pixels) with top-left at design (x, y)."""
        if alpha <= 0.004 or scale <= 0.01:
            return
        w = max(1, int(round(spr.size[0] * scale * s.S)))
        h = max(1, int(round(spr.size[1] * scale * s.S)))
        im = spr.resize((w, h), Image.LANCZOS)
        if alpha < 0.996:
            im.putalpha(im.split()[3].point(lambda v: int(v * alpha)))
        s.im.alpha_composite(im, (int(round(x * s.px)), int(round(y * s.px))))
    def img(s, spr, cx, cy, scale=1.0, alpha=1.0):
        dw = spr.size[0] * scale / K
        dh = spr.size[1] * scale / K
        s.img_tl(spr, cx - dw / 2, cy - dh / 2, scale=scale, alpha=alpha)
    def done(s, size=None):
        size = size or (int(round(s.w * K)), int(round(s.h * K)))
        return s.im.resize(size, Image.LANCZOS)

# ------------------------------------------------------------------ drawn sprites (output px)
_cache = {}

def sb(size, d=2):
    im = Image.new('RGBA', (int(size[0] * d), int(size[1] * d)), (0, 0, 0, 0))
    return im, ImageDraw.Draw(im), d

def finish(im, d):
    return im.resize((im.size[0] // d, im.size[1] // d), Image.LANCZOS)

def make_apple(d=82, gray=False):
    key = ('apple', d, gray)
    if key in _cache:
        return _cache[key]
    S = d * 2
    im, dr, k = sb((S + 34, S + 46), 2)
    cx, cy = im.size[0] // 2, im.size[1] // 2 + S * 0.08
    rx, ry = S * 0.46, S * 0.43
    def col(t):
        r = int(226 + (152 - 226) * t); g = int(52 + (18 - 52) * t); b = int(44 + (30 - 44) * t)
        return (r, g, b, 255)
    dr.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=col(0.55))
    n = 26
    for i in range(n):
        f = i / (n - 1)
        rr = 1 - 0.86 * f
        ox = cx - rx * 0.22 * f; oy = cy - ry * 0.26 * f
        dr.ellipse([ox - rx * rr, oy - ry * rr, ox + rx * rr, oy + ry * rr], fill=col(f * 0.95))
    hl, hd, hk = sb((S, S), 2)
    hd.ellipse([S * 0.28, S * 0.22, S * 0.46, S * 0.36], fill=(255, 255, 255, 190))
    hl = hl.filter(ImageFilter.GaussianBlur(S * 0.044))
    im.alpha_composite(hl, (int(cx - S // 2 - S * 0.05), int(cy - S // 2 - S * 0.08)))
    sh, sd, sk = sb((S, S), 2)
    sd.ellipse([S * 0.35, S * 0.62, S * 0.92, S * 0.95], fill=(120, 10, 20, 95))
    sh = sh.filter(ImageFilter.GaussianBlur(S * 0.10))
    im.alpha_composite(sh, (int(cx - S // 2), int(cy - S // 2)))
    dr = ImageDraw.Draw(im)
    w = S * 0.065
    dr.line([cx, cy - ry * 0.95, cx + S * 0.04, cy - ry * 1.20], fill=(108, 68, 36, 255), width=int(w))
    dr.ellipse([cx - w / 2, cy - ry * 1.22, cx + S * 0.04 + w / 2, cy - ry * 0.98], fill=(108, 68, 36, 255))
    leaf, ld, lk = sb((S * 0.42, S * 0.26), 2)
    ld.ellipse([S * 0.02, S * 0.04, S * 0.40, S * 0.22], fill=(74, 148, 56, 255))
    ld.line([S * 0.05, S * 0.17, S * 0.37, S * 0.09], fill=(52, 110, 40, 255), width=max(2, int(S * 0.02)))
    leaf = leaf.rotate(-28, expand=True, resample=Image.BICUBIC)
    im.alpha_composite(leaf, (int(cx + S * 0.02), int(cy - ry * 1.38)))
    out = finish(im, 2)
    if gray:
        a = out.split()[3]
        g = out.convert('L').convert('RGB')
        out = Image.merge('RGBA', (*g.split(), a.point(lambda v: int(v * 0.62))))
    _cache[key] = out
    return out

def make_basket(w=480, h=316):
    key = ('basket', w, h)
    if key in _cache:
        return _cache[key]
    im, dr, k = sb((w, h), 2)
    W2, H2 = im.size
    def X(v): return int(v * W2)
    def Y(v): return int(v * H2)
    rim_y = 0.24
    dr.rounded_rectangle([X(0.06), Y(rim_y), X(0.94), Y(0.97)], radius=X(0.11), fill=(190, 142, 84, 255))
    dr.polygon([(X(0.05), Y(rim_y)), (X(0.95), Y(rim_y)), (X(0.90), Y(0.97)), (X(0.10), Y(0.97))], fill=(190, 142, 84, 255))
    sh, sd, sk = sb((w, h), 2)
    sd.rounded_rectangle([X(0.06), Y(rim_y), X(0.30), Y(0.97)], radius=X(0.08), fill=(120, 82, 40, 90))
    sd.rounded_rectangle([X(0.72), Y(rim_y), X(0.94), Y(0.97)], radius=X(0.08), fill=(120, 82, 40, 90))
    sh = sh.filter(ImageFilter.GaussianBlur(9))
    im.alpha_composite(sh)
    dr = ImageDraw.Draw(im)
    for i in range(6):
        yy = rim_y + 0.05 + i * 0.125
        dr.line([X(0.085), Y(yy), X(0.915), Y(yy + 0.02)], fill=(150, 104, 56, 230), width=max(2, int(H2 * 0.012)))
    for i in range(15):
        xx = 0.10 + i * (0.80 / 14)
        dr.line([X(xx), Y(rim_y + 0.04), X(0.5 + (xx - 0.5) * 0.88), Y(0.955)], fill=(160, 114, 64, 160), width=max(2, int(W2 * 0.007)))
    dr.ellipse([X(0.06), Y(0.10), X(0.94), Y(0.38)], fill=(112, 76, 40, 255))
    dr.ellipse([X(0.105), Y(0.135), X(0.895), Y(0.345)], fill=(78, 52, 28, 255))
    dr.arc([X(0.06), Y(0.10), X(0.94), Y(0.38)], 0, 180, fill=(214, 170, 112, 255), width=int(H2 * 0.035))
    dr.arc([X(0.06), Y(0.10), X(0.94), Y(0.38)], 0, 360, fill=(214, 170, 112, 255), width=int(H2 * 0.018))
    out = finish(im, 2)
    _cache[key] = (out, 0.24 * h)
    return _cache[key]

def make_bag(w=225, h=270):
    key = ('bag', w, h)
    if key in _cache:
        return _cache[key]
    im, dr, k = sb((w, h), 2)
    W2, H2 = im.size
    dr.arc([int(W2 * 0.20), int(H2 * 0.02), int(W2 * 0.80), int(H2 * 0.55)], 180, 360, fill=(214, 198, 170, 255), width=int(W2 * 0.055))
    dr.rounded_rectangle([int(W2 * 0.10), int(H2 * 0.30), int(W2 * 0.90), int(H2 * 0.98)], radius=int(W2 * 0.08), fill=(240, 230, 210, 255), outline=(206, 190, 162, 255), width=int(W2 * 0.014))
    dr.ellipse([int(W2 * 0.13), int(H2 * 0.27), int(W2 * 0.87), int(H2 * 0.40)], fill=(196, 178, 148, 255))
    dr.ellipse([int(W2 * 0.16), int(H2 * 0.285), int(W2 * 0.84), int(H2 * 0.375)], fill=(150, 130, 102, 255))
    out = finish(im, 2)
    _cache[key] = out
    return out

def make_balloon(color, w=156, h=192):
    key = ('balloon', color, w, h)
    if key in _cache:
        return _cache[key]
    im, dr, k = sb((w, h), 2)
    W2, H2 = im.size
    cx = W2 // 2
    body = [int(W2 * 0.07), int(H2 * 0.03), int(W2 * 0.93), int(H2 * 0.80)]
    dr.ellipse(body, fill=tuple(max(0, c - 38) for c in color) + (255,))
    dr.ellipse([body[0] + int(W2 * 0.025), body[1] + int(H2 * 0.02), body[2] - int(W2 * 0.025), body[3] - int(H2 * 0.03)], fill=color + (255,))
    n = 12
    for i in range(n):
        f = i / (n - 1)
        r = int(color[0] + (255 - color[0]) * 0.55 * f); g = int(color[1] + (255 - color[1]) * 0.55 * f); b = int(color[2] + (255 - color[2]) * 0.55 * f)
        x0 = body[0] + (body[2] - body[0]) * (0.16 + 0.10 * f); x1 = body[2] - (body[2] - body[0]) * (0.16 + 0.28 * f)
        y0 = body[1] + (body[3] - body[1]) * (0.05 + 0.02 * f); y1 = body[1] + (body[3] - body[1]) * (0.55 - 0.04 * f)
        dr.ellipse([x0, y0, x1, y1], fill=(r, g, b, 255))
    hl, hd, hk = sb((w, h), 2)
    hd.ellipse([int(W2 * 0.26), int(H2 * 0.14), int(W2 * 0.40), int(H2 * 0.30)], fill=(255, 255, 255, 185))
    hl = hl.filter(ImageFilter.GaussianBlur(5))
    im.alpha_composite(hl)
    dr = ImageDraw.Draw(im)
    kx, ky = cx, int(H2 * 0.81)
    dr.polygon([(cx - W2 * 0.055, ky - 2), (cx + W2 * 0.055, ky - 2), (cx, ky + int(H2 * 0.075))], fill=tuple(max(0, c - 45) for c in color) + (255,))
    out = finish(im, 2)
    _cache[key] = out
    return out

def make_glow(d=230, color=(255, 236, 140)):
    key = ('glow', d, color)
    if key in _cache:
        return _cache[key]
    im = Image.new('RGBA', (d, d), (0, 0, 0, 0))
    px = im.load(); c = d / 2.0
    for y in range(d):
        for x in range(d):
            r = math.hypot(x - c + 0.5, y - c + 0.5) / c
            if r < 1:
                px[x, y] = (color[0], color[1], color[2], int(210 * (1 - r) ** 2))
    im = im.filter(ImageFilter.GaussianBlur(4))
    _cache[key] = im
    return im

def make_star(d=46, color=(255, 240, 150)):
    key = ('star', d, color)
    if key in _cache:
        return _cache[key]
    im, dr, k = sb((d, d), 2)
    W2 = im.size[0]; c = W2 / 2; R = W2 * 0.46; r = W2 * 0.13
    pts = []
    for i in range(8):
        a = math.pi / 4 * i - math.pi / 2
        rr = R if i % 2 == 0 else r
        pts.append((c + rr * math.cos(a), c + rr * math.sin(a)))
    dr.polygon(pts, fill=color + (255,))
    _cache[key] = finish(im, 2)
    return _cache[key]

def token_sprite(text, size=120, fill=(230, 100, 30), stroke=(255, 253, 246), sw=8):
    key = ('tok', text, size, fill, sw)
    if key in _cache:
        return _cache[key]
    _fp = os.path.join(HERE, 'fonts', 'DejaVuSans-Bold.ttf') if any(ch in text for ch in '→←↑↓○') and os.path.exists(os.path.join(HERE, 'fonts', 'DejaVuSans-Bold.ttf')) else FONT_TOK
    f = ImageFont.truetype(_fp, size, layout_engine=ImageFont.Layout.BASIC)
    tmp = Image.new('RGBA', (10, 10), (0, 0, 0, 0)); td = ImageDraw.Draw(tmp)
    bb = td.textbbox((0, 0), text, font=f, stroke_width=sw)
    w = bb[2] - bb[0] + 24; h = bb[3] - bb[1] + 24
    im = Image.new('RGBA', (w, h), (0, 0, 0, 0)); dr = ImageDraw.Draw(im)
    sh = Image.new('RGBA', (w, h), (0, 0, 0, 0)); sd = ImageDraw.Draw(sh)
    sd.text((12 - bb[0] + 4, 12 - bb[1] + 6), text, font=f, fill=(60, 40, 20, 110), stroke_width=sw, stroke_fill=(60, 40, 20, 110))
    sh = sh.filter(ImageFilter.GaussianBlur(4))
    im.alpha_composite(sh); dr = ImageDraw.Draw(im)
    dr.text((12 - bb[0], 12 - bb[1]), text, font=f, fill=fill + (255,), stroke_width=sw, stroke_fill=stroke + (255,))
    _cache[key] = im
    return im

def badge_sprite(digit, d=56):
    key = ('badge', digit, d)
    if key in _cache:
        return _cache[key]
    im, dr, k = sb((d, d), 3)
    W2 = im.size[0]
    dr.ellipse([2, 2, W2 - 3, W2 - 3], fill=(255, 252, 244, 255), outline=(240, 150, 60, 255), width=int(W2 * 0.08))
    f = ImageFont.truetype(FONT_TOK, int(W2 * 0.54), layout_engine=ImageFont.Layout.BASIC)
    bb = dr.textbbox((0, 0), digit, font=f)
    dr.text(((W2 - (bb[2] - bb[0])) / 2 - bb[0], (W2 - (bb[3] - bb[1])) / 2 - bb[1]), digit, font=f, fill=(222, 92, 26, 255))
    _cache[key] = finish(im, 3)
    return _cache[key]

# ------------------------------------------------------------------ background (stage)
@functools.lru_cache(maxsize=1)
def background():
    bgp = os.environ.get('LESSON_BG')
    if bgp:
        im = Image.open(bgp).convert('RGB')
        sc = max(OW / im.size[0], OH / im.size[1])
        im = im.resize((int(im.size[0] * sc + 0.5), int(im.size[1] * sc + 0.5)), Image.LANCZOS)
        x0 = (im.size[0] - OW) // 2; y0 = (im.size[1] - OH) // 2
        return im.crop((x0, y0, x0 + OW, y0 + OH))
    return _background_default()

def _background_default():
    c = Cv(W, H, 2, bg=(255, 255, 255, 255))
    d = c.d
    for y in range(H):
        k = y / H
        col = (int(255 - 18 * k), int(238 - 40 * k), int(204 - 60 * k), 255)
        d.rectangle([0, y * c.px, W * c.px, (y + 1) * c.px], fill=col)
    # arches with garden view
    for ax in (40, 360, 680, 1000, 1180):
        c.rr((ax, 150, ax + 190, 440), 4, fill=(248, 214, 168))
        c.ell((ax, 90, ax + 190, 250), fill=(248, 214, 168))
        c.rr((ax + 18, 170, ax + 172, 440), 4, fill=(176, 214, 178))
        c.ell((ax + 18, 108, ax + 172, 232), fill=(176, 214, 178))
        for tx in range(ax + 30, ax + 170, 40):
            c.circ(tx, 330, 26, fill=(120, 184, 128)); c.circ(tx + 12, 360, 20, fill=(98, 164, 112))
    # tile band
    c.rr((0, 430, W, 470), 0, fill=(24, 140, 148))
    for x in range(0, W, 40):
        c.poly([(x, 450), (x + 20, 434), (x + 40, 450), (x + 20, 466)], fill=(245, 230, 190))
        c.circ(x + 20, 450, 4, fill=(24, 140, 148))
    # checkered floor
    c.rr((0, 470, W, H), 0, fill=(236, 214, 172))
    for row in range(8):
        for col in range(-1, 17):
            x = col * 90 + (45 if row % 2 else 0); y = 500 + row * 34
            tone = (28, 150, 156) if (row + col) % 2 == 0 else (248, 236, 204)
            c.poly([(x, y), (x + 45, y - 17), (x + 90, y), (x + 45, y + 17)], fill=tone, outline=(190, 160, 110))
    # hanging lanterns
    for lx, ly in ((140, 0), (330, 0), (1110, 0), (1230, 0)):
        h = 90 + (lx % 70)
        c.line([(lx, ly), (lx, h)], (120, 90, 60), 2, False)
        c.circ(lx, h + 34, 54, fill=(255, 205, 100, 60))
        c.rr((lx - 20, h, lx + 20, h + 66), 14, fill=(255, 176, 58), outline=(170, 100, 30), width=2.5)
        c.rr((lx - 14, h + 8, lx + 14, h + 58), 10, fill=(255, 232, 150))
        c.rr((lx - 12, h - 8, lx + 12, h + 2), 3, fill=(170, 100, 30))
    # potted plants
    for px_ in (452, 1210):
        c.poly([(px_ - 26, 640), (px_ + 26, 640), (px_ + 18, 700), (px_ - 18, 700)], fill=(196, 104, 66))
        for a in range(-50, 60, 25):
            c.ell((px_ + a * 0.9 - 12, 560 - abs(a) * 0.2, px_ + a * 0.9 + 12, 648), fill=(86, 150, 86))
    return c.done((OW, OH)).convert('RGB')

# ------------------------------------------------------------------ Hana character
POSES = {
    'greet': 'hana_happy_welcome', 'cheer': 'hana_celebrating', 'think': 'hana_thinking',
    'explain': 'hana_explaining', 'count': 'hana_counting', 'solve': 'hana_solving',
    'show': 'hana_manipulatives', 'oops': 'hana_surprised', 'wait': 'hana_try_again',
    'guide': 'hana_guiding_error',
}
HANA_H = 742
HANA_CX = 300
HANA_BASE = 1038

@functools.lru_cache(maxsize=16)
def hana_spr(pose):
    name = POSES.get(pose, 'hana_happy_welcome')
    if os.environ.get('HANA_POSESET'):
        name = {'greet': 'p0', 'cheer': 'p3', 'think': 'p2', 'wait': 'p2', 'oops': 'p2'}.get(pose, 'p1')
    im = Image.open(os.path.join(ASSETS, name + '.png')).convert('RGBA')
    sc = HANA_H / im.size[1]
    return im.resize((max(1, int(im.size[0] * sc)), HANA_H), Image.LANCZOS)

@functools.lru_cache(maxsize=1)
def hana_shadow():
    sh = Image.new('RGBA', (430, 70), (0, 0, 0, 0))
    ImageDraw.Draw(sh).ellipse([30, 16, 400, 54], fill=(60, 50, 30, 85))
    return sh.filter(ImageFilter.GaussianBlur(10))

# ------------------------------------------------------------------ teaching panel
PX, PY, PW, PH = 480, 92, 770, 520
TEAL = (22, 120, 126); CORAL = (232, 115, 90); INK = (46, 40, 52)
BALLOON_COLORS = [(247, 168, 190), (150, 220, 200), (140, 185, 240), (250, 220, 130)]

def eq_tokens(c, cx, cy, tokens, size, prog=None, alphas=None, gapf=0.14):
    """Draw centered LTR token equation; returns list of (center_x, width_design)."""
    sprs = [token_sprite(s, size) for s in tokens]
    ws = [s.size[0] / K for s in sprs]      # design px
    gap = size * gapf / K
    total = sum(ws) + gap * (len(sprs) - 1)
    x = cx - total / 2
    pos = []
    for i, (spr, w) in enumerate(zip(sprs, ws)):
        xc = x + w / 2
        pos.append((xc, w))
        a = 1.0 if alphas is None else alphas[i]
        u = 1.0 if prog is None else clamp(prog - i)
        if u > 0.01 and a > 0.01:
            sc = 0.62 + 0.38 * ease_back(u)
            c.img(spr, xc, cy, scale=sc, alpha=a * clamp(u * 2.5))
        x += w + gap
    return pos

def badge_ok(c, x, y, al, kind='ok'):
    a = int(255 * clamp(al))
    if a <= 0:
        return
    s = 0.6 + 0.4 * ease(clamp(al))
    c.circ(x, y, 30 * s, fill=(46, 170, 96, a) if kind == 'ok' else (214, 70, 70, a), outline=(255, 255, 255, a), width=3)
    if kind == 'ok':
        c.line([(x - 14 * s, y), (x - 4 * s, y + 11 * s), (x + 16 * s, y - 11 * s)], (255, 255, 255, a), 6.5 * s)
    else:
        c.line([(x - 11 * s, y - 11 * s), (x + 11 * s, y + 11 * s)], (255, 255, 255, a), 6.5 * s)
        c.line([(x + 11 * s, y - 11 * s), (x - 11 * s, y + 11 * s)], (255, 255, 255, a), 6.5 * s)

def mode_title(c, st):
    c.text((PW / 2, 62), 'درس ۱۵', 34, CORAL, bold=True)
    c.text((PW / 2, 118), 'تفریق: کم کردن', 62, TEAL, bold=True)
    c.text((PW / 2, 172), st.get('caption') or 'کم کردن از یک مقدار', 25, INK)
    cy = 322
    xs = [PW / 2 + o for o in (-196, -98, 0, 98, 196)]
    spr = make_apple(78)
    n = st.get('apples', 0)
    glow = make_glow(260)
    for i, x in enumerate(xs):
        u = clamp(n - i)
        if u <= 0.001:
            continue
        if 0 < u < 1:
            c.img(glow, x, cy, scale=0.55 + 0.45 * u, alpha=(1 - u) * 0.95)
        sc = 0.55 + 0.45 * ease_back(clamp(u)) if u < 1 else 1.0
        c.img(spr, x, cy, scale=sc, alpha=clamp(u * 2.5))
        if u >= 0.35:
            bu = clamp((u - 0.35) / 0.4)
            b = badge_sprite(pdig(i + 1), 56)
            c.img(b, x + 32, cy - 56, scale=0.5 + 0.5 * ease_back(bu), alpha=clamp(bu * 1.6))

def mode_discover(c, st):
    c.text((PW / 2, 38), 'دو سیب برمی‌داریم و در کیف می‌گذاریم', 26, TEAL, bold=True)
    bx, by = 232, 350
    bw, bh = 440, 290
    bsk, rim_l = make_basket(bw, bh)
    bdw, bdh = bw / K, bh / K
    rim = (bx, by - bdh / 2 + rim_l / K)
    OFF = [(-62, -16), (0, -16), (62, -16), (-35, -68), (35, -68)]
    apple = make_apple(62)
    bagx, bagy = 648, 376
    bag = make_bag(206, 250)
    bag_top = bagy - 250 / K / 2
    moved = st.get('moved', 0)
    small = make_apple(40)
    arrived = [idx for idx, ph in ((4, 0), (3, 1)) if moved >= ph + 0.98]
    for j, idx in enumerate(sorted(arrived)):
        c.img(small, bagx - 18 + 36 * j, bag_top - 4)
    c.img(bag, bagx, bagy)
    c.img(bsk, bx, by)
    for idx in (0, 1, 2):
        c.img(apple, rim[0] + OFF[idx][0], rim[1] + OFF[idx][1])
    for idx, base in ((4, 0), (3, 1)):
        u = clamp(moved - base)
        ax, ay = rim[0] + OFF[idx][0], rim[1] + OFF[idx][1]
        if u <= 0:
            c.img(apple, ax, ay)
        elif u < 1:
            tx, ty = bagx + (18 if idx == 4 else -18), bag_top - 10
            mx, my = (ax + tx) / 2, min(ay, ty) - 105
            px_ = (1 - u) ** 2 * ax + 2 * (1 - u) * u * mx + u * u * tx
            py_ = (1 - u) ** 2 * ay + 2 * (1 - u) * u * my + u * u * ty
            c.img(apple, px_, py_, scale=1 - 0.22 * ease(u))
    # basket front lip over the apples
    front = bsk.crop((0, int(rim_l), bsk.size[0], bsk.size[1]))
    c.img_tl(front, bx - bdw / 2, by - bdh / 2 + rim_l / K)
    # minus 2 tokens
    u1 = clamp((moved - 0.1) / 0.45); u2 = clamp((moved - 0.45) / 0.45)
    c.img(token_sprite('−', 128), 588, 118, scale=0.7 + 0.3 * ease_back(u1), alpha=u1)
    c.img(token_sprite('۲', 128), 652, 118, scale=0.7 + 0.3 * ease_back(u2), alpha=u2)
    if moved >= 1.9:
        a = clamp((moved - 1.9) / 0.1)
        c.text((620, 176), '۲ سیب برداشته شد', 21, (110, 100, 120), bold=True)
        c.text((bx, 468), '۳ سیب در سبد ماند', 21, (110, 100, 120), bold=True)

def mode_concept(c, st):
    c.text((PW / 2, 38), 'چند سیب ماند؟', 30, TEAL, bold=True)
    bx, by = 205, 396
    bw, bh = 480, 316
    bsk, rim_l = make_basket(bw, bh)
    bdw, bdh = bw / K, bh / K
    rim = (bx, by - bdh / 2 + rim_l / K)
    OFF3 = [(-74, -30), (0, -38), (74, -30)]
    apple = make_apple(66)
    glow = make_glow(250)
    n = st.get('n', 0)
    c.img(bsk, bx, by)
    for i, (ox, oy) in enumerate(OFF3):
        u = clamp(n - i)
        if u <= 0.001:
            continue
        ax, ay = rim[0] + ox, rim[1] + oy
        if 0 < u < 1:
            c.img(glow, ax, ay, scale=0.5 + 0.45 * u, alpha=(1 - u) * 0.95)
        c.img(apple, ax, ay, scale=0.55 + 0.45 * ease_back(clamp(u)) if u < 1 else 1.0, alpha=clamp(u * 2.5))
        if u >= 0.35:
            bu = clamp((u - 0.35) / 0.4)
            b = badge_sprite(pdig(i + 1), 56)
            c.img(b, ax + 34, ay - 54, scale=0.5 + 0.5 * ease_back(bu), alpha=clamp(bu * 1.6))
    front = bsk.crop((0, int(rim_l), bsk.size[0], bsk.size[1]))
    c.img_tl(front, bx - bdw / 2, by - bdh / 2 + rim_l / K)
    # removed apples (faded, crossed)
    cr = clamp(st.get('cross', 0))
    if cr > 0.01:
        gray = make_apple(80, gray=True)
        for gx, gy in ((570, 292), (676, 292)):
            c.img(gray, gx, gy, alpha=cr)
            if cr > 0.35:
                xa = clamp((cr - 0.35) / 0.65)
                s_ = 29
                col = (214, 54, 46, int(235 * xa))
                c.line([(gx - s_, gy - s_), (gx + s_, gy + s_)], col, 9)
                c.line([(gx + s_, gy - s_), (gx - s_, gy + s_)], col, 9)
        c.text((623, 372), '۲ سیب برداشته شد', 21, (110, 100, 120, int(255 * cr)), bold=True)
    u3 = st.get('fa3', 0)
    if u3 > 0.01:
        c.img(make_glow(260), 623, 148, scale=1.1, alpha=0.8 * u3)
        c.img(token_sprite('۳', 190), 623, 148, scale=0.6 + 0.4 * ease_back(u3), alpha=clamp(u3 * 2.5))


def mode_example(c, st):
    c.text((PW / 2, 38), st.get('caption') or 'مثال: پنج منهای دو، مساوی سه', 26, TEAL, bold=True)
    eq_tokens(c, PW / 2, 130, ['۵', '−', '۲', '=', '۳'], 118, prog=st.get('eqn', 0))
    cy = 352
    xs = [PW / 2 + o for o in (-196, -98, 0, 98, 196)]
    apple = make_apple(70)
    gray = make_apple(70, gray=True)
    glow = make_glow(300)
    cross = st.get('cross', 0)
    hi = clamp(st.get('hi', 0))
    if hi > 0.01:
        for i in range(3):
            c.img(glow, xs[i], cy, scale=0.9, alpha=0.75 * hi)
    for i, x in enumerate(xs):
        c.img(apple, x, cy, scale=1.0 + 0.06 * hi if i < 3 else 1.0)
        for j, idx in ((0, 4), (1, 3)):
            if i == idx:
                cu = clamp(cross - j)
                if cu > 0.01:
                    c.img(gray, x, cy, alpha=cu)
                    if cu > 0.35:
                        xa = clamp((cu - 0.35) / 0.65)
                        s_ = 34
                        col = (214, 54, 46, int(235 * xa))
                        c.line([(x - s_, cy - s_), (x + s_, cy + s_)], col, 9)
                        c.line([(x + s_, cy - s_), (x - s_, cy + s_)], col, 9)

def mode_quiz(c, st, cd):
    c.text((PW / 2, 34), 'چند بادکنک ماند؟', 30, TEAL, bold=True)
    solved = clamp(st.get('solved', 0))
    pos = eq_tokens(c, PW / 2, 122, ['۴', '−', '۱', '=', '؟'], 112, prog=st.get('qe', 0),
                    alphas=[1, 1, 1, 1, 1 - solved])
    if solved > 0.01:
        xc, w = pos[4]
        c.img(token_sprite('۳', 112), xc, 122, scale=0.7 + 0.3 * ease_back(solved), alpha=clamp(solved * 2.5))
    # hanging balloons
    xs = [PW / 2 + o for o in (-192, -64, 64, 192)]
    cy = 278
    pop = clamp(st.get('pop', 0))
    for i, x in enumerate(xs):
        col = BALLOON_COLORS[i]
        bal = make_balloon(col, 156, 192)
        knot_y = cy + 192 / K / 2 - 8
        if i == 3 and pop > 0.01:
            if pop < 0.4:
                sc = (0.4 - pop) / 0.39
                c.img(bal, x, cy, scale=sc, alpha=clamp(sc * 1.5))
            elif pop < 0.99:
                u = (pop - 0.1) / 0.9
                for k in range(10):
                    a = k * math.pi / 5 + 0.3
                    rr = 18 + 86 * ease(u)
                    star = make_star(34, (255, 238, 150) if k % 2 else (255, 255, 255))
                    c.img(star, x + rr * math.cos(a), cy + rr * math.sin(a), scale=1 - 0.5 * u, alpha=1 - u)
            continue
        c.line([(x, knot_y), (PW / 2 + (x - PW / 2) * 0.22, 412)], (150, 130, 100), 2.4)
        c.img(bal, x, cy)
    # options
    if st.get('quiz'):
        ox = [PW / 2 + (1 - i) * 166 for i in range(3)]
        for i, o in enumerate(st.get('opts', [])):
            sel = st.get('opt_sel') == i
            corr = st.get('opt_ok') and i == st.get('opt_right')
            fill = (200, 240, 214) if corr else ((226, 236, 255) if sel else (255, 255, 255))
            ol = (46, 170, 96) if corr else ((70, 110, 220) if sel else (180, 170, 190))
            c.rr((ox[i] - 62, PH - 98, ox[i] + 62, PH - 40), 18, fill=fill, outline=ol, width=3.2 if (sel or corr) else 2)
            c.text((ox[i], PH - 69), o, 31, INK, bold=True, rtl=False)
    # countdown
    if cd >= 0:
        tot = 8.0
        c.circ(PW - 52, 50, 32, fill=(255, 255, 255), outline=(210, 200, 190), width=2.5)
        c.arc((PW - 84, 18, PW - 20, 82), -90, -90 + 360 * (cd / tot), CORAL, 5.5)
        c.text((PW - 52, 50), pdig(int(math.ceil(cd))), 30, INK, bold=True, rtl=False)
        c.text((PW - 52, 96), 'فکر کن…', 18, (110, 100, 120))
    badge_ok(c, 46, 46, st.get('ok', 0), 'ok')

def mode_recap(c, st):
    c.text((PW / 2, 44), 'جمع‌بندی درس', 32, TEAL, bold=True)
    nb = st.get('nb', 0)
    for i, b in enumerate(st.get('bullets', [])):
        al = clamp(nb - i)
        a = int(255 * al)
        if a <= 0:
            continue
        y = 118 + i * 88 + (1 - ease(al)) * 14
        c.rr((34, y - 36, PW - 34, y + 36), 18, fill=(228, 245, 244, a), outline=(28, 160, 160, a), width=2.2)
        c.circ(PW - 70, y, 23, fill=CORAL + (a,))
        c.text((PW - 70, y - 2), pdig(i + 1), 25, (255, 255, 255, a), bold=True, rtl=False)
        c.text((PW - 108, y), b, 24, (46, 40, 52, a), anchor='rm', bold=True)
    eq_tokens(c, PW / 2, 408, ['۴', '−', '۱', '=', '۳'], 96, prog=st.get('eqn', 0))
    badge_ok(c, 46, 46, st.get('ok', 0), 'ok')

def panel(st, cd=-1, hero=False):
    c = Cv(PW, PH, 2)
    c.rr((0, 6, PW, PH), 26, fill=(0, 0, 0, 28))
    c.rr((0, 0, PW, PH - 6), 26, fill=(255, 252, 243, 252), outline=(226, 196, 146), width=3)
    if hero:
        cy = 260
        xs = [PW / 2 + o for o in (-196, -98, 0, 98, 196)]
        c.img(make_apple(78), xs[0], cy - 10)
        c.img(make_apple(78), xs[1], cy + 6)
        c.img(make_apple(78), xs[2], cy - 10)
        c.img(make_apple(78), xs[3], cy + 6)
        c.img(make_apple(78), xs[4], cy - 10)
        return c.done()
    mode = st.get('mode', 'title')
    if mode == 'title':
        mode_title(c, st)
    elif mode == 'discover':
        mode_discover(c, st)
    elif mode == 'concept':
        mode_concept(c, st)
    elif mode == 'example':
        mode_example(c, st)
    elif mode == 'quiz':
        mode_quiz(c, st, cd)
    elif mode == 'recap':
        mode_recap(c, st)
    return c.done()

def _freeze(v):
    if isinstance(v, (list, tuple)):
        return tuple(_freeze(x) for x in v)
    if isinstance(v, float):
        return round(v, 2)
    return v

@functools.lru_cache(maxsize=96)
def panel_cached(key):
    st = dict(key)
    cd = st.pop('_cd')
    return panel(st, cd)

# ------------------------------------------------------------------ full frame
def frame(st, t, cd=-1, hero=False):
    img = background().copy()
    if hero:
        pn = panel(st, -1, hero=True)
    else:
        kd = {k: _freeze(v) for k, v in st.items() if not k.startswith('_')}
        kd['_cd'] = round(cd, 1) if cd >= 0 else -1.0
        pn = panel_cached(tuple(sorted(kd.items())))
    img.paste(pn, (int(PX * K), int(PY * K)), pn)
    if not hero:
        d = ImageDraw.Draw(img)
        d.text((int((PX + PW) * K), int(46 * K)), shape('ریاضی‌یار هانا · پایهٔ اول'), font=font(26 * K, True), fill=(120, 70, 40), anchor='rm')
    bob = 5 * math.sin(2 * math.pi * 0.42 * t)
    sh = hana_shadow()
    sw = int(sh.size[0] * 1.0)
    img.paste(sh, (int(HANA_CX - sw / 2), int(HANA_BASE - 34)), sh)
    hs = hana_spr(st.get('pose', 'greet'))
    img.paste(hs, (int(HANA_CX - hs.size[0] / 2), int(HANA_BASE - HANA_H + bob)), hs)
    return img
