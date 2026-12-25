# -*- coding: utf-8 -*-
"""Generate media_production/Lesson XX/ packs (6 files each) from lessons_data.py.
Run from repo root:  python3 tools/media_pack/build_packs.py
Deterministic; re-running overwrites the packs."""
import json, os, re, sys, hashlib
sys.path.insert(0, os.path.dirname(__file__))
from lessons_data import L

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT = os.path.join(ROOT, "media_production")
LESSON_DIR = os.path.join(ROOT, "app/src/main/assets/content_v2/lessons")
SHOT_SEC = 8
HARAKAT = re.compile("[\u064B-\u0652\u0670]")
FA_DIG = str.maketrans("0123456789", "۰۱۲۳۴۵۶۷۸۹")

CHARACTER_LOCK = (
    "CHARACTER LOCK — HANA (must match exactly in every shot): a 7-year-old Iranian girl, "
    "stylized 3D feature-animation look with natural child proportions (head about 1/5.5 of body height, NOT chibi, NOT big-head). "
    "Oval face, soft rounded cheeks, small straight nose, dark-brown almond-shaped eyes with natural lashes, thin natural dark-brown eyebrows, "
    "fair warm-beige skin with a light rosy tint, small closed-mouth gentle smile by default, NO makeup, NO lipstick. "
    "Hair: dark chocolate-brown, straight, long (reaching mid-chest), center-left part, a few soft wisps framing the face, "
    "worn down, held by a wide deep-purple fabric headband with a small twisted knot on top. "
    "Outfit (default): mustard-ochre crew-neck sweatshirt, plain with no text or logos, small dusty-pink scalloped elbow patches, "
    "cream-beige relaxed trousers, white sneakers with lilac laces. "
    "Personality: calm, kind, curious, encouraging; moves like a real 7-year-old, never exaggerated."
)
STYLE = (
    "STYLE: high-quality stylized 3D animation, soft global illumination, warm key light from the upper left, gentle rim light, "
    "subsurface scattering on skin, fabric with visible soft texture, pastel and warm colour palette (mustard, purple, cream, soft teal, coral), "
    "shallow depth of field, clean uncluttered child-friendly set. Original design — do not imitate any existing studio's characters."
)
TECH = "FORMAT: 16:9, 1920x1080, 24 fps, 8 seconds, single continuous shot."
NEG = (
    "AVOID: any written text, letters, numbers or symbols rendered in the scene (all numerals/text are composited in post), "
    "logos, brand marks, real currency designs, extra fingers, distorted hands, changing hairstyle or outfit, makeup, "
    "scary or sudden motion, flashing lights, more or fewer objects than specified, objects appearing or vanishing without a visible action."
)
CAMERA = {
    1: "Camera: slow push-in from medium-wide to medium shot, eye level of the child.",
    2: "Camera: medium close-up on Hana's hands and the objects, slight high angle, locked off.",
    3: "Camera: medium shot, locked off, Hana and the full object set in frame.",
    4: "Camera: slow lateral dolly following the objects as they move, objects stay clearly countable.",
    5: "Camera: static medium close-up, Hana looks directly into the lens and pauses expectantly for the viewer.",
    6: "Camera: gentle pull-back to medium-wide, soft sparkle particles (subtle, not flashing).",
}
POSE = {"celebrat": "hana_celebrating", "wait": "hana_thinking", "count": "hana_counting", "think": "hana_thinking",
        "explain": "hana_explaining", "surpris": "hana_surprised", "curious": "hana_thinking", "storytelling": "hana_explaining"}
ROLE = {1: "قلاب / ایجاد کنجکاوی", 2: "مشاهده و کشف", 3: "توضیح مفهوم", 4: "مثال حل‌شده", 5: "نوبت تو (تمرین هدایت‌شده)", 6: "جمع‌بندی و تشویق"}
TONE = {1: ("گرم و شاد، دعوت‌کننده", "عادی (حدود ۱۱۰ کلمه در دقیقه)"),
        2: ("کنجکاو و آرام", "کمی آهسته‌تر"),
        3: ("روشن و مطمئن، معلم‌گونه", "آهسته، شمرده"),
        4: ("مطمئن، با تأکید روی عددها", "آهسته، با مکث بین عددها"),
        5: ("صمیمی و منتظر، پرسشی", "آهسته؛ پس از پرسش ۲ ثانیه سکوت"),
        6: ("شاد و تشویق‌کننده", "عادی")}
