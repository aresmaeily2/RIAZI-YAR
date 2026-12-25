#!/usr/bin/env python3
"""Pick Firebase Test Lab devices for the real-device matrix.

Input: JSON from `gcloud firebase test android models list --format=json`.
Output (stdout): one `model=X,version=Y,locale=en,orientation=portrait` line per device.
A markdown note of the choices (and any nearest-API substitution) is written to the path in argv[3].
Usage: testlab_select_devices.py models.json physical|virtual note.md [api ...]
(virtual picks the smallest-screen phone per API, for small-screen smoke checks)
"""
import json, sys

models = json.load(open(sys.argv[1]))
mode = sys.argv[2]
note_path = sys.argv[3]
apis = [int(a) for a in sys.argv[4:]] or [29, 30, 31, 33, 34]
want_form = "PHYSICAL" if mode == "physical" else "VIRTUAL"
CAP = {"DEVICE_CAPACITY_HIGH": 3, "DEVICE_CAPACITY_MEDIUM": 2, "DEVICE_CAPACITY_LOW": 1, "DEVICE_CAPACITY_NONE": 0}


def deprecated_for(m, v):
    for t in m.get("tags") or []:
        if t == "deprecated" or t == f"deprecated={v}":
            return True
    return False


def capacity(m, v):
    for p in m.get("perVersionInfo") or []:
        if str(p.get("versionId")) == str(v):
            return CAP.get(p.get("deviceCapacity", ""), 1)
    return 1


pool = [m for m in models if (m.get("form") or "").upper() == want_form]
used, pairs, chosen = set(), set(), {}


def cands(v):
    return [m for m in pool if str(v) in [str(x) for x in (m.get("supportedVersionIds") or [])]
            and not deprecated_for(m, v) and capacity(m, v) > 0 and (m["id"], v) not in pairs]


def take(api, version, c):
    def dp_height(m):
        try:
            return int(m.get("screenY")) * 160 / int(m.get("screenDensity"))
        except Exception:
            return 10_000

    def score(m):
        if mode != "physical":
            # virtual runs are for small-screen checks: smallest phone screen first
            return (m["id"] not in used, (m.get("formFactor") or "PHONE") == "PHONE", -dp_height(m), m["id"])
        return (m["id"] not in used, capacity(m, version),
                (m.get("formFactor") or "PHONE") == "PHONE",
                (m.get("manufacturer") or "").lower() in ("google", "samsung"), m["id"])
    best = max(c, key=score)
    used.add(best["id"]); pairs.add((best["id"], version))
    chosen[api] = (best, version)


# Pass 1: exact API matches, scarcest first. Pass 2: nearest API for the rest.
for api in sorted(apis, key=lambda a: len(cands(a))):
    if cands(api):
        take(api, api, cands(api))
allv = sorted({int(x) for m in pool for x in (m.get("supportedVersionIds") or []) if str(x).isdigit()})
for api in apis:
    if api in chosen:
        continue
    for v in sorted(allv, key=lambda v: (abs(v - api), -v)):
        if cands(v):
            take(api, v, cands(v))
            break

lines, notes = [], []
for api in apis:
    if api not in chosen:
        notes.append(f"- API {api}: no {want_form.lower()} model available; skipped")
        continue
    best, version = chosen[api]
    lines.append(f"model={best['id']},version={version},locale=en,orientation=portrait")
    sub = "" if version == api else f" (no {want_form.lower()} model on API {api}; nearest API {version} used)"
    cap = {v: k for k, v in CAP.items()}.get(capacity(best, version), "?").replace("DEVICE_CAPACITY_", "").lower()
    notes.append(f"- API {api}: `{best['id']}` {best.get('manufacturer','')} {best.get('name','')}, Android API {version}, capacity {cap}{sub}")

open(note_path, "w").write("\n".join(notes) + "\n")
print("\n".join(lines))
