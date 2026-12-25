# -*- coding: utf-8 -*-
"""Build one G1 lesson film in the RYAZI-YAR-SIX-2 style.
Usage: python -X utf8 build_all.py G1-L07 <outdir> [--frames t1,t2]"""
import asyncio, hashlib, json, math, os, subprocess, sys, wave, importlib
import numpy as np
import imageio_ffmpeg
import edge_tts
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import render_all as R
import lessons_all as LA

FFMPEG = imageio_ffmpeg.get_ffmpeg_exe()
FPS = 24; SR = 24000; GAP = 0.45; LEAD = 0.9; TAIL = 1.8
VOICE = 'fa-IR-DilaraNeural'
PARAMS = {'N': dict(pitch='+0Hz', rate='+0%'), 'H': dict(pitch='+14Hz', rate='+5%')}

def fmt_ts(t, comma=True):
    ms = int(round(t * 1000)); h, ms = divmod(ms, 3600000); m, ms = divmod(ms, 60000); s, ms = divmod(ms, 1000)
    return f'{h:02d}:{m:02d}:{s:02d}{"," if comma else "."}{ms:03d}'

def sha(path):
    h = hashlib.sha256()
    with open(path, 'rb') as f:
        for b in iter(lambda: f.read(1 << 20), b''):
            h.update(b)
    return h.hexdigest()

def synth_jobs(mod):
    jobs = []
    for i, ln in enumerate(mod.LINES):
        if ln['kind'] == 'line':
            jobs.append((f'{i:03d}', ln['spk'], ln.get('tts') or ln['text']))
    return jobs

async def synth_all(mod, cache):
    sem = asyncio.Semaphore(4)
    async def one(jid, spk, text):
        out = f'{cache}/{jid}.mp3'
        if os.path.exists(out) and os.path.getsize(out) > 800:
            return
        p = PARAMS[spk]
        async with sem:
            for attempt in range(4):
                try:
                    await edge_tts.Communicate(text, VOICE, rate=p['rate'], pitch=p['pitch']).save(out)
                    return
                except Exception as e:
                    print('retry', jid, e, flush=True); await asyncio.sleep(2)
            raise RuntimeError('TTS failed ' + jid)
    await asyncio.gather(*[one(*j) for j in synth_jobs(mod)])

def decode(path):
    r = subprocess.run([FFMPEG, '-v', 'error', '-i', path, '-ar', str(SR), '-ac', '1', '-f', 'f32le', '-'], capture_output=True, check=True)
    a = np.frombuffer(r.stdout, dtype=np.float32).copy()
    idx = np.where(np.abs(a) > 0.03 * np.abs(a).max())[0]
    return a[max(0, idx[0] - int(0.05 * SR)): idx[-1] + int(0.12 * SR)]

def load_voice(cache, jid):
    a = decode(f'{cache}/{jid}.mp3')
    rms = float(np.sqrt(np.mean(a ** 2)) + 1e-9)
    return a * min(3.0, 0.11 / rms)

