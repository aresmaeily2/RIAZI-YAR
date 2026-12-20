#!/usr/bin/env python3
"""Applies teacher corrections from TEACHER_REVIEW_G1.csv: rows with status FIX and a note 'prompt: <text>'
replace prompt_fa in every copy of that question. Other FIX rows are printed for manual work."""
import csv, glob, json, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
src = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, 'docs/review/TEACHER_REVIEW_G1.csv')
fixes, manual = {}, []
with open(src, encoding='utf-8-sig') as fh:
    for r in csv.DictReader(fh):
        st = (r.get('teacher_status (OK/FIX)') or '').strip().upper()
        note = (r.get('teacher_note') or '').strip()
        if st == 'FIX':
            if note.lower().startswith('prompt:') and note[7:].strip():
                fixes[r['question_id']] = note[7:].strip()
            else:
                manual.append((r['question_id'], note))
changed = 0
for f in glob.glob(os.path.join(ROOT, 'app/src/main/assets/content_v2/**/*.json'), recursive=True):
    d = json.load(open(f, encoding='utf-8')); hit = [0]
    def walk(o):
        if isinstance(o, dict):
            if o.get('question_id') in fixes and 'prompt_fa' in o and o['prompt_fa'] != fixes[o['question_id']]:
                o['prompt_fa'] = fixes[o['question_id']]; hit[0] += 1
            for v in o.values(): walk(v)
        elif isinstance(o, list):
            for v in o: walk(v)
    walk(d)
    if hit[0]:
        with open(f, 'w', encoding='utf-8') as fh:
            json.dump(d, fh, ensure_ascii=False, indent=2); fh.write('\n')
        changed += 1
print(f'prompt fixes: {len(fixes)}, files changed: {changed}, manual items: {len(manual)}')
for q, n in manual: print('MANUAL', q, n)
