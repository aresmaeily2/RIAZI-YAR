import json,re,glob,os,sys
os.chdir('/workspace/work/oss/RIAZI-YAR')
cache={}
def load(f):
    if f not in cache: cache[f]=json.load(open(f,encoding='utf-8'))
    return cache[f]
def toks(p):
    p=p[2:] if p.startswith('$.') else p
    out=[]
    for part in re.findall(r'[^.\[\]]+|\[\d+\]',p):
        out.append(int(part[1:-1]) if part.startswith('[') else part)
    return out
def setp(obj,tk,new,old=None,chk=True):
    for t in tk[:-1]: obj=obj[t]
    last=tk[-1]
    cur=obj.get(last) if isinstance(obj,dict) else obj[last]
    if chk and old is not None and cur!=old: return False
    obj[last]=new; return True
stats={'ok':0,'mismatch':0,'missing':0}
for r in ['L01-13','L27-39']:
    for qid,lst in json.load(open(f'/workspace/work/riazi_review/patch_{r}.json')).items():
        for e in lst:
            try:
                ok=setp(load(e['file']),toks(e['json_path']),e['new'],e['old'])
                stats['ok' if ok else 'mismatch']+=1
                if not ok: print('MISMATCH',qid,e['json_path'])
            except Exception as ex: stats['missing']+=1; print('ERR',qid,e['json_path'],ex)
# L14-26: dict of qid -> {dotted: value}; apply to every object with matching id
files=glob.glob('app/src/main/assets/content_v2/**/*.json',recursive=True)
idx={}
def walk(o,f):
    if isinstance(o,dict):
        for k in ('question_id','id'):
            if isinstance(o.get(k),str) and o[k].startswith('G1-'): idx.setdefault(o[k],[]).append(o)
        for v in o.values(): walk(v,f)
    elif isinstance(o,list):
        for v in o: walk(v,f)
for f in files: walk(load(f),f)
for qid,ch in json.load(open('/workspace/work/riazi_review/patch_L14-26.json')).items():
    objs=idx.get(qid,[])
    if not objs: stats['missing']+=1; print('NOID',qid); continue
    for o in objs:
        for path,val in ch.items():
            try: setp(o,toks(path),val,chk=False); stats['ok']+=1
            except Exception as ex: stats['missing']+=1; print('ERR14',qid,path,ex)
for f,d in cache.items():
    json.dump(d,open(f,'w',encoding='utf-8'),ensure_ascii=False,indent=2)
print(stats, len(cache),'files')
