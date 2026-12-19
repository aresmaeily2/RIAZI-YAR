# -*- coding: utf-8 -*-
"""Spec helpers for the G1 lesson film definitions."""
DEFAULTS = dict(mode='row', pose='greet', head='', caption='', eq=[], eqn=0, ans='', eqs=0,
                n=0, cross=0, hi=0, kind='apple', color='', cols=[], sizes=[], d=84, badges=0,
                quiz=0, opts=[], opt_right=0, opt_sel=-1, opt_ok=0, solved=0, ok=0,
                G=[], g0=0, g1=0, g2=0, hi0=0, hi1=0, hi2=0, cross0=0, cross1=0, cross2=0, ansg=-1,
                pos=0, hops=0, start=0, dir=1, max=5, marker='frog', mcol='green', sstep=1,
                five=0, r=0, y=0, r2=0, y2=0, show2=0, out=0, hidden=0, c1='red', c2='yellow',
                shape='square', sides=0, corners=0, rot=0, pat='', pn=0, fill=0, anscode='R', glow_all=0, glow=-1,
                tens=0, ones=0, board=0, marks=0, stp=-1, hour=0, minute=0, hi_hour=0, hi_min=0,
                vals=[], cn=0, coineq=0, two=0, gap=0, kindm='pencil', fold=1, dot=0, paint=0, full=1, heart=0,
                top='', bottom='', lr=0)

def P(f, **kw):
    d = {'_dur': kw.pop('_dur', 0.4)}
    d.update(kw)
    return (f, d)

def EQ(f, n, step=0.085):
    return [P(round(f + i * step, 2), eqn=i + 1, _dur=0.26) for i in range(n)]

def S(mode, pose, head='', caption='', atf=None, **kw):
    d = dict(mode=mode, pose=pose, head=head, caption=caption)
    if atf:
        d['atf'] = atf
    d.update(kw)
    return d

def LSN(num, title, scenes, q):
    assert len(scenes) == 6, (num, len(scenes))
    return dict(no=num, title=title, scenes=scenes, q=q)

def Q(opts, right, prompt, expl):
    return dict(opts=opts, right=right, prompt=prompt, expl=expl)