def write_wav(path, x):
    x = np.clip(x, -1, 1)
    with wave.open(path, 'wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes((x * 32767).astype('<i2').tobytes())

def sfx_tone(freqs, dur, vol=0.3, decay=6.0):
    t = np.arange(int(SR * dur)) / SR
    y = sum(np.sin(2 * np.pi * f * t) for f in freqs) / len(freqs)
    return (y * np.exp(-decay * t) * vol).astype(np.float32)

def add(buf, at, snd):
    i = int(at * SR)
    if 0 <= i < len(buf):
        buf[i:i + len(snd)] += snd[:len(buf) - i]

def music(total):
    t = np.arange(int(SR * total)) / SR
    out = np.zeros_like(t, dtype=np.float32)
    beat = 60 / 84
    chords = [(261.6, 329.6, 392.0), (220.0, 261.6, 329.6), (174.6, 220.0, 261.6), (196.0, 246.9, 293.7)]
    pent = [1, 1.25, 1.5, 2, 1.5, 1.25]
    for b in range(int(total / beat) + 2):
        ch = chords[(b // 8) % 4]
        f = ch[1] * pent[b % len(pent)]
        add(out, b * beat, sfx_tone([f, f], 1.4, 0.05, 2.8))
        if b % 4 == 0:
            for cf in ch:
                add(out, b * beat, sfx_tone([cf / 2], 3.0, 0.035, 0.9))
    return out

G = {}

def clean_patch(p):
    return {k: v for k, v in p.items() if k not in ('at', 'atf', 'seq', 'seq_key', 'sub')}

def build_timeline(mod):
    cache = G['cache']
    lines = mod.LINES
    voice_parts = []; KF = []; cues = []; pauses = []; story = []
    t = LEAD; prev_scene = None
    for i, ln in enumerate(lines):
        scene = ln['scene']; new_scene = scene != prev_scene
        if ln['kind'] == 'pause':
            start, end = t, t + ln['secs']
            KF.append((start, clean_patch(ln['st']), new_scene))
            pauses.append((start, end))
            story.append(dict(scene=scene, start=start, end=end, speaker='مکث تعاملی', line=None))
            t = end; prev_scene = scene
            continue
        a = load_voice(cache, f'{i:03d}')
        dur = len(a) / SR
        start = t
        KF.append((start, clean_patch(ln['st']), new_scene))
        for frac, p in ln['st'].get('atf', []):
            KF.append((start + frac * dur, clean_patch(p), False))
        voice_parts.append((start, a))
        t = start + dur
        speech_end = t
        sub = ln['st'].get('sub') or ln['text']
        cues.append(dict(start=start, end=speech_end, spk=ln['spk'], text=sub))
        story.append(dict(scene=scene, start=start, end=speech_end, speaker=mod.SPEAKERS[ln['spk']], line=sub))
        nxt = lines[i + 1]['scene'] if i + 1 < len(lines) else None
        t = speech_end + GAP + (0.35 if nxt != scene else 0)
        prev_scene = scene
    total = t + TAIL
    KF.sort(key=lambda x: x[0])
    return dict(voice=voice_parts, KF=KF, cues=cues, pauses=pauses, story=story, total=total)

BASE = {}
def eval_state(t):
    st = dict(BASE); anims = {}
    for kt, patch, reset in G['KF']:
        if kt > t:
            break
        if reset:
            st = dict(BASE); anims = {}
        for k, v in patch.items():
            if k.startswith('_'):
                continue
            old = st.get(k)
            if k not in ('opt_sel', 'opt_right') and isinstance(v, (int, float)) and not isinstance(v, bool) and isinstance(old, (int, float)) and not isinstance(old, bool):
                dur = float(patch.get('_dur', 0.4))
                anims[k] = (old, v, kt, dur)
                st[k] = v
            else:
                st[k] = v
                anims.pop(k, None)
    out = dict(st)
    for k, (a, b, t0, dur) in anims.items():
        out[k] = a + (b - a) * R.ease((t - t0) / max(1e-3, dur))
        out['_t0_' + k] = t0; out['_dur_' + k] = dur
    return out

def cd_at(t):
    for s, e in G['pauses']:
        if s <= t <= e:
            return e - t
    return -1.0

def run(lid, out):
    mod = LA.get_lesson(lid)
    G.clear()
    cache = os.path.join(HERE, 'cache', lid)
    os.makedirs(cache, exist_ok=True); os.makedirs(out, exist_ok=True)
    G['cache'] = cache
    asyncio.run(synth_all(mod, cache))
    tl = build_timeline(mod)
    G['KF'] = tl['KF']; G['pauses'] = tl['pauses']
    BASE.clear(); BASE.update(mod.DEFAULTS)
    total = tl['total']
    print(lid, 'cues', len(tl['cues']), 'total', round(total, 2), flush=True)
    N = int(total * SR) + SR
    voice = np.zeros(N, dtype=np.float32)
    for st0, a in tl['voice']:
        a = a.copy(); f_ = int(0.015 * SR)
        a[:f_] *= np.linspace(0, 1, f_); a[-f_:] *= np.linspace(1, 0, f_)
        add(voice, st0, a)
    pk = np.abs(voice).max()
    if pk > 0.92:
        voice *= 0.92 / pk
    sfx = np.zeros(N, dtype=np.float32)
    prev = dict(BASE)
    huge = ('ok', 'solved', 'eqn', 'hi', 'fill', 'hops', 'line_y')
    for kt, patch, reset in tl['KF']:
        if reset:
            prev = dict(BASE)
        for k, v in patch.items():
            if not (isinstance(v, (int, float)) and not isinstance(v, bool)):
                prev[k] = v; continue
            old = prev.get(k, 0)
            if isinstance(old, (int, float)) and v > old + 0.5 and not k.startswith('_'):
                if k in huge:
                    add(sfx, kt + 0.1, sfx_tone([784 + 60 * min(4, int(v - old)), 1175], 0.3, 0.16, 11))
                elif k in ('r', 'y', 'r2', 'y2', 'out'):
                    add(sfx, kt + 0.1, sfx_tone([660 + 60 * int(v), 990], 0.24, 0.19, 13))
                else:
                    add(sfx, kt + 0.1, sfx_tone([440, 620], 0.2, 0.17, 13))
            prev[k] = v
    for s, e in tl['pauses']:
        for k in range(int(e - s)):
            add(sfx, s + k, sfx_tone([1000], 0.08, 0.18, 40))
        add(sfx, e - 0.05, sfx_tone([523, 784], 0.5, 0.24, 6))
    mus = music(total + 1)
    env = np.convolve(np.abs(voice), np.ones(int(0.25 * SR)) / int(0.25 * SR), mode='same')
    duck = 1 - 0.65 * np.clip(env / 0.04, 0, 1)
    fade = np.ones(N, dtype=np.float32); fi = int(1.0 * SR)
    tail_i = int(total * SR)
    fade[tail_i - fi:tail_i] = np.linspace(1, 0, fi); fade[tail_i:] = 0
    mix = (voice + 0.55 * mus[:N] * duck[:N] + 0.7 * sfx) * fade
    pk = np.abs(mix).max()
    if pk > 0.93:
        mix *= 0.93 / pk
    vw = os.path.join(out, '_voice.wav')
    write_wav(vw, voice[:tail_i])
    mix_wav = os.path.join(out, '_mix.wav')
    write_wav(mix_wav, mix[:tail_i])
    subprocess.run([FFMPEG, '-y', '-v', 'error', '-i', vw, '-c:a', 'aac', '-b:a', '96k', os.path.join(out, 'voice.m4a')], check=True)
    def wrap(s, w=42):
        words = s.split(' '); lines_, cur_ = [], ''
        for wd in words:
            if len(cur_) + len(wd) + 1 > w and cur_:
                lines_.append(cur_); cur_ = wd
            else:
                cur_ = (cur_ + ' ' + wd).strip()
        lines_.append(cur_)
        if len(lines_) <= 2:
            return '\n'.join(lines_)
        h = len(lines_) // 2 + 1
        return ' '.join(lines_[:h]) + '\n' + ' '.join(lines_[h:])
    cues = [(c['start'], c['end'], c['spk'], c['text']) for c in tl['cues']]
    with open(os.path.join(out, 'subtitles.srt'), 'w', encoding='utf-8') as f:
        for k, (a, b, spk, tx) in enumerate(cues, 1):
            f.write(f'{k}\n{fmt_ts(a)} --> {fmt_ts(b)}\n{wrap(tx)}\n\n')
    with open(os.path.join(out, 'subtitles.vtt'), 'w', encoding='utf-8') as f:
        f.write('WEBVTT\n\n')
        for k, (a, b, spk, tx) in enumerate(cues, 1):
            f.write(f'{k}\n{fmt_ts(a, False)} --> {fmt_ts(b, False)}\n{wrap(tx)}\n\n')
    with open(os.path.join(out, 'transcript.txt'), 'w', encoding='utf-8') as f:
        f.write(f'متن کامل ویدیو — {mod.TITLE} ({mod.LESSON_ID})\n\n')
        for a, b, spk, tx in cues:
            f.write(f"[{fmt_ts(a, False)[3:8]}] {mod.SPEAKERS[spk]}: {tx}\n")
    segs = tl['story']; sb = []
    for key, (name, desc) in mod.SCENES.items():
        ss = [x for x in segs if x['scene'] == key]
        sb.append(dict(scene=key, title=name, visual=desc, start=round(ss[0]['start'], 2), end=round(ss[-1]['end'], 2),
                       lines=[dict(speaker=x['speaker'], text=x['line'] or 'مکث ۸ ثانیه‌ای برای پاسخ دانش‌آموز', start=round(x['start'], 2)) for x in ss]))
    json.dump(sb, open(os.path.join(out, 'storyboard.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
    with open(os.path.join(out, 'storyboard.md'), 'w', encoding='utf-8') as f:
        f.write(f'# Storyboard — {mod.TITLE} ({mod.LESSON_ID})\n\n')
        for x in sb:
            f.write(f"## {x['title']}  ({x['start']}s – {x['end']}s)\n**تصویر:** {x['visual']}\n\n")
            for l in x['lines']:
                f.write(f"- `{l['start']}s` **{l['speaker']}:** {l['text']}\n")
            f.write('\n')
    pause = tl['pauses'][0]
    mp4 = os.path.join(out, 'lesson.mp4')
    nframes = int(total * FPS)
    if G.get('test_frames'):
        os.makedirs(os.path.join(HERE, 'check'), exist_ok=True)
        for t in G['test_frames']:
            img = R.frame(eval_state(t), t, cd_at(t))
            img.save(os.path.join(HERE, 'check', f'{lid}_{t:06.2f}.jpg'), quality=88)
        print('test frames done', flush=True)
        return total
    cmd = [FFMPEG, '-y', '-v', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{R.OW}x{R.OH}', '-r', str(FPS), '-i', '-',
           '-i', mix_wav, '-i', os.path.join(out, 'subtitles.srt'),
           '-map', '0:v', '-map', '1:a', '-map', '2:s', '-c:v', 'libx264', '-preset', 'medium', '-crf', '23', '-pix_fmt', 'yuv420p',
           '-profile:v', 'high', '-level', '4.1', '-movflags', '+faststart', '-c:a', 'aac', '-b:a', '128k', '-ar', '44100',
           '-c:s', 'mov_text', '-metadata:s:s:0', 'language=fas', '-metadata:s:a:0', 'language=fas', '-t', f'{total:.3f}', mp4]
    p = subprocess.Popen(cmd, stdin=subprocess.PIPE)
    for f in range(nframes):
        p.stdin.write(R.frame(eval_state(f / FPS), f / FPS, cd_at(f / FPS)).tobytes())
        if f % 300 == 0:
            print(lid, 'frame', f, '/', nframes, flush=True)
    p.stdin.close()
    rc = p.wait()
    print(lid, 'ffmpeg rc', rc, mp4, os.path.getsize(mp4), flush=True)
    pt = pause[0] - 2.0
    R.frame(eval_state(pt), pt, -1).save(os.path.join(out, 'poster.jpg'), quality=88)
    hero_st = dict(mod.DEFAULTS); hero_st.update(mode='title', pose='cheer')
    R.frame(hero_st, 3.0, -1, hero=True).save(os.path.join(out, 'hero.jpg'), quality=90)
    files = {}
    for fn in ('lesson.mp4', 'voice.m4a', 'subtitles.srt', 'subtitles.vtt', 'transcript.txt', 'storyboard.json',
               'storyboard.md', 'poster.jpg', 'hero.jpg', 'qa-report.json'):
        fp = os.path.join(out, fn)
        if os.path.exists(fp):
            files[fn] = dict(bytes=os.path.getsize(fp), sha256=sha(fp))
    meta = dict(lessonId=mod.LESSON_ID, title=mod.TITLE, durationSec=round(total, 2), fps=FPS, resolution=f'{R.OW}x{R.OH}',
                tts=dict(engine='Microsoft Edge Neural TTS (edge-tts)', voice=VOICE,
                         note='هانا با تغییر زیروبمی/سرعت همان صدا؛ گویندهٔ انسانی ضبط‌شده نیست'),
                midVideoQuestion=dict(cueSec=round(pause[0], 2), resumeSec=round(pause[1], 2), **mod.MID_QUESTION),
                cues=[dict(start=round(a, 2), end=round(b, 2), speaker=spk, text=tx) for a, b, spk, tx in cues],
                lipSync='none — static character poses (no mouth animation)',
                style='RYAZI-YAR-SIX-2 lesson-video style (stage + teaching panel + drawn manipulatives)',
                files=files)
    json.dump(meta, open(os.path.join(out, 'media-info.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
    for fn in ('_voice.wav', '_mix.wav'):
        try:
            os.remove(os.path.join(out, fn))
        except OSError:
            pass
    print(lid, 'done', round(total, 2), flush=True)
    return total

if __name__ == '__main__':
    lid = sys.argv[1]
    out = sys.argv[2] if len(sys.argv) > 2 and not sys.argv[2].startswith('--') else os.path.join(HERE, 'out', lid)
    if '--frames' in sys.argv:
        G['test_frames'] = [float(x) for x in sys.argv[sys.argv.index('--frames') + 1].split(',')]
    run(lid, out)
