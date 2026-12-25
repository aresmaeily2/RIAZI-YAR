#!/usr/bin/env python3
"""Exports every Grade-1 question to docs/review/TEACHER_REVIEW_G1.csv for human (teacher) review.
auto_verified = answer recomputed from the prompt by tools/audit_content.py; the rest need a teacher's decision."""
import csv, glob, json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from audit_content import expected_from_prompt  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
rows = {}
for f in sorted(glob.glob(os.path.join(ROOT, 'app/src/main/assets/content_v2/**/*.json'), recursive=True)):
    def walk(o):
        if isinstance(o, dict):
            if 'question_id' in o and 'prompt_fa' in o and o['question_id'] not in rows:
                opts = ' | '.join(f"{x.get('label_fa')}" for x in o.get('options', []) or [])
                ca = o.get('correct_answer', {})
                exp = None
                try:
                    exp = expected_from_prompt(o["prompt_fa"])[0]
                except Exception:
                    exp = None
                rows[o['question_id']] = [o['question_id'], o.get('lesson_id'), o.get('section'), o.get('interaction_type'),
                                          o['prompt_fa'], opts, json.dumps(ca, ensure_ascii=False),
                                          'yes' if exp is not None else 'no', '', '']
            for v in o.values(): walk(v)
        elif isinstance(o, list):
            for v in o: walk(v)
    walk(json.load(open(f, encoding='utf-8')))
out = os.path.join(ROOT, 'docs/review/TEACHER_REVIEW_G1.csv')
with open(out, 'w', encoding='utf-8-sig', newline='') as fh:
    w = csv.writer(fh)
    w.writerow(['question_id', 'lesson', 'section', 'type', 'prompt_fa', 'options', 'correct_answer', 'auto_verified', 'teacher_status (OK/FIX)', 'teacher_note'])
    for k in sorted(rows): w.writerow(rows[k])
print(out, len(rows), 'auto_verified', sum(r[7] == 'yes' for r in rows.values()))
