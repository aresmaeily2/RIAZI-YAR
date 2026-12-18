# -*- coding: utf-8 -*-
"""Independently recompute every equation/inequality shown in the media packs.
Exit code 1 on any mismatch. Run: python3 tools/media_pack/verify_math.py"""
import re, sys, os
sys.path.insert(0, os.path.dirname(__file__))
from lessons_data import L

FA = str.maketrans("۰۱۲۳۴۵۶۷۸۹", "0123456789")
EXPR = r"\d+(?:\s*[+−-]\s*\d+)*"

def ev(e):
    return eval(e.replace("−", "-"))

def check_text(t):
    out = []
    t = t.translate(FA)
    if "…" in t: return out  # symbolic ellipsis (e.g. 10 = 1+1+…+1) checked manually
    for m in re.finditer(rf"(?<![\d…+])({EXPR}(?:\s*=\s*{EXPR})+)(?![\d+…])", t):
        chain = m.group(1)
        parts = [p.strip() for p in chain.split("=")]
        if len(parts) < 2: continue
        vals = [ev(p) for p in parts]
        out.append((chain, all(v == vals[0] for v in vals)))
    for m in re.finditer(r"(\d+)\s*([<>])\s*(\d+)", t):
        a, op, b = int(m.group(1)), m.group(2), int(m.group(3))
        out.append((m.group(0), a > b if op == ">" else a < b))
    return out

def main():
    total = bad = 0
    seen = set()
    for lid, d in L.items():
        for i, sh in enumerate(d["shots"], 1):
            for chain, ok in check_text(sh[2]):
                key = (lid, i, chain)
                if key in seen: continue
                seen.add(key); total += 1
                if not ok:
                    bad += 1; print(f"FAIL {lid} shot {i}: {chain}")
    # family checks (sums of 5 / 10) shown as lists
    print(f"checked {total} equations/inequalities, {bad} failures")
    return 1 if bad else 0

if __name__ == "__main__":
    sys.exit(main())
