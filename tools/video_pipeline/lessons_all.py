# -*- coding: utf-8 -*-
"""Assemble lesson modules (lines, scenes, defaults, mid-question) for G1-L01..L39."""
import json, os, types
from spec_base import DEFAULTS
import lessons_p1, lessons_p2, lessons_p3

HERE = os.path.dirname(os.path.abspath(__file__))
_DATA = json.load(open(os.path.join(HERE, 'all_lessons.json'), encoding='utf-8'))
_DIA = json.load(open(os.path.join(HERE, 'diacritized.json'), encoding='utf-8'))
SPEAKERS = {'N': 'راوی', 'H': 'هانا'}
SCENE_META = [('s1', 'قلاب / ایجاد کنجکاوی'), ('s2', 'مشاهده و کشف'), ('s3', 'توضیح مفهوم'),
              ('s4', 'مثال حل‌شده'), ('s5', 'نوبت تو (تمرین هدایت‌شده)'), ('s6', 'جمع‌بندی و تشویق')]
ALL = {}
for l in (lessons_p1.LESSONS + lessons_p2.LESSONS + lessons_p3.LESSONS):
    ALL['G1-L%02d' % l['no']] = l

def get_lesson(lid):
    l = ALL[lid]
    data = _DATA[lid]
    text = data['plain']
    scenes = l['scenes']
    lines = []
    for i in range(6):
        key = 's%d' % (i + 1)
        st = dict(scenes[i])
        lines.append(dict(kind='line', spk='H', text=text[i], tts=(_DIA.get(lid) or text)[i], scene=key, st=st))
        if i == 4:
            lines.append(dict(kind='pause', secs=8.0, scene=key, st={'pose': st.get('pose', 'think')}, spk=None, text=''))
    sc = {}
    for i, (key, name) in enumerate(SCENE_META):
        sc[key] = (name, data['shots'][i]['vis'])
    q = l['q']
    mq = dict(id=lid + '-video-q1', skill='grade1-math', prompt=q['prompt'], options=q['opts'],
              correct=q['right'], hints=[], explanation=q['expl'], misconception='')
    mod = types.SimpleNamespace(LESSON_ID=lid, TITLE=l['title'], SPEAKERS=SPEAKERS, SCENES=sc,
                                DEFAULTS=dict(DEFAULTS), LINES=lines, MID_QUESTION=mq)
    return mod