TERMS = ["جَمع", "تَفریق", "بِه‌اضافه", "مِنها", "مُساوی", "بُزُرگ‌تَر", "کوچَک‌تَر", "مِحوَر", "اَلگو", "دَه‌تایی", "دَهگان", "یِکان",
         "مُثَلَّث", "مُرَبَّع", "مُستَطیل", "دایِره", "ضِلع", "گوشه", "مُتَقارِن", "صِفر", "عَقرَبه", "وَجَب", "سِکّه", "چوب‌خَط",
         "اَرزِشِ مَکانی", "تَرتیب", "بَسته", "مُقایِسه", "مَرحَله", "دَسته‌بَندی", "اَندازه"]

def strip(s): return HARAKAT.sub("", s)
def words(s): return len([w for w in re.split(r"\s+", strip(s)) if re.search(r"[\u0600-\u06FF]", w)])
def pose_of(expr):
    for k, v in POSE.items():
        if k in expr: return v
    return "hana_happy_welcome"
def tc(sec): return f"00:{sec:02d}"
def ssml(s):
    s = s.replace("، ", '، <break time="300ms"/> ').replace(". ", '. <break time="500ms"/> ')
    s = s.replace("؟", '؟ <break time="2000ms"/>').replace("!", '! <break time="400ms"/>').replace(": ", ': <break time="400ms"/> ')
    return s

def title_of(lid):
    p = os.path.join(LESSON_DIR, f"{lid}_lesson.json")
    with open(p, encoding="utf-8") as f: return json.load(f)["title_fa"]

