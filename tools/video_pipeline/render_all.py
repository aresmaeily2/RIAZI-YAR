# -*- coding: utf-8 -*-
"""Shared panel renderer for the G1 lesson films in the RYAZI-YAR-SIX-2 style.
Uses the stage, Hana sprites, fonts and helpers of ../render.py; adds reusable teaching modes."""
import math, os, sys, functools
from PIL import Image, ImageDraw, ImageFilter, ImageOps
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import render as R
from render import (Cv, W, H, K, OW, OH, clamp, ease, ease_back, pdig, shape, PW, PH, PX, PY,
                    TEAL, CORAL, INK, token_sprite, badge_sprite, make_glow, make_star,
                    make_balloon, badge_ok, font, _freeze)

COL = {'red': (226, 70, 60), 'blue': (64, 126, 214), 'green': (72, 160, 96), 'yellow': (246, 190, 54),
       'pink': (240, 130, 172), 'purple': (150, 104, 212), 'orange': (242, 140, 50), 'brown': (170, 112, 64),
       'teal': (22, 150, 150), 'gray': (168, 164, 158), 'white': (250, 248, 240), 'skin': (250, 214, 180),
       'gold': (244, 196, 70), 'coral': (232, 115, 90)}

def C(c):
    return COL.get(c, (200, 120, 100)) if isinstance(c, str) else tuple(c)

def darker(c, f=45):
    c = C(c); return tuple(max(0, x - f) for x in c)

def lighter(c, f=0.45):
    c = C(c); return tuple(min(255, int(x + (255 - x) * f)) for x in c)

