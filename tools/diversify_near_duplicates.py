#!/usr/bin/env python3
"""Removes near-duplicate prompts: questions whose text differs only by numbers get a distinct time frame
(and therefore a distinct sentence). Numbers, objects, answers and payloads are untouched, so the math is unchanged.
Every copy of a question (lesson file, independent_30q, examples, assessments, remedial) is updated consistently.
Deterministic and idempotent."""
import glob, json, os, re
from collections import defaultdict

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CONTENT = os.path.join(ROOT, 'app/src/main/assets/content_v2')
FRAMES = ['امروز صبح، ', 'بعد از زنگ تفریح، ', 'عصر امروز، ', 'روز شنبه، ', 'روز دوشنبه، ', 'روز چهارشنبه، ',
          'آخر هفته، ', 'سر کلاس، ']
norm = lambda t: re.sub(r'[0-9\u06F0-\u06F9\u0660-\u0669]+', '#', t).strip()


def walk(o, fn):
    if isinstance(o, dict):
        if 'question_id' in o and 'prompt_fa' in o:
            fn(o)
        for v in o.values():
            walk(v, fn)
    elif isinstance(o, list):
        for v in o:
            walk(v, fn)


files = sorted(glob.glob(os.path.join(CONTENT, '**/*.json'), recursive=True))
data = {f: json.load(open(f, encoding='utf-8')) for f in files}
prompts = {}
for d in data.values():
    walk(d, lambda q: prompts.setdefault(q['question_id'], q['prompt_fa']))

groups = defaultdict(list)
for qid, p in prompts.items():
    groups[norm(p)].append(qid)
new = {}
taken = set(norm(p) for p in prompts.values())
for key, qids in groups.items():
    if len(qids) < 2:
        continue
    for k, qid in enumerate(sorted(qids)[1:]):
        p = prompts[qid]
        for j in range(len(FRAMES)):
            frame = FRAMES[(k + j) % len(FRAMES)]
            cand = frame + p
            if norm(cand) not in taken:
                taken.add(norm(cand)); new[qid] = cand; break
        else:
            raise SystemExit(f'no free frame for {qid}')

changed_files = 0
for f, d in data.items():
    hit = [0]
    def apply(q):
        if q['question_id'] in new and q['prompt_fa'] != new[q['question_id']]:
            q['prompt_fa'] = new[q['question_id']]; hit[0] += 1
    walk(d, apply)
    if hit[0]:
        with open(f, 'w', encoding='utf-8') as fh:
            json.dump(d, fh, ensure_ascii=False, indent=2)
            fh.write('\n')
        changed_files += 1
print(f'rewritten questions: {len(new)}, files changed: {changed_files}')