def build(lid, d):
    n = int(lid.split("L")[1]); title = title_of(lid)
    folder = os.path.join(OUT, f"Lesson {n:02d}"); os.makedirs(folder, exist_ok=True)
    total = SHOT_SEC * len(d["shots"])
    head = f"# درس {str(n).translate(FA_DIG)} — {title}\n\n**شناسه:** `{lid}`  \n**هدف آموزشی فیلم:** {d['goal']}  \n**بدفهمی هدف:** {d['mis']}  \n**مدت:** {total} ثانیه ({len(d['shots'])} نما × {SHOT_SEC} ثانیه)  \n**نسبت تصویر:** 16:9 (نسخه 9:16 با برش مرکزی)  \n**فایل خروجی مقصد:** `app/src/main/assets/media/video/{lid}.mp4` (H.264, 1080p, ≤ 6 MB)\n\n"
    files = {}

    # 1 Video Script
    s = head + "## سناریوی صحنه‌به‌صحنه\n\n"
    s += f"**صحنه (Setting):** {d['setting']}\n\n"
    for i, (vis, narr, ov, ex) in enumerate(d["shots"], 1):
        s += (f"### نمای {str(i).translate(FA_DIG)} — {ROLE[i]} ({tc((i-1)*SHOT_SEC)}–{tc(i*SHOT_SEC)})\n\n"
              f"- **تصویر:** {vis}\n- **حالت هانا:** {ex} → پوز مرجع `{pose_of(ex)}`\n"
              f"- **دیالوگ هانا (اعراب‌گذاری‌شده):** {narr}\n"
              f"- **متن روی صفحه (در تدوین افزوده شود، فرمول‌ها LTR با BiDi isolation):** {ov or '—'}\n\n")
    s += "## قواعد صحت آموزشی\n\n- تعداد اشیا در هر نما دقیقاً برابر عددهای گفته‌شده است؛ هیچ شیئی بدون عمل دیدنی ظاهر یا حذف نمی‌شود.\n- در نمای ۵ پس از پرسش حداقل ۲ ثانیه سکوت برای پاسخ کودک لحاظ شود.\n- عددها و نمادها فقط در تدوین روی تصویر قرار می‌گیرند (مدل‌های ویدئو متن را مخدوش می‌کنند).\n- همه‌ی معادله‌ها با `tools/media_pack/verify_math.py` مستقلاً بررسی شده‌اند.\n"
    files["Video Script.md"] = s

    # 2 Narration
    full = " ".join(sh[1] for sh in d["shots"])
    s = head + "## متن کامل گوینده — اعراب‌گذاری‌شده (نسخه‌ی مرجع)\n\n"
    for i, sh in enumerate(d["shots"], 1):
        s += f"**[{tc((i-1)*SHOT_SEC)}] نمای {str(i).translate(FA_DIG)}:** {sh[1]}\n\n"
    s += "## متن کامل گوینده — بدون اعراب (برای بازبینی خوانایی)\n\n" + strip(full) + "\n\n"
    s += f"**تعداد کلمات:** {words(full)} — **زمان تقریبی گفتار:** {round(words(full)/2.0)} ثانیه از {total} ثانیه\n\n"
    s += "## قواعد خوانش\n\n- {{STUDENT_NAME}} در این فیلم استفاده نشده تا یک فایل صوتی برای همه‌ی کودکان قابل استفاده باشد؛ نام دانش‌آموز در صوتِ داخل برنامه (TTS) افزوده می‌شود.\n- فرمول‌ها از چپ به راست خوانده می‌شوند: «۵ − ۲ = ۳» ← «پَنج مِنهایِ دو مُساوی سه».\n- تلفظ واژه‌های تخصصی: `media_production/PRONUNCIATION_LEXICON.md`.\n"
    files["Narration.md"] = s

    # 3 Gemini Video Prompt
    s = head + "## نحوه‌ی استفاده\n\nهر نما یک Prompt مستقل ۸ ثانیه‌ای است. هر بلوک را جداگانه به Gemini (Veo) بدهید و تصویر مرجع کاراکتر (`media_production/reference/hana_turnaround.jpg` و `hana_expression_sheet.jpg`) را به‌عنوان Reference Image ضمیمه کنید. صدا را «فقط محیط و موسیقی ملایم، بدون گفتار» تولید کنید؛ نریشن فارسی جداگانه ضبط و میکس می‌شود.\n\n"
    for i, (vis, narr, ov, ex) in enumerate(d["shots"], 1):
        talk = "Hana speaks softly toward the camera with natural, subtle mouth movement." if i in (1, 5, 6) else "Hana is mostly silent and focused on the objects (voice-over will be added)."
        s += (f"### Prompt نمای {i} ({tc((i-1)*SHOT_SEC)}–{tc(i*SHOT_SEC)})\n\n```text\n"
              f"{CHARACTER_LOCK}\n\n{STYLE}\n\n"
              f"SETTING: {d['setting']}, bright, safe, tidy, child-friendly.\n"
              f"OBJECTS (exact counts, clearly separated and countable): {'; '.join(d['objects'])}.\n"
              f"ACTION: {vis}\n"
              f"EXPRESSION & BODY: {ex}; movements smooth, natural and unhurried. {talk}\n"
              f"{CAMERA[i]}\n"
              f"MOOD: warm, safe, encouraging, wonder of discovery.\n"
              f"EDUCATIONAL ACCURACY: every quantity on screen must exactly match the action; leave clean empty space in the upper third for numerals added in post.\n"
              f"AUDIO: soft room ambience and a light playful marimba bed only; no speech, no lyrics.\n"
              f"{TECH}\n{NEG}\n```\n\n")
    files["Gemini Video Prompt.md"] = s

    # 4 Voice Prompt
    s = head + ("## کستینگ صدا\n\n- **گوینده:** صدای زن جوان، گرم و مهربان، با لهجه‌ی معیار تهرانی؛ نقش هانا به‌صورت دوستِ بزرگ‌تر و معلم مهربان.\n"
                "- **Gemini / TTS prompt (کلی):** `Persian (fa-IR), warm young female voice, gentle smile in the voice, clear articulation for 6–7 year-old listeners, standard Tehrani accent, speed ~110 words per minute, natural pauses, no dramatic exaggeration.`\n"
                "- **کیفیت فایل:** WAV 48kHz/24bit برای میکس؛ خروجی برنامه: `app/src/main/assets/media/voice/" + lid + "_sNN.ogg` (Opus 64kbps).\n\n")
    for i, (vis, narr, ov, ex) in enumerate(d["shots"], 1):
        tone, speed = TONE[i]
        terms = [t for t in TERMS if t in narr]
        s += (f"### Voice `{lid}_s{i:02d}` — نمای {str(i).translate(FA_DIG)} ({ROLE[i]})\n\n"
              f"- **متن کامل:** {strip(narr)}\n- **متن اعراب‌گذاری‌شده:** {narr}\n"
              f"- **نسخه‌ی TTS (SSML):**\n\n```xml\n<speak xml:lang=\"fa-IR\"><prosody rate=\"90%\" pitch=\"+5%\">{ssml(narr)}</prosody></speak>\n```\n\n"
              f"- **نسخه‌ی گوینده‌ی انسانی:** {narr.replace('، ', '، / ').replace('. ', '. // ')}  \n  (`/` مکث کوتاه ≈ ۰٫۳ ثانیه، `//` مکث بلند ≈ ۰٫۶ ثانیه)\n"
              f"- **لحن:** {tone} — **احساس:** {ex} — **سرعت:** {speed}\n"
              f"- **تأکید:** {', '.join('«'+t+'»' for t in terms) if terms else 'عددها'} و همه‌ی عددهای این جمله، با کشش ملایم روی هجای اول.\n"
              f"- **حداکثر مدت:** {SHOT_SEC - 0.5} ثانیه (تخمین: {round(words(narr)/2.0,1)} ثانیه)\n\n")
    files["Voice Prompt.md"] = s

    # 5 Assets list
    s = head + "## اشیا و مدل‌های سه‌بعدی\n\n" + "".join(f"- [ ] {o}\n" for o in d["objects"])
    s += f"\n## پس‌زمینه / صحنه\n\n- [ ] {d['setting']}\n\n## کاراکتر\n\n- [ ] هانا — مطابق `docs/HANA_CHARACTER_BIBLE.md` (لباس پیش‌فرض)\n"
    poses = sorted({pose_of(sh[3]) for sh in d["shots"]})
    s += "".join(f"- [ ] پوز مرجع `{p}` (`app/src/main/res/drawable-nodpi/{p}.png`)\n" for p in poses)
    s += "\n## متن‌ها و نمادهای روی صفحه (Overlay در تدوین)\n\n" + "".join(f"- [ ] نمای {i}: `{sh[2]}`\n" for i, sh in enumerate(d["shots"], 1) if sh[2])
    s += ("\n## صدا\n\n" + "".join(f"- [ ] `{lid}_s{i:02d}` نریشن نمای {i}\n" for i in range(1, len(d['shots'])+1)) +
          "- [ ] موسیقی زمینه: ماریمبا یا زایلوفون ملایم، 90–100 BPM، بدون کلام، −24 LUFS زیر صدا\n- [ ] افکت‌ها: «پاپ» نرم هنگام ظاهر شدن عدد، «دینگ» ملایم برای پاسخ درست، تشویق کوتاه در نمای ۶ (بدون صدای ناگهانی بلند)\n"
          "\n## انیمیشن‌های تدوین\n\n- [ ] ظاهر شدن عددها با scale 0.8→1.0 و fade 200ms\n- [ ] درخشش (glow) روی اشیای شمرده‌شده هم‌زمان با شمارش گوینده\n- [ ] کارت پایان ۲ ثانیه‌ای با پوز `hana_celebrating` (در اپ، نه داخل فیلم)\n")
    files["Assets List.md"] = s

    # 6 Timing
    s = head + "## جدول زمان‌بندی\n\n| نما | شروع | پایان | نقش | کلمات | تخمین گفتار (ث) | سکوت/مکث | Overlay |\n|---|---|---|---|---|---|---|---|\n"
    for i, (vis, narr, ov, ex) in enumerate(d["shots"], 1):
        w = words(narr); est = round(w/2.0, 1); pause = "۲ ث پس از پرسش" if i == 5 else f"{max(0, round(SHOT_SEC-0.5-est,1))} ث"
        s += f"| {i} | {tc((i-1)*SHOT_SEC)} | {tc(i*SHOT_SEC)} | {ROLE[i]} | {w} | {est} | {pause} | {ov or '—'} |\n"
    s += ("\n## نقاط همگام‌سازی\n\n- هر عدد گفته‌شده = ظاهر شدن/درخشش همان شیء یا عدد روی صفحه (±۱۰۰ms).\n- نریشن هر نما ۰٫۳ ثانیه بعد از شروع نما آغاز و حداقل ۰٫۵ ثانیه پیش از پایان تمام می‌شود.\n"
          f"- مدت نهایی فیلم: {total} ثانیه؛ بدون تیتراژ (عنوان درس در UI برنامه نمایش داده می‌شود).\n")
    files["Timing.md"] = s

    for name, content in files.items():
        with open(os.path.join(folder, name), "w", encoding="utf-8") as f: f.write(content)
    return dict(lesson_id=lid, title_fa=title, folder=f"media_production/Lesson {n:02d}", duration_sec=total,
                shots=len(d["shots"]), voice_clips=[f"{lid}_s{i:02d}" for i in range(1, len(d['shots'])+1)],
                video_target=f"app/src/main/assets/media/video/{lid}.mp4",
                status=dict(script="READY", narration="READY", video_prompt="READY", voice_prompt="READY",
                            video_file="PENDING_GEMINI_GENERATION", voice_files="PENDING_GENERATION", in_app_integration="PENDING_FILES"),
                max_shot_speech_sec=max(round(words(sh[1])/2.0, 1) for sh in d["shots"]))

def main():
    os.makedirs(OUT, exist_ok=True)
    manifest = [build(lid, d) for lid, d in sorted(L.items())]
    over = [m for m in manifest if m["max_shot_speech_sec"] > SHOT_SEC - 0.5]
    with open(os.path.join(OUT, "MEDIA_MANIFEST.json"), "w", encoding="utf-8") as f:
        json.dump(dict(version="3.0.0", lessons=len(manifest), shot_seconds=SHOT_SEC, items=manifest), f, ensure_ascii=False, indent=1)
    print(f"packs: {len(manifest)}  files: {len(manifest)*6}  shots: {sum(m['shots'] for m in manifest)}  voice clips: {sum(len(m['voice_clips']) for m in manifest)}")
    print("shots over time budget:", [(m['lesson_id'], m['max_shot_speech_sec']) for m in over])

if __name__ == "__main__":
    main()