# ------------------------------------------------------------------ item sprites
@functools.lru_cache(maxsize=512)
def item(kind, color='red', d=84):
    S = int(round(d * K))
    if kind == 'apple':
        base = R.make_apple(int(S * 0.78))
        im = Image.new('RGBA', (S, S), (0, 0, 0, 0))
        im.alpha_composite(base, ((S - base.size[0]) // 2, (S - base.size[1]) // 2))
        return im
    if kind == 'balloon':
        return make_balloon(C(color), int(S * 1.05), int(S * 1.3))
    if kind == 'star':
        return make_star(int(S * 0.95), C(color))
    im, dr, k = R.sb((S, S), 2)
    Q = im.size[0]
    def P(*v):
        return [x * Q for x in v]
    c = C(color); dk = darker(c); lt = lighter(c)
    lw = max(2, int(Q * 0.028))
    if kind == 'ball':
        dr.ellipse(P(.08, .10, .92, .92), fill=c, outline=dk, width=lw)
        dr.ellipse(P(.24, .20, .46, .36), fill=(255, 255, 255, 175))
    elif kind == 'orange':
        dr.ellipse(P(.08, .10, .92, .92), fill=c, outline=dk, width=lw)
        dr.ellipse(P(.24, .20, .46, .36), fill=(255, 255, 255, 150))
        dr.ellipse(P(.44, .04, .66, .18), fill=(84, 150, 70, 255))
    elif kind == 'cupcake':
        dr.polygon(P(.26, .50, .74, .50, .68, .94, .32, .94), fill=(226, 168, 110, 255), outline=(170, 116, 70, 255))
        for u in (.38, .50, .62):
            dr.line(P(u, .54, u + (.04 if u < .5 else -.04), .92), fill=(190, 130, 80, 255), width=lw)
        for cx_, cy_ in ((.34, .40), (.5, .32), (.66, .40), (.5, .46)):
            dr.ellipse(P(cx_ - .16, cy_ - .14, cx_ + .16, cy_ + .14), fill=(255, 238, 244, 255), outline=(236, 190, 200, 255), width=max(1, lw // 2))
        dr.ellipse(P(.43, .10, .57, .24), fill=(226, 70, 70, 255))
    elif kind == 'fish':
        dr.polygon(P(.72, .5, .97, .26, .97, .74), fill=dk)
        dr.ellipse(P(.08, .28, .80, .78), fill=c, outline=dk, width=lw)
        dr.ellipse(P(.22, .44, .38, .50), fill=lt)
        dr.ellipse(P(.20, .38, .28, .46), fill=(46, 40, 52, 255))
    elif kind == 'duck':
        dr.ellipse(P(.14, .44, .80, .90), fill=c, outline=dk, width=lw)
        dr.polygon(P(.74, .40, .86, .34, .82, .52), fill=dk)
        dr.ellipse(P(.52, .14, .90, .52), fill=c, outline=dk, width=lw)
        dr.polygon(P(.86, .30, 1.02, .36, .86, .42), fill=(242, 130, 50, 255))
        dr.ellipse(P(.68, .26, .75, .33), fill=(46, 40, 52, 255))
        dr.ellipse(P(.32, .58, .56, .74), fill=lt)
    elif kind == 'carrot':
        dr.polygon(P(.34, .26, .66, .26, .52, .96), fill=c, outline=dk)
        for u in (.40, .52, .64):
            dr.ellipse(P(u - .05, .02 + (.04 if u != .52 else 0), u + .05, .20 + (.04 if u != .52 else 0)), fill=(84, 160, 80, 255))
        for yy in (.42, .58, .74):
            dr.line(P(.38 + (yy - .42) * .12, yy, .62 - (yy - .42) * .12, yy), fill=(220, 110, 40, 255), width=lw)
    elif kind == 'shoe':
        dr.rounded_rectangle(P(.08, .64, .94, .86), radius=Q * .09, fill=(255, 250, 240, 255), outline=(150, 140, 130, 255), width=lw)
        dr.rounded_rectangle(P(.20, .32, .76, .74), radius=Q * .12, fill=c, outline=dk, width=lw)
        dr.ellipse(P(.50, .46, .92, .84), fill=c, outline=dk, width=lw)
        for i in range(3):
            dr.line(P(.34 + i * .08, .44, .40 + i * .08, .52), fill=(255, 255, 255, 255), width=lw)
    elif kind == 'cookie':
        dr.ellipse(P(.08, .10, .92, .92), fill=c, outline=dk, width=lw)
        for cx_, cy_ in ((.34, .36), (.62, .30), (.50, .58), (.72, .64), (.32, .70)):
            dr.ellipse(P(cx_ - .06, cy_ - .06, cx_ + .06, cy_ + .06), fill=(110, 70, 40, 255))
    elif kind == 'bird':
        dr.ellipse(P(.12, .36, .74, .86), fill=c, outline=dk, width=lw)
        dr.polygon(P(.08, .56, .0, .40), fill=dk); dr.polygon(P(.08, .62, .0, .82), fill=dk)
        dr.ellipse(P(.54, .16, .90, .52), fill=c, outline=dk, width=lw)
        dr.polygon(P(.88, .32, 1.02, .38, .88, .44), fill=(242, 140, 50, 255))
        dr.ellipse(P(.70, .28, .77, .35), fill=(46, 40, 52, 255))
        dr.ellipse(P(.30, .50, .56, .68), fill=lt)
    elif kind == 'cat':
        dr.polygon(P(.16, .34, .16, .06, .40, .22), fill=c, outline=dk)
        dr.polygon(P(.84, .34, .84, .06, .60, .22), fill=c, outline=dk)
        dr.ellipse(P(.14, .22, .86, .90), fill=c, outline=dk, width=lw)
        for ex in (.36, .64):
            dr.ellipse(P(ex - .05, .46, ex + .05, .56), fill=(46, 40, 52, 255))
        dr.polygon(P(.45, .62, .55, .62, .5, .69), fill=(226, 110, 110, 255))
        for wy in (.68, .76):
            dr.line(P(.22, wy, .40, wy + .02), fill=(120, 100, 90, 255), width=max(1, lw // 2))
            dr.line(P(.78, wy, .60, wy + .02), fill=(120, 100, 90, 255), width=max(1, lw // 2))
    elif kind == 'shell':
        dr.polygon(P(.34, .52, .66, .52, .58, .92, .42, .92), fill=(246, 190, 150, 255))
        dr.pieslice(P(.06, .14, .94, .94), 180, 360, fill=c, outline=dk, width=lw)
        for a in range(200, 350, 25):
            r = math.radians(a)
            dr.line([Q * .5, Q * .62, (Q * .5 + Q * .42 * math.cos(r)), (Q * .62 + Q * .42 * math.sin(r))], fill=(210, 130, 100, 255), width=max(1, lw // 2))
    elif kind == 'block':
        dr.rounded_rectangle(P(.10, .14, .90, .90), radius=Q * .10, fill=c, outline=dk, width=lw)
        dr.rounded_rectangle(P(.20, .20, .80, .42), radius=Q * .06, fill=lt)
    elif kind == 'book':
        dr.rounded_rectangle(P(.12, .10, .88, .92), radius=Q * .05, fill=c, outline=dk, width=lw)
        dr.rectangle(P(.12, .10, .28, .92), fill=dk)
        dr.line(P(.34, .20, .80, .20), fill=(255, 255, 255, 220), width=lw)
        dr.line(P(.34, .30, .80, .30), fill=(255, 255, 255, 220), width=lw)
    elif kind == 'heart':
        dr.ellipse(P(.10, .12, .52, .56), fill=c, outline=dk, width=lw)
        dr.ellipse(P(.48, .12, .90, .56), fill=c, outline=dk, width=lw)
        dr.polygon(P(.10, .36, .90, .36, .5, .94), fill=c)
        dr.line(P(.12, .38, .5, .93, .88, .38), fill=dk, width=lw)
    elif kind == 'butterfly':
        dr.ellipse(P(.06, .14, .50, .58), fill=c, outline=dk, width=lw)
        dr.ellipse(P(.50, .14, .94, .58), fill=c, outline=dk, width=lw)
        dr.ellipse(P(.14, .52, .48, .88), fill=lt, outline=dk, width=lw)
        dr.ellipse(P(.52, .52, .86, .88), fill=lt, outline=dk, width=lw)
        dr.ellipse(P(.46, .24, .54, .84), fill=(70, 60, 70, 255))
        dr.line(P(.5, .24, .38, .08), fill=(70, 60, 70, 255), width=lw)
        dr.line(P(.5, .24, .62, .08), fill=(70, 60, 70, 255), width=lw)
    elif kind == 'flower':
        for a in range(0, 360, 60):
            r = math.radians(a)
            x = .5 + .24 * math.cos(r); y = .40 + .24 * math.sin(r)
            dr.ellipse(P(x - .16, y - .16, x + .16, y + .16), fill=c, outline=dk)
        dr.ellipse(P(.40, .30, .60, .50), fill=(248, 200, 70, 255))
        dr.line(P(.5, .52, .5, .98), fill=(72, 150, 86, 255), width=max(3, int(Q * .05)))
        dr.ellipse(P(.52, .68, .76, .82), fill=(96, 176, 104, 255))
    elif kind == 'hand':
        c0 = C(color)
        dr.rounded_rectangle(P(.26, .46, .74, .95), radius=Q * .12, fill=c0, outline=darker(c0), width=lw)
        for i, xx in enumerate((.32, .42, .52, .62)):
            dr.rounded_rectangle(P(xx - .055, .12 + abs(i - 1.5) * .035, xx + .055, .60), radius=Q * .055, fill=c0, outline=darker(c0), width=lw)
        dr.rounded_rectangle(P(.08, .42, .20, .72), radius=Q * .06, fill=c0, outline=darker(c0), width=lw)
        dr.line(P(.08, .56, .24, .62), fill=darker(c0), width=lw)
    elif kind == 'pencil':
        dr.rounded_rectangle(P(.38, .12, .62, .80), radius=Q * .03, fill=c, outline=dk, width=lw)
        dr.polygon(P(.38, .80, .62, .80, .50, .97), fill=(238, 208, 160, 255), outline=dk)
        dr.polygon(P(.46, .90, .54, .90, .50, .97), fill=(60, 56, 66, 255))
        dr.rectangle(P(.38, .04, .62, .13), fill=(236, 140, 150, 255), outline=dk)
    elif kind == 'stick':
        dr.rounded_rectangle(P(.42, .05, .58, .95), radius=Q * .03, fill=(212, 160, 104, 255), outline=(140, 96, 56, 255), width=lw)
    elif kind == 'sockpair':
        dr.rounded_rectangle(P(.10, .10, .42, .62), radius=Q * .05, fill=c, outline=dk, width=lw)
        dr.rounded_rectangle(P(.10, .46, .62, .82), radius=Q * .10, fill=c, outline=dk, width=lw)
        dr.rounded_rectangle(P(.56, .10, .88, .62), radius=Q * .05, fill=lt, outline=dk, width=lw)
        dr.rounded_rectangle(P(.36, .46, .88, .82), radius=Q * .10, fill=lt, outline=dk, width=lw)
    elif kind == 'teddy':
        for ex in (.30, .70):
            dr.ellipse(P(ex - .14, .08, ex + .14, .36), fill=c, outline=dk, width=lw)
        dr.ellipse(P(.14, .20, .86, .90), fill=c, outline=dk, width=lw)
        dr.ellipse(P(.28, .34, .72, .76), fill=lt)
        dr.ellipse(P(.38, .44, .46, .54), fill=(46, 40, 52, 255)); dr.ellipse(P(.54, .44, .62, .54), fill=(46, 40, 52, 255))
        dr.ellipse(P(.45, .56, .55, .66), fill=(90, 60, 40, 255))
    elif kind == 'car':
        dr.rounded_rectangle(P(.08, .42, .92, .72), radius=Q * .08, fill=c, outline=dk, width=lw)
        dr.polygon(P(.24, .44, .36, .24, .66, .24, .80, .44), fill=lt, outline=dk)
        for wx in (.28, .72):
            dr.ellipse(P(wx - .11, .62, wx + .11, .84), fill=(50, 48, 56, 255), outline=(30, 30, 36, 255), width=lw)
            dr.ellipse(P(wx - .04, .69, wx + .04, .77), fill=(220, 220, 220, 255))
    elif kind == 'circ':
        dr.ellipse(P(.10, .10, .90, .90), fill=c, outline=dk, width=lw)
    elif kind == 'sq':
        dr.rectangle(P(.12, .12, .88, .88), fill=c, outline=dk, width=lw)
    elif kind == 'tri':
        dr.polygon(P(.5, .08, .94, .90, .06, .90), fill=c, outline=dk)
    elif kind in ('frog', 'kangaroo', 'bunny', 'train'):
        colmap = {'frog': 'green', 'kangaroo': 'orange', 'bunny': 'pink', 'train': 'blue'}
        c0 = C(colmap[kind])
        if kind == 'train':
            red = (226, 72, 66, 255)
            dr.rounded_rectangle(P(.08, .40, .92, .78), radius=Q * .06, fill=c0, outline=darker(c0), width=lw)   # boiler
            dr.rounded_rectangle(P(.52, .14, .90, .60), radius=Q * .05, fill=red, outline=darker(red), width=lw)  # cabin
            dr.rounded_rectangle(P(.60, .22, .82, .40), radius=Q * .03, fill=(235, 245, 255, 255))               # window
            dr.rectangle(P(.16, .20, .28, .42), fill=(60, 56, 66, 255))                                          # chimney
            dr.ellipse(P(.10, .04, .30, .18), fill=(235, 235, 240, 255))                                         # smoke
            for wx in (.26, .50, .76):
                dr.ellipse(P(wx - .11, .68, wx + .11, .90), fill=(50, 48, 56, 255))
                dr.ellipse(P(wx - .04, .75, wx + .04, .83), fill=(200, 200, 210, 255))
        else:
            dr.ellipse(P(.14, .30, .86, .92), fill=c0, outline=darker(c0), width=lw)
            dr.ellipse(P(.36, .04, .80, .48), fill=c0, outline=darker(c0), width=lw)
            dr.ellipse(P(.54, .16, .62, .24), fill=(46, 40, 52, 255))
            if kind == 'frog':
                dr.ellipse(P(.34, .00, .50, .16), fill=c0, outline=darker(c0), width=lw)
                dr.ellipse(P(.40, .05, .46, .11), fill=(46, 40, 52, 255))
            if kind == 'bunny':
                dr.ellipse(P(.38, -.16, .50, .16), fill=c0, outline=darker(c0), width=lw)
                dr.ellipse(P(.58, -.20, .70, .14), fill=c0, outline=darker(c0), width=lw)
            if kind == 'kangaroo':
                dr.ellipse(P(.70, .02, .84, .20), fill=c0, outline=darker(c0), width=lw)
    else:
        dr.ellipse(P(.10, .10, .90, .90), fill=c, outline=dk, width=lw)
    return R.finish(im, 2)

_gray_cache = {}

def gray(spr, alpha=0.55):
    key = (id(spr), alpha)
    if key in _gray_cache:
        return _gray_cache[key]
    g = ImageOps.grayscale(spr).convert('RGB')
    out = Image.merge('RGBA', (*g.split(), spr.split()[3].point(lambda v: int(v * alpha))))
    _gray_cache[key] = out
    return out

# ------------------------------------------------------------------ common helpers
def head(c, st):
    t = st.get('head') or ''
    if t:
        c.text((PW / 2, 42), t, 29, TEAL, bold=True)

def caption(c, st):
    t = st.get('caption') or ''
    if not t:
        return
    y = PH - 132 if st.get('quiz') else PH - 36
    c.text((PW / 2, y), t, 23, (110, 100, 120), bold=True)

def eq_lines(st):
    eq = st.get('eq') or []
    if isinstance(eq, str):
        eq = [eq] if eq else []
    return [e.strip() for e in eq if str(e).strip()]

def eq_layout(c, cx, cy, tokens, size, prog, gapf=0.16):
    sprs = [token_sprite(s, size) for s in tokens]
    ws = [s.size[0] / K for s in sprs]
    gap = size * gapf / K
    total = sum(ws) + gap * (len(sprs) - 1)
    x = cx - total / 2
    pos = []
    for i, (spr, w) in enumerate(zip(sprs, ws)):
        xc = x + w / 2
        pos.append((xc, w))
        u = clamp(prog - i)
        if u > 0.01:
            sc = 0.62 + 0.38 * ease_back(u)
            c.img(spr, xc, cy, scale=sc, alpha=clamp(u * 2.5))
        x += w + gap
    return pos

def draw_eqs(c, st, y0=None, size=None):
    lines = eq_lines(st)
    if not lines:
        return []
    nl = len(lines)
    if size is None:
        base = 98 if nl == 1 else (64 if nl == 2 else (50 if nl <= 4 else 40))
        fit = base
        for ln0 in lines:
            toks0 = ln0.split(' ')
            wsp = sum(token_sprite(t, 100).size[0] / K for t in toks0) + 100 * 0.16 / K * (len(toks0) - 1)
            fit = min(fit, (PW - 64) * 100.0 / max(1.0, wsp))
        size = int(fit)
    if y0 is None:
        y0 = 112 if nl == 1 else 108
    if nl == 1:
        ys = [y0]
    else:
        lh = token_sprite('۸', size).size[1] / K * 1.08
        if y0 < 200:
            y0 = y0 - 26 + (nl - 1) * lh / 2
        ys = [y0 - (nl - 1) * lh / 2 + i * lh for i in range(nl)]
    prog = st.get('eqn', 0)
    solved = clamp(st.get('solved', 0))
    ans = st.get('ans', '')
    pos = []
    k = 0
    for li, ln in enumerate(lines):
        toks = ln.split(' ')
        qj = -1
        if ans and '؟' in toks:
            qj = toks.index('؟'); toks[qj] = ans
        pr = []
        sprs = [token_sprite(s, size) for s in toks]
        ws = [s.size[0] / K for s in sprs]
        gap = size * 0.16 / K
        total = sum(ws) + gap * (len(toks) - 1)
        x = PW / 2 - total / 2
        for j, (spr, w) in enumerate(zip(sprs, ws)):
            xc = x + w / 2
            pr.append((xc, w))
            if j == qj:
                u = max(clamp(prog - (k + j)), solved)
            else:
                u = clamp(prog - (k + j))
            if u > 0.01:
                sc = 0.62 + 0.38 * ease_back(u)
                c.img(spr, xc, ys[li], scale=sc, alpha=clamp(u * 2.5))
            x += w + gap
        pos.append(pr)
        k += len(toks)
    return pos

def glow(c, x, y, d=150, col=(255, 236, 140), alpha=0.8):
    if alpha > 0.01:
        c.img(make_glow(int(d * K), tuple(col)), x, y, scale=1.0, alpha=clamp(alpha))

def put_badge(c, x, y, num, d=44, alpha=1.0):
    if alpha <= 0.02:
        return
    b = badge_sprite(pdig(num), d)
    c.img(b, x, y, scale=0.55 + 0.45 * ease_back(alpha), alpha=clamp(alpha * 1.8))

def xmark(c, x, y, s, a=1.0):
    col = (214, 54, 46, int(235 * clamp(a)))
    c.line([(x - s, y - s), (x + s, y + s)], col, 8)
    c.line([(x + s, y - s), (x - s, y + s)], col, 8)

def dash(c, p0, p1, col, w=3, dashlen=12, gap=9):
    x0, y0 = p0; x1, y1 = p1
    L = math.hypot(x1 - x0, y1 - y0)
    if L <= 0:
        return
    ux, uy = (x1 - x0) / L, (y1 - y0) / L
    t = 0
    while t < L:
        e = min(L, t + dashlen)
        c.line([(x0 + ux * t, y0 + uy * t), (x0 + ux * e, y0 + uy * e)], col, w)
        t = e + gap

def draw_row(c, cx, cy, avail_w, d, n, kind, cols=None, sizes=None, cross=0, hi=0, badges=False,
             maxcols=None, gapf=0.14, anim=True, scale_all=1.0):
    cols = cols or []
    sizes = sizes or []
    ni = int(n)
    if ni <= 0:
        return []
    if maxcols:
        per = min(ni, maxcols)
    else:
        per = ni if ni <= 5 else (ni + 1) // 2
    rows = max(1, (ni + per - 1) // per)
    cw = min(avail_w / max(1, per), d * (1.55 + gapf))
    x0 = cx - cw * (per - 1) / 2
    ry0 = cy - (rows - 1) * d * 0.56
    out = []
    for i in range(int(n)):
        u = clamp(n - i) if anim else 1.0
        if u <= 0.001:
            continue
        r = i // per; col_i = i % per
        x = x0 + col_i * cw
        if rows >= 2 and r == 1:
            cnt2 = int(n) - per
            x = cx - cw * (cnt2 - 1) / 2 + col_i * cw
        y = ry0 + r * d * 1.10
        k_i = kind[i] if isinstance(kind, (list, tuple)) else kind
        col_i_c = cols[i] if i < len(cols) else (cols[-1] if cols else 'red')
        s = (sizes[i] if i < len(sizes) else 1.0) * scale_all
        spr = item(k_i, col_i_c, d)
        in_cross = (i >= int(n) - cross) if cross > 0 else False
        in_hi = (i < hi) if hi > 0 else (i >= int(n) + hi if hi < 0 else False)
        sc = s * (0.55 + 0.45 * ease_back(u) if u < 1 else 1.0)
        if in_hi:
            glow(c, x, y, d * 1.7 * s, (255, 236, 140), 0.85)
            sc *= 1.06
        c.img(spr, x, y, scale=sc, alpha=clamp(u * 2.5) if anim else 1.0)
        if in_cross:
            ga = clamp(cross - (int(n) - 1 - i))
            if ga > 0.01:
                c.img(gray(spr), x, y, scale=s, alpha=ga)
                if ga > 0.4:
                    xmark(c, x, y, d * s * 0.24, clamp((ga - 0.4) / 0.5))
        if badges and u >= 0.55:
            bu = clamp((u - 0.55) / 0.35)
            put_badge(c, x + d * s * 0.38, y - d * s * 0.40, i + 1, 40, bu)
        out.append((x, y, s))
    return out

# ------------------------------------------------------------------ modes
def mode_row(c, st):
    head(c, st)
    draw_eqs(c, st)
    cy = 288 if eq_lines(st) else 262
    cols_ = st.get('cols') or ([st.get('color')] if st.get('color') else None)
    draw_row(c, PW / 2, cy, PW - 110, st.get('d', 84), st.get('n', 0) + 0.0, st.get('kind', 'apple'), cols_,
             st.get('sizes'), st.get('cross', 0), st.get('hi', 0), bool(st.get('badges')))
    caption(c, st)

def mode_eq(c, st):
    head(c, st)
    draw_eqs(c, st, y0=256, size=st.get('eqs', 0) or None)
    caption(c, st)

def mode_groups(c, st):
    head(c, st)
    draw_eqs(c, st)
    G = st.get('G') or []
    ng = len(G)
    if not ng:
        return
    top = 158 if eq_lines(st) else 96
    bot = 372 if st.get('quiz') else 452
    gap = 14
    cw = (PW - 56 - gap * (ng - 1)) / ng
    ansg = st.get('ansg', -1)
    for gi, g in enumerate(G):
        x0 = 28 + gi * (cw + gap)
        cnt = st.get('g%d' % gi, 0) + 0.0
        hi = st.get('hi%d' % gi, 0)
        cr = st.get('cross%d' % gi, 0)
        active_ans = ansg == gi and st.get('solved', 0) > 0.3
        fill = (224, 246, 228) if active_ans else (250, 246, 236)
        ol = (46, 170, 96) if active_ans else (226, 196, 146)
        c.rr((x0, top, x0 + cw, bot), 20, fill=fill, outline=ol, width=3 if active_ans else 2)
        if active_ans:
            glow(c, x0 + cw / 2, top + (bot - top) / 2, max(cw, bot - top) * 1.05, (180, 245, 190), 0.6)
        c.text((x0 + cw / 2, top + 27), g.get('label', ''), 23, TEAL, bold=True)
        kind = g.get('kind', 'apple')
        color = g.get('color', 'red')
        colors = g.get('cols') or [color]
        ub = 30.0 if g.get('unit') else 0.0
        d = g.get('d', 70)
        area_top = top + 46
        area_bot = bot - ub - 8
        cy = (area_top + area_bot) / 2
        s_all = g.get('scale', 1.0)
        if g.get('one'):
            u = clamp(cnt)
            if u > 0.001:
                spr = item(kind, color, d)
                if hi:
                    glow(c, x0 + cw / 2, cy, d * 1.9, (255, 236, 140), 0.85)
                c.img(spr, x0 + cw / 2, cy, scale=s_all * (0.6 + 0.4 * ease_back(u)) * (1.05 if hi else 1.0), alpha=clamp(u * 2.5))
        else:
            draw_row(c, x0 + cw / 2, cy, cw - 26, d, cnt, kind, colors, g.get('sizes'), cr, hi, False,
                     maxcols=g.get('cols_n', 0) or 0, gapf=g.get('gapf', 0.06), scale_all=s_all)
        if ub:
            c.text((x0 + cw / 2, bot - 20), g.get('unit', ''), 21, (110, 100, 120), bold=True)
    caption(c, st)

def mode_numberline(c, st):
    head(c, st)
    draw_eqs(c, st)
    mx = int(st.get('max', 5))
    cy = 322 if eq_lines(st) else 300
    x0, x1 = 78, PW - 78
    def X(v):
        return x0 + (x1 - x0) * v / mx
    c.line([(x0 - 16, cy), (x1 + 16, cy)], (80, 74, 90), 5)
    for i in range(mx + 1):
        x = X(i)
        c.line([(x, cy - 9), (x, cy + 9)], (80, 74, 90), 4)
        c.circ(x, cy, 20 if mx <= 10 else 16, fill=(255, 253, 246), outline=(150, 140, 130), width=2)
        c.text((x, cy - 1), pdig(i), 20 if mx <= 10 else 14, INK, bold=True, rtl=False)
    start = st.get('start', 0); d = st.get('dir', 1); sstep = st.get('sstep', 1)
    hops = st.get('hops', 0)
    n_full = int(math.floor(hops + 1e-6))
    for i in range(n_full):
        a = start + d * sstep * i; b = a + d * sstep
        xa, xb = X(a), X(b)
        h = min(98, 30 + abs(xb - xa) * 0.42)
        box = (min(xa, xb), cy - h * 1.3, max(xa, xb), cy + h * 0.7)
        col = (232, 115, 90) if d > 0 else (60, 110, 200)
        c.arc(box, 180, 360, col, 4)
        xe, ye = (xb, cy - 4) if d > 0 else (xa, cy - 4)
        c.poly([(xe, ye), (xe - 9 * d, ye - 13), (xe - 9 * d, ye + 6)], fill=col)
        c.text(((xa + xb) / 2, cy - h * 0.92), pdig(i + 1), 20, col, bold=True, rtl=False)
    pos = st.get('pos', start)
    px_ = X(pos)
    mk = st.get('marker', 'frog')
    glow(c, px_, cy, 120, (255, 236, 140), 0.55)
    c.img(item(mk, st.get('mcol', 'green'), 64), px_, cy - 58, scale=1.0)
    if not st.get('quiz'):
        c.rr((max(6, X(start) - 44), cy + 34, min(PW - 6, X(start) + 44), cy + 61), 12, fill=(228, 245, 244), outline=(28, 160, 160), width=1.8)
        c.text((X(start), cy + 47), 'شروع', 17, TEAL, bold=True)
    caption(c, st)

def mode_frame(c, st):
    head(c, st)
    draw_eqs(c, st)
    five = bool(st.get('five'))
    rows = 1 if five else 2
    cell = 58 if five else 52
    gp = 7
    fw = 5 * cell + 4 * gp + 20
    fh = rows * cell + (rows - 1) * gp + 20
    show2 = bool(st.get('show2'))
    cy = 272 if eq_lines(st) else 252
    if st.get('quiz'):
        cy = 242 if eq_lines(st) else 236
    cols_ = [st.get('c1', 'red'), st.get('c2', 'yellow')]
    def frame_at(fx, r, y):
        fy = cy - fh / 2
        c.rr((fx, fy, fx + fw, fy + fh), 18, fill=(255, 255, 255), outline=(196, 186, 174), width=3)
        for i in range(5 if five else 10):
            rr = i // 5; cc = i % 5
            x = fx + 10 + cc * (cell + gp); yy = fy + 10 + rr * (cell + gp)
            c.rr((x, yy, x + cell, yy + cell), 10, fill=(250, 247, 240), outline=(214, 204, 192), width=2)
            is_r = i < r; is_y = (not is_r) and i < r + y
            if st.get('hidden', 0) < 0.5 and (is_r or is_y):
                col = C(cols_[0] if is_r else cols_[1])
                c.circ(x + cell / 2, yy + cell / 2, cell * 0.34, fill=col, outline=darker(col, 35), width=2)
                c.circ(x + cell / 2 - cell * 0.10, yy + cell / 2 - cell * 0.10, cell * 0.08, fill=(255, 255, 255, 180))
    r = int(round(st.get('r', 0))); y = int(round(st.get('y', 0)))
    if show2:
        frame_at(PW / 2 - fw - 14, r, y)
        c.text((PW / 2, cy), '+', 44, INK, bold=True, rtl=False)
        frame_at(PW / 2 + 14, int(round(st.get('r2', 0))), int(round(st.get('y2', 0))))
    else:
        frame_at(PW / 2 - fw / 2, r, y)
    out = int(round(st.get('out', 0)))
    if out > 0:
        x0 = PW / 2 - (min(out, 5) - 1) * 22
        for i in range(out):
            rr = i // 5; cc = i % 5
            x = x0 + cc * 44; yy = cy + fh / 2 + 34 + rr * 44
            col = C(st.get('c2', 'yellow'))
            c.circ(x, yy, 17, fill=col, outline=darker(col, 35), width=2)
    caption(c, st)

def shape_pts(shape, cx, cy, r, rot=0):
    a = math.radians(rot)
    def rotp(x, y):
        return (cx + x * math.cos(a) - y * math.sin(a), cy + x * math.sin(a) + y * math.cos(a))
    if shape == 'triangle':
        pts = [(0, -r * 1.15), (-r * 1.1, r * 0.85), (r * 1.1, r * 0.85)]
    elif shape == 'rectangle':
        pts = [(-r * 1.35, -r * 0.82), (r * 1.35, -r * 0.82), (r * 1.35, r * 0.82), (-r * 1.35, r * 0.82)]
    elif shape == 'diamond':
        pts = [(0, -r * 1.2), (r * 1.1, 0), (0, r * 1.2), (-r * 1.1, 0)]
    else:
        pts = [(-r, -r), (r, -r), (r, r), (-r, r)]
    return [rotp(x, y) for x, y in pts]

def mode_shape(c, st):
    head(c, st)
    draw_eqs(c, st)
    shp = st.get('shape', 'square')
    rot = st.get('rot', 0)
    cx, cy, r = PW / 2, 286, 116
    if eq_lines(st):
        cy = 304
    if st.get('quiz'):
        cy, r = 268, 100
    fill = (226, 244, 242); ol = TEAL
    if shp == 'circle':
        c.circ(cx, cy, r * 1.02, fill=fill, outline=ol, width=6)
        pts = []
    else:
        pts = shape_pts(shp, cx, cy, r, rot)
        c.poly(pts, fill=fill)
        for i in range(len(pts)):
            c.line([pts[i], pts[(i + 1) % len(pts)]], ol, 6)
    n_sides = len(pts)
    sides = clamp(st.get('sides', 0), 0, n_sides)
    for i in range(n_sides):
        u = clamp(sides - i)
        if u > 0.01:
            a_, b_ = pts[i], pts[(i + 1) % n_sides]
            c.line([a_, b_], (240, 140, 60, int(255 * clamp(u * 2))), 8)
            if u > 0.5:
                mid = ((a_[0] + b_[0]) / 2, (a_[1] + b_[1]) / 2)
                put_badge(c, mid[0] + (20 if mid[0] > cx else -20), mid[1] - 20, i + 1, 42, clamp((u - 0.5) / 0.3))
    corners = clamp(st.get('corners', 0), 0, n_sides)
    for i in range(n_sides):
        u = clamp(corners - i)
        if u > 0.01:
            x, y = pts[i]
            c.circ(x, y, 10, fill=CORAL, outline=(255, 255, 255), width=2.5)
            c.line([(x, y), (x, y - 30)], (120, 90, 70), 3)
            c.poly([(x, y - 30), (x + 26, y - 22), (x, y - 14)], fill=(250, 200, 60), outline=(170, 130, 30))
            if u > 0.5:
                put_badge(c, x - 26, y + 24, i + 1, 40, clamp((u - 0.5) / 0.3))
    ha = clamp(st.get('hi', 0))
    if ha > 0.01:
        glow(c, cx, cy, r * 3.2, (255, 236, 140), 0.7 * ha)
    caption(c, st)

@functools.lru_cache(maxsize=64)
def pat_item(kind, code):
    if kind == 'bead':
        return item('ball', {'R': 'red', 'Y': 'yellow', 'B': 'blue', 'P': 'pink', 'G': 'green'}.get(code, 'red'), 62)
    m = {'C': ('circ', 'teal'), 'T': ('tri', 'coral'), 'S': ('sq', 'blue'), 'R': ('circ', 'red'), 'B': ('tri', 'blue'),
         'Y': ('sq', 'yellow')}
    k, cc = m.get(code, ('circ', 'teal'))
    return item(k, cc, 74)

def mode_pattern(c, st):
    head(c, st)
    draw_eqs(c, st)
    kind = st.get('kind', 'bead')
    codes = (st.get('pat') or 'R Y R Y').split()
    n = len(codes)
    pn = st.get('pn', n) + 0.0
    cy = 282 if eq_lines(st) else 266
    avail = PW - 96
    cw = min(88, avail / max(1, n - 1)) if n > 1 else 88
    cw = min(cw, 100)
    x0 = PW / 2 - cw * (n - 1) / 2
    if kind == 'bead':
        c.line([(max(20, x0 - 30), cy + 40), (min(PW - 20, x0 + cw * (n - 1) + 30), cy + 40)], (150, 120, 80), 3)
    fill_ = st.get('fill', 0)
    ansc = st.get('anscode', 'R')
    glow_all = st.get('glow_all', 0)
    if glow_all > 0.01:
        for i in range(0, n - 1, 2):
            if codes[i] != '?' and codes[i + 1] != '?' and i + 1 < pn:
                xa = max(14, x0 + i * cw - 30); xb = min(PW - 14, x0 + (i + 1) * cw + 30)
                c.rr((xa, cy - 44, xb, cy + 60), 30, fill=(255, 245, 200, int(150 * clamp(glow_all))),
                     outline=(245, 180, 60, int(230 * clamp(glow_all))), width=3)
    for i, cd in enumerate(codes):
        x = x0 + i * cw
        if i >= pn + 0.001:
            continue
        if cd == '?':
            if fill_ > 0.01:
                spr = pat_item(kind, ansc)
                glow(c, x, cy, 140, (200, 245, 200), 0.8 * clamp(fill_))
                c.img(spr, x, cy, scale=0.55 + 0.45 * ease_back(clamp(fill_)), alpha=clamp(fill_ * 2.5))
                if fill_ >= 0.9:
                    badge_ok(c, x + 38, cy - 40, (fill_ - 0.9) / 0.09, 'ok')
            else:
                c.circ(x, cy, 32, fill=(250, 247, 240), outline=(170, 160, 150), width=3)
                c.text((x, cy - 2), '؟', 32, (150, 140, 150), bold=True)
            continue
        u = clamp(pn - i)
        spr = pat_item(kind, cd)
        sc = 0.55 + 0.45 * ease_back(u) if u < 1 else 1.0
        c.img(spr, x, cy, scale=sc, alpha=clamp(u * 2.5))
        if int(st.get('glow', -1)) == i:
            glow(c, x, cy, 130, (255, 236, 140), 0.85)
    caption(c, st)

def mode_bundle(c, st):
    head(c, st)
    draw_eqs(c, st)
    tens = int(round(st.get('tens', 0))); ones = int(round(st.get('ones', 0)))
    board = bool(st.get('board'))
    cy = 300 if eq_lines(st) else 290
    band_col = (232, 115, 90, 255)
    def bundle_at(cx, top, sc=1.0):
        w = 104 * sc; h = 170 * sc
        for i in range(10):
            x = cx - w / 2 + i * (w - 10 * sc) / 9
            c.rr((x - 4 * sc, top, x + 4 * sc, top + h), 3 * sc, fill=(214, 164, 108), outline=(150, 104, 62), width=1.5)
        c.rr((cx - w / 2 - 5 * sc, top + h * 0.38, cx + w / 2 + 5 * sc, top + h * 0.56), 6 * sc, fill=band_col, outline=(170, 70, 50), width=2)
    def loose_at(x0, ybase, cnt):
        for i in range(cnt):
            c.rr((x0 + i * 19 - 4, ybase - 150, x0 + i * 19 + 4, ybase), 3, fill=(214, 164, 108), outline=(150, 104, 62), width=1.5)
    if board:
        cw = 270
        bt = 176 if eq_lines(st) else 128
        bb = 440 if eq_lines(st) else 420
        hh = 46
        for ci, lab in enumerate(('دهگان', 'یکان')):
            x0 = PW / 2 - cw - 12 if ci == 0 else PW / 2 + 12
            c.rr((x0, bt, x0 + cw, bb), 20, fill=(250, 246, 236), outline=(226, 196, 146), width=2)
            c.rr((x0, bt, x0 + cw, bt + hh), 16, fill=TEAL)
            c.text((x0 + cw / 2, bt + hh / 2), lab, 25, (255, 255, 255), bold=True)
        if tens == 1:
            bundle_at(PW / 2 - cw / 2 - 12, bt + hh + 12, 1.0)
        elif tens == 2:
            bundle_at(PW / 2 - cw / 2 - 12 - 52, bt + hh + 24, 0.80)
            bundle_at(PW / 2 - cw / 2 - 12 + 52, bt + hh + 24, 0.80)
        zy = bt + hh + (bb - bt - hh) / 2
        if tens == 0:
            c.text((PW / 2 - cw / 2 - 12, zy), '۰', 54, (190, 180, 170), bold=True, rtl=False)
        if 0 < ones <= 9:
            loose_at(PW / 2 + 12 + cw / 2 - (ones - 1) * 19 / 2, bb - 16, ones)
        elif ones >= 10:
            loose_at(PW / 2 + 12 + cw / 2 - 4 * 19, bb - 146, 5)
            loose_at(PW / 2 + 12 + cw / 2 - 4 * 19, bb - 16, 5)
        if ones == 0:
            c.text((PW / 2 + cw / 2 + 12, zy), '۰', 54, (190, 180, 170), bold=True, rtl=False)
    else:
        total_w = tens * 106 + (ones * 19 + 40 if ones > 0 else 0)
        startx = PW / 2 - total_w / 2 + 50
        if tens == 0 and ones == 0:
            c.text((PW / 2, cy), '۰', 80, (190, 180, 170), bold=True, rtl=False)
        for b in range(tens):
            bundle_at(startx + b * 106, cy - 86, 1.0)
        if ones > 0:
            loose_at(startx + tens * 106 + 44, cy + 88, ones)
    caption(c, st)

def mode_tally(c, st):
    head(c, st)
    draw_eqs(c, st)
    marks = int(round(st.get('marks', 0)))
    cy = 282 if eq_lines(st) else 266
    total_w = 0
    groups = []
    left = marks
    while left > 0:
        g = min(5, left); groups.append(g); total_w += 5 * 34 + 34; left -= g
    x = PW / 2 - total_w / 2 + 28
    for g in groups:
        for i in range(min(g, 4)):
            xx = x + i * 34
            c.line([(xx, cy - 78), (xx, cy + 62)], (70, 62, 80), 8)
        if g == 5:
            c.line([(x - 22, cy + 44), (x + 3 * 34 + 22, cy - 60)], (232, 115, 90), 8)
        x += 5 * 34 + 34
    if marks == 0:
        c.text((PW / 2, cy), '؟', 76, (180, 170, 180), bold=True)
    caption(c, st)

def mode_stairs(c, st):
    head(c, st)
    draw_eqs(c, st)
    active = int(round(st.get('stp', -1)))
    n = 10
    bw = 62; x0 = PW / 2 - n * bw / 2 + 8; base = 416
    for i in range(n):
        top = base - (i + 1) * 27
        x = x0 + i * bw
        col = (232, 115, 90) if i == active else ((190, 232, 228) if i <= active else (240, 232, 216))
        c.rr((x, top, x + bw - 4, base + 10), 6, fill=col, outline=(150, 130, 100), width=2)
        c.text((x + (bw - 4) / 2, top + 15), pdig(i), 18 if i != active else 22, (255, 255, 255) if i == active else INK, bold=True, rtl=False)
    if active >= 0:
        glow(c, x0 + active * bw + bw / 2, base - (active + 1) * 27, 130, (255, 236, 140), 0.65)
    caption(c, st)

def mode_clock(c, st):
    head(c, st)
    draw_eqs(c, st)
    hour = int(round(st.get('hour', 0))) % 12; minute = int(round(st.get('minute', 0)))
    cx, cy, r = PW / 2, 300, 132
    if eq_lines(st):
        cy = 304; r = 122
    if st.get('quiz'):
        cy, r = 258, 104
    c.circ(cx, cy, r + 12, fill=(190, 150, 100))
    c.circ(cx, cy, r + 4, fill=(255, 252, 244), outline=(140, 104, 70), width=4)
    for i in range(60):
        a = math.radians(i * 6 - 90)
        r0 = r - (10 if i % 5 else 16); r1 = r - 2
        c.line([(cx + r0 * math.cos(a), cy + r0 * math.sin(a)), (cx + r1 * math.cos(a), cy + r1 * math.sin(a))],
               (90, 80, 90) if i % 5 == 0 else (190, 180, 170), 3 if i % 5 == 0 else 1.5)
    for h in range(1, 13):
        a = math.radians(h * 30 - 90)
        c.text((cx + (r - 33) * math.cos(a), cy + (r - 33) * math.sin(a)), pdig(h), 23, INK, bold=True, rtl=False)
    def hand(angle_deg, length, col, w):
        a = math.radians(angle_deg - 90)
        ex, ey = cx + length * math.cos(a), cy + length * math.sin(a)
        c.line([(cx, cy), (ex, ey)], col, w)
        c.circ(ex, ey, w * 0.8, fill=col)
    hm = clamp(st.get('hi_hour', 0)); mm = clamp(st.get('hi_min', 0))
    if hm > 0.01:
        glow(c, cx, cy, 270, (255, 220, 160), 0.65 * hm)
    if mm > 0.01:
        glow(c, cx, cy, 290, (160, 235, 235), 0.65 * mm)
    if hour > 0:
        hand((hour % 12 + (minute / 60.0 if minute else 0)) * 30, r * 0.50, CORAL if hm > 0.3 else INK, 9)
    hand((minute if minute else 12) * 30 if minute == 0 else minute * 6, r * 0.74, (22, 150, 160) if mm > 0.3 else (60, 56, 70), 6)
    c.circ(cx, cy, 9, fill=(232, 115, 90), outline=(255, 255, 255), width=2.5)
    caption(c, st)

def mode_coin(c, st):
    head(c, st)
    draw_eqs(c, st)
    vals = st.get('vals') or [10, 5, 2, 1]
    n = st.get('cn', len(vals)) + 0.0
    cy = 282 if eq_lines(st) else 268
    def coin(cx, cy_, v, d=74, alpha=1.0):
        if alpha <= 0.02:
            return
        col = (244, 196, 70) if v >= 5 else ((198, 208, 220) if v == 2 else (232, 170, 100))
        c.circ(cx, cy_, d / 2, fill=col, outline=darker(col, 50), width=3)
        c.circ(cx, cy_, d / 2 - 6, fill=None, outline=lighter(col, 0.2), width=1.5)
        c.text((cx, cy_ - 1), pdig(v), 26 if d >= 60 else 18, (70, 52, 30), bold=True, rtl=False)
    if st.get('coineq', 0) > 0.5:
        coin(PW / 2 - 210, cy, 10, 86)
        c.text((PW / 2 - 128, cy), '=', 44, INK, bold=True, rtl=False)
        for rr in range(2):
            for cc in range(5):
                coin(PW / 2 - 78 + cc * 44, cy - 28 + rr * 56, 1, 40)
    else:
        m = min(len(vals), int(n))
        if m <= 0:
            return
        cw = min(104, (PW - 140) / m)
        x0 = PW / 2 - cw * (m - 1) / 2
        for i in range(m):
            u = clamp(n - i)
            if u > 0.01:
                coin(x0 + i * cw, cy, vals[i], 78, clamp(u * 2.5))
    caption(c, st)

@functools.lru_cache(maxsize=16)
def unit_spr(kindm, unit):
    """One measuring unit laid flat, exactly `unit` design-px wide, so units sit end to end with no gap."""
    spr = item(kindm, 'orange' if kindm == 'pencil' else 'blue', 72)
    if kindm == 'pencil':
        spr = spr.rotate(90, expand=True, resample=Image.BICUBIC)
    bb = spr.getbbox()
    if bb:
        spr = spr.crop(bb)
    w = int(unit * K)
    h = max(1, int(spr.size[1] * w / spr.size[0]))
    return spr.resize((w, h), Image.LANCZOS)

def mode_measure(c, st):
    head(c, st)
    draw_eqs(c, st)
    if st.get('two', 0) > 0.5:
        yy2 = 212 if st.get('quiz') else 232
        yy3 = 314 if st.get('quiz') else 350
        for ri, (lab, cnt, yy) in enumerate((('کتاب', 2, yy2), ('دفتر', 3, yy3))):
            hi_ = clamp(st.get('hi', 0)) if ri == 1 else 0
            c.text((150, yy - 34), lab, 22, TEAL, bold=True)
            bw = cnt * 88 + 26
            fill = (224, 246, 228) if (ri == 1 and hi_ > 0.5) else (238, 228, 208)
            ol = (46, 170, 96) if (ri == 1 and hi_ > 0.5) else (150, 120, 90)
            if ri == 1 and hi_ > 0.01:
                glow(c, 160 + bw / 2, yy + 14, bw * 1.1, (190, 245, 200), 0.7 * hi_)
            c.rr((160, yy - 18, 160 + bw, yy + 46), 12, fill=fill, outline=ol, width=3)
            for i in range(cnt):
                c.img(unit_spr('pencil', 88), 160 + 13 + i * 88 + 44, yy + 14, scale=1.0)
        caption(c, st)
        return
    kindm = st.get('kindm', 'pencil')
    maxn = 5 if kindm == 'pencil' else 4
    unit = 110
    tw = maxn * unit
    x0 = PW / 2 - tw / 2
    cy = 244
    c.rr((x0 - 10, cy - 34, x0 + tw + 10, cy + 26), 14, fill=(196, 150, 100), outline=(140, 100, 60), width=3)
    c.text((PW / 2, cy - 4), 'میز', 24, (255, 250, 240), bold=True)
    n = clamp(st.get('n', 0), 0, maxn)
    gap = st.get('gap', 0)
    step_ = unit + (26 if gap else 0)
    y2 = cy + 100
    if gap:
        x0 = PW / 2 - (maxn * unit + (maxn - 1) * 26) / 2
    # guide line from the table edge
    c.line([(x0, y2 - 40), (x0, y2 + 40)], (140, 100, 60), 3, False)
    for i in range(int(math.ceil(n))):
        u = clamp(n - i)
        if u <= 0.01:
            continue
        x = x0 + unit / 2 + i * step_
        c.img(unit_spr(kindm, unit), x, y2, scale=1.0, alpha=clamp(u * 2.5))
        if i > 0 and gap:
            xmark(c, x - step_ / 2, y2, 15, 1.0)
    if not gap and n > 0:
        badge_ok(c, PW - 44, y2, clamp(n / maxn), 'ok')
    caption(c, st)

def mode_symmetry(c, st):
    head(c, st)
    draw_eqs(c, st)
    cx, cy = PW / 2, 280
    if st.get('heart', 0) > 0.5:
        c.img(item('heart', 'pink', 220), cx, cy + 6, scale=1.0)
        dash(c, (cx, cy - 105), (cx, cy + 122), (120, 100, 130), 3.5, 13, 9)
        caption(c, st)
        return
    full = clamp(st.get('full', 1))
    wing_l = (250, 196, 214, 255); ol = (196, 110, 146, 255)
    c.ell((cx - 176, cy - 62, cx - 8, cy + 34), fill=wing_l, outline=ol, width=3)
    c.ell((cx - 146, cy + 14, cx - 8, cy + 112), fill=(252, 220, 232, 255), outline=ol, width=3)
    if full > 0.01:
        c.ell((cx + 8, cy - 62, cx + 176, cy + 34), fill=(250, 196, 214, int(255 * full)), outline=ol, width=3)
        c.ell((cx + 8, cy + 14, cx + 146, cy + 112), fill=(252, 220, 232, int(255 * full)), outline=ol, width=3)
    if st.get('paint', 0) > 0.01:
        pa = clamp(st['paint'])
        c.circ(cx - 62, cy - 10, 18, fill=(236, 96, 120, int(255 * pa)))
        if full > 0.5:
            c.circ(cx + 62, cy - 10, 18, fill=(236, 96, 120, int(255 * pa)))
    c.ell((cx - 7, cy - 44, cx + 7, cy + 96), fill=(92, 72, 96, 255))
    c.line([(cx, cy - 44), (cx - 20, cy - 80)], (92, 72, 96), 3); c.line([(cx, cy - 44), (cx + 20, cy - 80)], (92, 72, 96), 3)
    c.circ(cx - 20, cy - 82, 4, fill=(92, 72, 96)); c.circ(cx + 20, cy - 82, 4, fill=(92, 72, 96))
    dot = st.get('dot', 0)
    if dot >= 1:
        glow(c, cx - 104, cy - 34, 110, (170, 210, 255), 0.8)
        c.circ(cx - 104, cy - 34, 13, fill=(60, 120, 220), outline=(255, 255, 255), width=2.5)
    if dot >= 2:
        glow(c, cx + 104, cy - 34, 130, (255, 236, 140), 0.9)
        c.circ(cx + 104, cy - 34, 13, fill=(60, 120, 220), outline=(255, 255, 255), width=2.5)
        if full > 0.5:
            c.text((cx + 104, cy - 70), 'قرینه', 20, (60, 110, 200), bold=True)
    if st.get('fold', 1) > 0.5:
        dash(c, (cx, cy - 108), (cx, cy + 124), (120, 100, 130), 3.5, 13, 9)
    caption(c, st)

def mode_spatial(c, st):
    head(c, st)
    draw_eqs(c, st)
    if st.get('lr', 0) > 0.5:
        c.rr((170, 150, 600, 430), 22, fill=(250, 246, 236), outline=(226, 196, 146), width=2)
        c.img(item('ball', 'green', 96), 250, 290)
        c.text((250, 378), 'چپ', 26, TEAL, bold=True)
        c.img(item('ball', 'red', 96), 520, 290)
        c.text((520, 378), 'راست', 26, (210, 80, 70), bold=True)
        c.line([(385, 230), (385, 350)], (190, 180, 170), 3)
        caption(c, st)
        return
    qz = bool(st.get('quiz'))
    x0, x1 = (180, 440) if qz else (150, 470)
    y0, y1 = (122, 340) if qz else (140, 436)
    dh = y1 - y0 - 36
    mid = y0 + 18 + dh * 0.50
    c.rr((x0, y0, x1, y1), 18, fill=(214, 176, 126), outline=(150, 110, 70), width=4)
    c.rr((x0 + 18, y0 + 18, x1 - 18, mid - 7), 10, fill=(250, 240, 220), outline=(180, 144, 100), width=2)
    c.rr((x0 + 18, mid + 7, x1 - 18, y1 - 18), 10, fill=(250, 240, 220), outline=(180, 144, 100), width=2)
    tcy = (y0 + 18 + mid - 7) / 2; bcy = (mid + 7 + y1 - 18) / 2
    dsz = 66 if qz else 92
    topi = st.get('top', ''); boti = st.get('bottom', '')
    if topi:
        c.img(item(topi, 'brown' if topi == 'teddy' else 'red', dsz), (x0 + x1) / 2, tcy)
    if boti:
        c.img(item(boti, 'red' if boti == 'car' else 'brown', dsz), (x0 + x1) / 2, bcy)
    if st.get('hi', 0) > 0.01:
        glow(c, (x0 + x1) / 2, tcy, 190, (255, 236, 140), 0.7 * clamp(st['hi']))
        c.rr((x0 + 24, y0 + 24, x1 - 24, mid - 13), 10, fill=None, outline=(46, 170, 96), width=4)
    c.text((610, tcy - 38), 'بالا', 26, TEAL, bold=True)
    c.line([(660, tcy - 8), (586, tcy - 8)], TEAL, 5); c.poly([(578, tcy - 8), (596, tcy - 19), (596, tcy + 3)], fill=TEAL)
    c.text((610, bcy - 36), 'پایین', 26, CORAL, bold=True)
    c.line([(660, bcy - 6), (586, bcy - 6)], CORAL, 5); c.poly([(578, bcy - 6), (596, bcy - 17), (596, bcy + 5)], fill=CORAL)
    caption(c, st)

MODES = dict(row=mode_row, eq=mode_eq, groups=mode_groups, numberline=mode_numberline, frame=mode_frame,
             shape=mode_shape, pattern=mode_pattern, bundle=mode_bundle, tally=mode_tally, stairs=mode_stairs,
             clock=mode_clock, coin=mode_coin, measure=mode_measure, symmetry=mode_symmetry, spatial=mode_spatial)

def panel_options(c, st):
    if not st.get('quiz'):
        return
    opts = st.get('opts') or []
    m = len(opts)
    ox = [PW / 2 + (1 - i) * 166 for i in range(3)]
    if m == 2:
        ox = [PW / 2 - 96, PW / 2 + 96]
    for i, o in enumerate(opts):
        sel = int(st.get('opt_sel', -1)) == i
        corr = st.get('opt_ok', 0) > 0.5 and i == st.get('opt_right', 0)
        fill = (200, 240, 214) if corr else ((226, 236, 255) if sel else (255, 255, 255))
        ol = (46, 170, 96) if corr else ((70, 110, 220) if sel else (180, 170, 190))
        w = 70 if m == 2 else 62
        c.rr((ox[i] - w, PH - 98, ox[i] + w, PH - 40), 18, fill=fill, outline=ol, width=3.2 if (sel or corr) else 2)
        c.text((ox[i], PH - 69), o, 27 if len(o) > 3 else 31, INK, bold=True)

def panel(st, cd=-1, hero=False):
    c = Cv(PW, PH, 2)
    c.rr((0, 6, PW, PH), 26, fill=(0, 0, 0, 28))
    c.rr((0, 0, PW, PH - 6), 26, fill=(255, 252, 243, 252), outline=(226, 196, 146), width=3)
    if hero:
        cy = 260
        xs = [PW / 2 + o for o in (-196, -98, 0, 98, 196)]
        for i, x in enumerate(xs):
            c.img(item('star', ['yellow', 'red', 'teal', 'blue', 'pink'][i], 78), x, cy - 10 + (8 if i % 2 else -8))
        return c.done()
    mode = st.get('mode', 'row')
    (MODES.get(mode) or mode_row)(c, st)
    panel_options(c, st)
    if st.get('quiz') and cd >= 0:
        tot = 8.0
        c.circ(PW - 52, 50, 32, fill=(255, 255, 255), outline=(210, 200, 190), width=2.5)
        c.arc((PW - 84, 18, PW - 20, 82), -90, -90 + 360 * (cd / tot), CORAL, 5.5)
        c.text((PW - 52, 50), pdig(int(math.ceil(cd))), 30, INK, bold=True, rtl=False)
        c.text((PW - 96, 51), 'فکر کن…', 19, (110, 100, 120), anchor='rm', bold=True)
    badge_ok(c, 46, 46, st.get('ok', 0), 'ok')
    return c.done()

def _fz(v):
    if isinstance(v, dict):
        return tuple(sorted((k, _fz(x)) for k, x in v.items()))
    if isinstance(v, (list, tuple)):
        return tuple(_fz(x) for x in v)
    if isinstance(v, float):
        return round(v, 2)
    return v

@functools.lru_cache(maxsize=128)
def panel_cached(key):
    st = dict(key)
    cd = st.pop('_cd')
    if 'G' in st:
        st['G'] = [dict(g) for g in st['G']]
    return panel(st, cd)

def frame(st, t, cd=-1, hero=False):
    img = R.background().copy()
    if hero:
        pn = panel(st, -1, hero=True)
    else:
        kd = {k: _fz(v) for k, v in st.items() if not k.startswith('_')}
        kd['_cd'] = round(cd, 1) if cd >= 0 else -1.0
        pn = panel_cached(tuple(sorted(kd.items())))
    img.paste(pn, (int(PX * K), int(PY * K)), pn)
    if not hero:
        d = ImageDraw.Draw(img, 'RGBA')
        hx, hy = int((PX + PW) * K), int(46 * K)
        ft = font(26 * K, True); tx = shape('ریاضی‌یار هانا · پایهٔ اول')
        bb = d.textbbox((hx, hy), tx, font=ft, anchor='rm')
        d.rounded_rectangle([bb[0] - 18, bb[1] - 10, bb[2] + 18, bb[3] + 10], radius=22, fill=(255, 250, 240, 225))
        d.text((hx, hy), tx, font=ft, fill=(120, 70, 40), anchor='rm')
    bob = 5 * math.sin(2 * math.pi * 0.42 * t)
    sh = R.hana_shadow()
    sw = int(sh.size[0] * 1.0)
    img.paste(sh, (int(R.HANA_CX - sw / 2), int(R.HANA_BASE - 34)), sh)
    hs = R.hana_spr(st.get('pose', 'greet'))
    img.paste(hs, (int(R.HANA_CX - hs.size[0] / 2), int(R.HANA_BASE - R.HANA_H + bob)), hs)
    return img
