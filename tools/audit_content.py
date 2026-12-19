#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Independent content audit for Hana Math 3.0.0 (Grade 1, content_v2).

This script does NOT trust the existing JUnit test. It re-reads every JSON file
under app/src/main/assets/content_v2 and recomputes answers from the visible
prompt text wherever the prompt contains an arithmetic expression or a
comparison, then compares the result with interaction_payload.target_value and
correct_answer.value / option_id.

Usage:  python tools/audit_content.py [--json-out report.json]
Exit code 0 = no blocking errors, 1 = blocking errors found.
"""
import glob
import json
import os
import re
import sys
from collections import Counter, defaultdict

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CONTENT = os.path.join(ROOT, "app", "src", "main", "assets", "content_v2")

FA_DIGITS = str.maketrans("۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩", "01234567890123456789")
ISOLATE = "\u2066\u2067\u2068\u2069"


def fa_to_int(s):
    return int(s.translate(FA_DIGITS))


def strip_isolates(s):
    return "".join(ch for ch in s if ch not in ISOLATE)


EQ2_RE = re.compile(
    r"([۰-۹0-9]+)\s*([−\-+×*÷/])\s*([۰-۹0-9]+)\s*([−\-+×*÷/])\s*([۰-۹0-9]+)\s*=\s*[؟?]"
)
EQ_RE = re.compile(
    r"([۰-۹0-9]+)\s*([−\-+×*÷/])\s*([۰-۹0-9]+)\s*=\s*[؟?]"
)
CMP_RE = re.compile(
    r"(بزرگ‌تر|بزرگتر|کوچک‌تر|کوچکتر)\s*بین\s*([۰-۹0-9]+)\s*و\s*([۰-۹0-9]+)"
)


def compute_equation(a, op, b):
    if op in ("−", "-"):
        return a - b
    if op == "+":
        return a + b
    if op in ("×", "*"):
        return a * b
    if op in ("÷", "/"):
        if b == 0 or a % b != 0:
            return None
        return a // b
    return None


def expected_from_prompt(prompt):
    """Return (expected_int, kind) computed from the prompt text, or (None, None)."""
    text = strip_isolates(prompt)
    m = EQ2_RE.search(text)
    if m:
        a, op1, b, op2, c = fa_to_int(m.group(1)), m.group(2), fa_to_int(m.group(3)), m.group(4), fa_to_int(m.group(5))
        mid = compute_equation(a, op1, b)
        if mid is not None:
            val = compute_equation(mid, op2, c)
            if val is not None:
                return val, f"two_step:{a}{op1}{b}{op2}{c}"
    m = EQ_RE.search(text)
    if m:
        a, op, b = fa_to_int(m.group(1)), m.group(2), fa_to_int(m.group(3))
        val = compute_equation(a, op, b)
        if val is not None:
            return val, f"equation:{a}{op}{b}"
    m = CMP_RE.search(text)
    if m:
        word, x, y = m.group(1), fa_to_int(m.group(2)), fa_to_int(m.group(3))
        if "بزرگ" in word:
            return max(x, y), "compare:max"
        return min(x, y), "compare:min"
    return None, None


def audit_question(q, where, errors, warnings, stats):
    qid = q.get("question_id", "?")
    prompt = q.get("prompt_fa", "")
    payload = q.get("interaction_payload") or {}
    ans = q.get("correct_answer") or {}
    opts = q.get("options") or []
    fb = q.get("feedback_policy") or {}
    itype = q.get("interaction_type")

    def err(msg):
        errors.append(f"{where} {qid}: {msg}")

    def warn(msg):
        warnings.append(f"{where} {qid}: {msg}")

    if itype not in stats["types_seen"]:
        err(f"unsupported interaction_type {itype!r}")

    target = payload.get("target_value")
    if target is None:
        err("missing interaction_payload.target_value")
    if ans.get("value") is None:
        err("missing correct_answer.value")
    elif target is not None and ans.get("value") != target:
        err(f"correct_answer.value={ans.get('value')} != interaction_payload.target_value={target}")

    # Spoiler labels must never appear
    for text in [prompt] + [o.get("label_fa", "") for o in opts]:
        if "(صحیح)" in text or "(نادرست)" in text:
            err("spoiler label '(صحیح)'/'(نادرست)' found in visible text")

    # Recompute the answer from the prompt
    expected, kind = expected_from_prompt(prompt)
    if expected is not None:
        stats["recomputed"] += 1
        if target is not None and expected != target:
            err(f"answer mismatch [{kind}]: prompt implies {expected}, stored target is {target}")
        for o in opts:
            if o.get("value") is not None and o.get("value", 0) < 0:
                err("negative option value")
    else:
        stats["not_recomputable"][itype] += 1

    # Option structure checks
    if opts:
        ids = [o.get("id") for o in opts]
        labels = [o.get("label_fa") for o in opts]
        if len(set(ids)) != len(ids):
            err("duplicate option ids")
        if len(set(labels)) != len(labels):
            err("duplicate option labels within one question")
        if len(opts) < 3:
            warn(f"only {len(opts)} options")
        oid = ans.get("option_id")
        match = [o for o in opts if o.get("id") == oid]
        if not match:
            err(f"correct option_id {oid!r} not found in options")
        else:
            if match[0].get("value") != ans.get("value"):
                err(
                    f"correct option value {match[0].get('value')} != correct_answer.value {ans.get('value')}"
                )
            correct_opts = [o for o in opts if o.get("value") == ans.get("value")]
            if len(correct_opts) != 1:
                err(f"{len(correct_opts)} options carry the correct value (must be exactly 1)")
        if ans.get("option_id") is None:
            err("options present but correct_answer.option_id is null")
    else:
        if ans.get("option_id") is not None:
            warn("option_id set on a non-choice question")

    # Hint / feedback quality
    if fb.get("show_immediate_feedback"):
        if not fb.get("hint_on_first_error_fa"):
            err("missing hint_on_first_error_fa")
        if not fb.get("scaffolded_hint_fa"):
            warn("missing scaffolded_hint_fa")
    for key in ("success_message_fa", "post_submit_feedback_fa"):
        if not fb.get(key):
            warn(f"missing {key}")

    # Objects in the prompt should not mention quantity words contradicting the target
    stats["prompts"].append((where, qid, prompt, target))

    return prompt


def main():
    errors, warnings = [], []
    stats = {"types_seen": set(), "recomputed": 0, "not_recomputable": Counter(), "prompts": []}
    report = {}

    with open(os.path.join(CONTENT, "CONTENT_MANIFEST.json"), encoding="utf-8") as fh:
        manifest = json.load(fh)
    disk_json = glob.glob(os.path.join(CONTENT, "**", "*.json"), recursive=True)
    if manifest.get("total_json_files") != len(disk_json):
        errors.append(
            f"manifest total_json_files={manifest.get('total_json_files')} but disk has {len(disk_json)}"
        )
    if len(manifest.get("lessons", [])) != 39:
        errors.append(f"manifest lists {len(manifest.get('lessons', []))} lessons, expected 39")

    # Supported interaction types are declared by the shipped interaction specs
    for spec_path in glob.glob(os.path.join(CONTENT, "interactions", "interaction_*.json")):
        with open(spec_path, encoding="utf-8") as fh:
            spec = json.load(fh)
        itype = spec.get("interaction_type") or spec.get("type")
        if itype:
            stats["types_seen"].add(itype)

    per_lesson = {}
    global_prompt_counts = Counter()
    for entry in manifest.get("lessons", []):
        lid = entry["lesson_id"]
        lesson_path = os.path.join(CONTENT, "lessons", f"{lid}_lesson.json")
        indep_path = os.path.join(CONTENT, "lessons", f"{lid}_independent_30q.json")
        ex_path = os.path.join(CONTENT, "lessons", f"{lid}_examples.json")
        rem_path = os.path.join(CONTENT, "remedial", f"{lid}_remedial.json")
        asm_path = os.path.join(CONTENT, "assessments", f"{lid}_assessment.json")

        loaded = {}
        for tag, path in [("lesson", lesson_path), ("independent", indep_path), ("examples", ex_path), ("remedial", rem_path), ("assessment", asm_path)]:
            if not os.path.exists(path):
                errors.append(f"{lid}: missing file {os.path.relpath(path, CONTENT)}")
                continue
            with open(path, encoding="utf-8") as fh:
                loaded[tag] = json.load(fh)

        if "lesson" not in loaded:
            continue
        lesson = loaded["lesson"]
        indep = loaded.get("independent", {}).get("questions", [])
        examples = loaded.get("examples", {}).get("worked_examples", [])
        guided = lesson.get("guided_activities", [])
        remedial = loaded.get("remedial", {}).get("questions", [])
        assessment = loaded.get("assessment", {}).get("questions", [])

        counts = {"independent": len(indep), "examples": len(examples), "guided": len(guided), "remedial": len(remedial), "assessment": len(assessment)}
        if len(indep) != 30:
            errors.append(f"{lid}: independent practice has {len(indep)} questions, expected 30")
        if len(examples) != 3:
            errors.append(f"{lid}: {len(examples)} worked examples, expected 3")
        if len(guided) != 3:
            errors.append(f"{lid}: {len(guided)} guided activities, expected 3")
        if len(remedial) != 5:
            errors.append(f"{lid}: {len(remedial)} remedial questions, expected 5")
        if len(assessment) != 5:
            errors.append(f"{lid}: {len(assessment)} assessment questions, expected 5")

        # Embedded copies inside the lesson must match the standalone files
        if lesson.get("independent_practice_questions", []) != indep:
            errors.append(f"{lid}: lesson.independent_practice_questions differs from independent_30q file")
        if lesson.get("worked_examples", []) != examples:
            errors.append(f"{lid}: lesson.worked_examples differs from examples file")

        prompts = []
        for q in guided:
            prompts.append(audit_question(q, f"{lid}/guided", errors, warnings, stats))
        for q in indep:
            prompts.append(audit_question(q, f"{lid}/independent", errors, warnings, stats))
        for q in remedial:
            prompts.append(audit_question(q, f"{lid}/remedial", errors, warnings, stats))
        for q in assessment:
            prompts.append(audit_question(q, f"{lid}/assessment", errors, warnings, stats))
        for ex in examples:
            if not ex.get("prompt_fa"):
                errors.append(f"{lid}: worked example without prompt_fa")
            if not ex.get("step_by_step_solution_fa"):
                errors.append(f"{lid}: worked example without step_by_step_solution_fa")

        # Duplicate prompts within the same lesson
        dup = [p for p, c in Counter(prompts).items() if c > 1]
        if dup:
            warnings.append(f"{lid}: {len(dup)} duplicate prompt(s) inside the lesson")
        for p in prompts:
            global_prompt_counts[p] += 1

        objectives = lesson.get("learning_objectives_fa", [])
        if len(objectives) < 2:
            warnings.append(f"{lid}: fewer than 2 learning objectives")
        if not lesson.get("warm_up_story_fa"):
            errors.append(f"{lid}: missing warm_up_story_fa")
        if not lesson.get("prerequisites_fa"):
            warnings.append(f"{lid}: missing prerequisites_fa")
        if not lesson.get("concept_discovery", {}).get("discovery_steps_fa"):
            warnings.append(f"{lid}: concept discovery has no discovery_steps_fa")

        per_lesson[lid] = {
            "counts": counts,
            "unique_prompts": len(set(prompts)),
            "visual_model_type": lesson.get("visual_model_type"),
            "interaction_types": dict(Counter(q.get("interaction_type") for q in indep)),
            "title_fa": lesson.get("title_fa"),
        }

    cross_dupes = {p: c for p, c in global_prompt_counts.items() if c > 1}
    if cross_dupes:
        warnings.append(
            f"{len(cross_dupes)} prompt(s) are reused verbatim across sections/lessons"
        )

    # Near-duplicates: prompts identical except for their numbers (template reuse).
    def _norm(t):
        return re.sub(r"[0-9\u06F0-\u06F9\u0660-\u0669]+", "#", t).strip()
    near_counts = Counter(_norm(p[2]) for p in stats["prompts"])
    near_dupes = {k: c for k, c in near_counts.items() if c > 1}
    if near_dupes:
        warnings.append(f"{len(near_dupes)} prompt template(s) differ only by numbers ({sum(near_dupes.values())} questions)")

    # Grade structure honesty
    with open(os.path.join(CONTENT, "GRADES_CURRICULUM_STRUCTURE.json"), encoding="utf-8") as fh:
        grades = json.load(fh)
    g1 = next((g for g in grades.get("grades", []) if g.get("grade") == 1), None)
    if not g1 or g1.get("total_lessons") != 39:
        errors.append("Grade 1 structure does not declare 39 lessons")
    for g in grades.get("grades", []):
        if g.get("grade", 1) > 1 and g.get("is_playable"):
            errors.append(f"Grade {g.get('grade')} is marked playable without content files")

    report = {
        "content_dir": os.path.relpath(CONTENT, ROOT),
        "json_files_on_disk": len(disk_json),
        "lessons": len(per_lesson),
        "questions_audited": len(stats["prompts"]),
        "answers_recomputed_from_prompt": stats["recomputed"],
        "not_recomputable_by_type": dict(stats["not_recomputable"]),
        "blocking_errors": errors,
        "warnings": warnings,
        "cross_reused_prompts": len(cross_dupes),
        "near_duplicate_templates": len(near_dupes),
        "per_lesson": per_lesson,
    }

    out_path = None
    if "--json-out" in sys.argv:
        out_path = sys.argv[sys.argv.index("--json-out") + 1]
        with open(out_path, "w", encoding="utf-8") as fh:
            json.dump(report, fh, ensure_ascii=False, indent=1)

    print(f"JSON files on disk: {len(disk_json)}")
    print(f"Lessons audited: {len(per_lesson)}")
    print(f"Questions audited: {len(stats['prompts'])}")
    print(f"Answers recomputed from prompt text: {stats['recomputed']}")
    print(f"Not recomputable by type: {dict(stats['not_recomputable'])}")
    print(f"Prompts reused verbatim across lessons/sections: {len(cross_dupes)}")
    print(f"Prompt templates differing only by numbers: {len(near_dupes)}")
    print(f"Blocking errors: {len(errors)}")
    print(f"Warnings: {len(warnings)}")
    for e in errors[:40]:
        print("ERROR:", e)
    for w in warnings[:15]:
        print("WARN:", w)
    if out_path:
        print("JSON report:", out_path)
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
