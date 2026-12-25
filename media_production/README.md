# بسته‌ی تولید رسانه — Hana Math 3.0.0 (پایه‌ی اول)

۳۹ پوشه‌ی `Lesson XX/`، هر کدام با ۶ فایل:
`Video Script.md` · `Narration.md` · `Gemini Video Prompt.md` · `Voice Prompt.md` · `Assets List.md` · `Timing.md`

| مورد | تعداد |
|---|---|
| درس | ۳۹ |
| فیلم (هر درس یک فیلم ۴۸ ثانیه‌ای) | ۳۹ |
| نما / Prompt ویدئوی ۸ ثانیه‌ای | ۲۳۴ |
| Voice clip | ۲۳۴ |
| Prompt پوز هانا | ۱۰ (`Hana Poses.md`) |

## روند تولید در Gemini

1. ابتدا turnaround هانا را با Prompt بخش ۶ `docs/HANA_CHARACTER_BIBLE.md` بسازید و پس از تأیید مالک در `media_production/reference/` قرار دهید.
2. برای هر نما Prompt همان نما را با تصویر مرجع turnaround به Gemini Video بدهید (۸ ثانیه، 16:9، بدون گفتار).
3. نریشن هر نما را از `Voice Prompt.md` (نسخه‌ی TTS یا گوینده‌ی انسانی) تولید کنید.
4. تدوین: نماها به ترتیب، نریشن طبق `Timing.md`، عددها و نمادها به‌صورت overlay (فرمول‌ها LTR).
5. خروجی: `app/src/main/assets/media/video/G1-LXX.mp4` و `app/src/main/assets/media/voice/G1-LXX_sNN.ogg`، سپس وضعیت در `MEDIA_MANIFEST.json` به‌روز شود.

## بازتولید و صحت

- منبع داده: `tools/media_pack/lessons_data.py`؛ تولید: `python3 tools/media_pack/build_packs.py`
- بررسی مستقل ریاضی: `python3 tools/media_pack/verify_math.py` (۶۰ معادله/نامعادله، ۰ خطا در 2026-12-18)
- واژه‌نامه‌ی تلفظ: `PRONUNCIATION_LEXICON.md`
