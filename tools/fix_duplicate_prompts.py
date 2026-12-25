#!/usr/bin/env python3
"""Rewrite prompts that are reused verbatim across sections/lessons.

The rewrite keeps the mathematical expression untouched (so answers stay
correct) and only varies the story context: the child name in the prompt and/or
a lead-in sentence. The same change is applied to every copy of a question
(lesson embedded copy, standalone files) so the copies stay identical.
"""
import glob
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CONTENT = os.path.join(ROOT, "app", "src", "main", "assets", "content_v2")

NAMES = [
    "هانا", "سارا", "مینا", "نرگس", "رها", "نیلوفر", "آرزو", "بهار", "پریسا", "ترانه",
    "ثنا", "زهرا", "سوگند", "شیرین", "فرشته", "کتایون", "گلنار", "لیلا", "مریم", "نازنین",
    "هستی", "یاسمن", "آیدا", "باران", "پرنیا", "ترمه", "چکامه", "دریا", "رعنا", "ژاله",
    "سپیده", "شبنم", "طناز", "عطیه", "غزل", "فاطمه", "قمر", "کیمیا", "لیان", "ملیکا",
    "نگار", "هلیا", "یگانه", "آوا", "بیتا", "پانیذ", "تینا", "حنانه", "خاطره", "دنیا",
    "رونیکا", "ستایش", "شایسته", "صبا", "ضحا", "طهورا", "عسل", "فرنیا", "کیانا", "لنا",
    "ماهان", "نیکا", "ورینا", "هیراد", "یاسمین", "آرشیدا", "بهرام", "پویا", "تیام", "حسام",
    "دانیال", "رادین", "سامان", "شایان", "صدرا", "طاها", "عرفان", "فرهاد", "کیان", "ماهور",
    "نوید", "هومن", "یاسین", "آرمین", "بردیا", "پارسا", "توران", "حسین", "رامین", "سینا",
    "شهریار", "صالح", "طاهر", "علی", "فرزاد", "کاوه", "مانی", "نیما", "هاشم", "یوسف",
]
KNOWN_NAMES = sorted(set(NAMES) | {"هانا", "امیر", "رضا", "محمد", "احمد", "مهدی", "زینب", "سمانه"}, key=len, reverse=True)

# Non-numeric lead-in phrases. None contains a digit so arithmetic parsing is not affected.
LEAD_INS = [
    "خوب به تصویر نگاه کن؛", "با دقت فکر کن؛", "آرام بخوان و پاسخ بده؛", "اینجا یک تمرین تازه است؛",
    "هانا کنارت نشسته است؛", "قدم به قدم پیش برو؛", "اول صورت مسئله را کامل بخوان؛", "با حوصله تصمیم بگیر؛",
    "پاسخ درست را پیدا کن؛", "به جزئیات خوب دقت کن؛", "این تمرین را با دقت حل کن؛", "کمی فکر کن و انتخاب کن؛",
    "دوباره نگاه کن و جواب بده؛", "تمرین بعدی آماده است؛", "با تمرکز پیش برو؛", "خوب گوش کن؛",
]

SECTIONS = [
    ("guided", "lessons", "{lid}_lesson.json", "guided_activities"),
    ("independent", "lessons", "{lid}_independent_30q.json", "questions"),
    ("remedial", "remedial", "{lid}_remedial.json", "questions"),
    ("assessment", "assessments", "{lid}_assessment.json", "questions"),
]


def has_digit(s):
    return any(ch.isdigit() or ch in "۰۱۲۳۴۵۶۷۸۹" for ch in s)


def replace_name(prompt, new_name):
    for nm in KNOWN_NAMES:
        idx = prompt.find(" " + nm + " ")
        if idx != -1:
            return prompt[: idx + 1] + new_name + prompt[idx + 1 + len(nm):], True
        if prompt.startswith(nm + " "):
            return new_name + prompt[len(nm):], True
    return prompt, False


def main():
    manifest = json.load(open(os.path.join(CONTENT, "CONTENT_MANIFEST.json"), encoding="utf-8"))
    lids = [e["lesson_id"] for e in manifest["lessons"]]

    # Occurrent list in audit order, plus worked examples at the end.
    occ = []  # (lid, kind, key, id, prompt)
    for lid in lids:
        for kind, sub, pat, key in SECTIONS:
            data = json.load(open(os.path.join(CONTENT, sub, pat.format(lid=lid)), encoding="utf-8"))
            for q in data[key]:
                occ.append([lid, kind, key, q["question_id"], q["prompt_fa"]])
        ex = json.load(open(os.path.join(CONTENT, "lessons", f"{lid}_examples.json"), encoding="utf-8"))
        for e in ex["worked_examples"]:
            occ.append([lid, "examples", "worked_examples", e["example_id"], e["prompt_fa"]])

    seen = set()
    name_idx = 0
    lead_idx = 0
    rewrites = {}  # question_id -> new prompt
    for rec in occ:
        _, _, _, qid, prompt = rec
        if prompt not in seen:
            seen.add(prompt)
            continue
        original = prompt
        candidate = None
        # Try a fresh name first.
        for attempt in range(len(NAMES)):
            nm = NAMES[(name_idx + attempt) % len(NAMES)]
            cand, changed = replace_name(original, nm)
            if changed and cand not in seen:
                candidate = cand
                name_idx = (name_idx + attempt + 1) % len(NAMES)
                break
        if candidate is None:
            # No known name: add a lead-in phrase, with a name-based suffix if needed.
            for attempt in range(len(LEAD_INS)):
                lead = LEAD_INS[(lead_idx + attempt) % len(LEAD_INS)]
                cand = f"{lead} {original}"
                if cand not in seen:
                    candidate = cand
                    lead_idx = (lead_idx + attempt + 1) % len(LEAD_INS)
                    break
        if candidate is None or candidate in seen:
            raise SystemExit(f"Could not rewrite duplicate prompt for {qid}: {original[:60]}")
        seen.add(candidate)
        rewrites[qid] = candidate
        rec[4] = candidate

    # Apply rewrites to every file that stores a copy of the question.
    changed_ids = set()
    files = glob.glob(os.path.join(CONTENT, "**", "*.json"), recursive=True)
    for path in files:
        if os.path.basename(path) in ("CONTENT_MANIFEST.json", "GRADES_CURRICULUM_STRUCTURE.json"):
            continue
        try:
            data = json.load(open(path, encoding="utf-8"))
        except Exception:
            continue
        dirty = False

        def walk(node):
            nonlocal dirty
            if isinstance(node, dict):
                qid = node.get("question_id") or node.get("example_id")
                if qid in rewrites and "prompt_fa" in node:
                    node["prompt_fa"] = rewrites[qid]
                    changed_ids.add(qid)
                    dirty = True
                for v in node.values():
                    walk(v)
            elif isinstance(node, list):
                for v in node:
                    walk(v)

        walk(data)
        if dirty:
            with open(path, "w", encoding="utf-8", newline="\n") as fh:
                json.dump(data, fh, ensure_ascii=False, indent=2)
                fh.write("\n")

    missing = set(rewrites) - changed_ids
    print(f"occurrences={len(occ)} rewritten={len(rewrites)} applied_ids={len(changed_ids)} missing={len(missing)}")
    if missing:
        print("MISSING:", sorted(missing)[:10])
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
