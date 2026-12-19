#!/usr/bin/env python3
"""Builds app/src/main/assets/content_manifest.json — the Version Manifest used by both editions.

offline edition: verifies bundled files (health check).
online  edition: compares with the copy in the repository to download only changed files (delta update).

Usage: python3 tools/build_content_manifest.py [--version 2026.12.19.1] [--check]
"""
import hashlib, json, os, re, sys, datetime

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'app/src/main/assets/content_manifest.json')
SAFE = re.compile(r'^[A-Za-z0-9_\-./]+$')


def sha(p):
    h = hashlib.sha256()
    with open(p, 'rb') as f:
        for b in iter(lambda: f.read(1 << 20), b''):
            h.update(b)
    return h.hexdigest()


def collect():
    files = []
    cdir = os.path.join(ROOT, 'app/src/main/assets/content_v2')
    for dp, _, fns in os.walk(cdir):
        for fn in sorted(fns):
            if not fn.endswith('.json'):
                continue
            full = os.path.join(dp, fn)
            rel = os.path.relpath(full, os.path.join(ROOT, 'app/src/main/assets'))
            files.append({'kind': 'content', 'local': rel, 'path': 'app/src/main/assets/' + rel,
                          'size': os.path.getsize(full), 'sha256': sha(full)})
    vdir = os.path.join(ROOT, 'media/video')
    for fn in sorted(os.listdir(vdir)):
        if fn.endswith('.mp4'):
            full = os.path.join(vdir, fn)
            files.append({'kind': 'video', 'lesson': fn[:-4], 'local': 'video/' + fn, 'path': 'media/video/' + fn,
                          'size': os.path.getsize(full), 'sha256': sha(full)})
    files.sort(key=lambda e: e['local'])
    for e in files:
        assert SAFE.match(e['local']) and '..' not in e['local'], e
    return files


def main():
    args = sys.argv[1:]
    files = collect()
    if '--check' in args:
        cur = json.load(open(OUT, encoding='utf-8'))
        a = {e['local']: e['sha256'] for e in cur['files']}
        b = {e['local']: e['sha256'] for e in files}
        if a != b:
            diff = sorted(set(a.items()) ^ set(b.items()))
            print('content_manifest.json is stale:', diff[:10]); sys.exit(1)
        print('content_manifest.json up to date:', len(files), 'files'); return
    version = args[args.index('--version') + 1] if '--version' in args else datetime.date.today().strftime('%Y.%m.%d') + '.1'
    m = {'schema': 1, 'content_version': version, 'min_app_version_code': 30,
         'files': files,
         'totals': {'content': sum(1 for e in files if e['kind'] == 'content'),
                    'video': sum(1 for e in files if e['kind'] == 'video'),
                    'bytes': sum(e['size'] for e in files)}}
    with open(OUT, 'w', encoding='utf-8') as f:
        json.dump(m, f, ensure_ascii=False, indent=1)
        f.write('\n')
    print('wrote', OUT, m['totals'])


if __name__ == '__main__':
    main()
