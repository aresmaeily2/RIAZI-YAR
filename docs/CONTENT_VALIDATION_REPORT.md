# گزارش اعتبارسنجی محتوا — Hana Math 3.0.0 (پایه اول)

- مسیر محتوا: `app/src/main/assets/content_v2/` — ۲۴۷ فایل JSON روی دیسک
- ابزار مستقل: `tools/audit_content.py` (نوشته‌شده در این دوره؛ به تست JUnit تکیه نمی‌کند)
- اجرا: `python tools/audit_content.py` — 2026-12-19 (بعد از `tools/diversify_near_duplicates.py`)

## نتیجه اجرا

```
JSON files on disk: 247
Lessons audited: 39
Questions audited: 1677
Answers recomputed from prompt text: 533
Not recomputable by type: {pattern_completer:104, visual_multiple_choice:509, drag_and_drop_count:119, balance_scale_equation:81, tally_mark_builder:86, number_line_jump:67, geometry_shape_builder:65, place_value_blocks:90, analog_clock_setter:23}
Prompts reused verbatim across lessons/sections: 0
Prompt templates differing only by numbers: 0
Blocking errors: 0
Warnings: 0
```

## چه چیزی بررسی شد

- ۳۹ درس × (۳۰ تمرین مستقل + ۳ مثال حل‌شده + ۳ فعالیت هدایت‌شده + ۵ جبرانی + ۵ سنجش) = ۱۶۷۷ سؤال.
- تطابق `CONTENT_MANIFEST.json` با دیسک (۲۴۷) و ۳۹ درس.
- تطابق نسخه داخل درس با فایل‌های مستقل `independent_30q` و `examples`.
- `correct_answer.value == interaction_payload.target_value` و `option_id` معتبر با مقدار درست.
- یکتایی شناسه و برچسب گزینه‌ها، وجود دقیقاً یک گزینه با مقدار درست.
- نبود برچسب لو دهنده `(صحیح)` / `(نادرست)` در متن سؤال و گزینه‌ها.
- وجود راهنما، راهنمای گام‌دوم، پیام موفقیت و بازخورد برای هر سؤال.
- **محاسبه مستقل ۵۳۳ جواب** از روی عبارت ریاضی داخل متن سؤال (تک‌عملگری و دومرحله‌ای مانند `۱۲ + ۴ − ۳ = ؟` و مقایسه بزرگ‌تر/کوچک‌تر). در دور اول ۱۶۵ خطای ظاهری در `G1-L35` دیده شد که ناشی از تجزیه نادرست عبارت دومرحله‌ای در ابزار بود؛ بعد از اصلاح تجزیه‌گر، صفر خطا.
- ساختار پایه‌ها: پایه ۱ با ۳۹ درس و وضعیت `COMPLETE_AUDITED`؛ پایه‌های ۲ تا ۶ فقط ساختار ۱۸ ترمی با وضعیت صادقانه `STRUCTURE_READY_CONTENT_PLANNED` و صفر درس ساختگی.

## یافته‌های کیفی که باید صریح گفته شوند

1. تکرار عینی: ۰ (۱۷۹ مورد قبلی در commit `bdc9fce` بازنویسی شد). تکرار قالبی (متن یکسان با عدد متفاوت): ۲۵۰ سؤال در 2026-12-19 با `tools/diversify_near_duplicates.py` متمایز شد؛ اکنون ۰.
2. ۱۱۴۴ سؤال (انواع غیر از عبارت‌های محاسباتی) با ابزار خودکار قابل محاسبه مجدد نبودند؛ برای این‌ها فقط ساختار و تطابق payload/answer بررسی شد. بازبینی آموزشی انسانی آن‌ها انجام نشده است. برگه‌ی بازبینی معلم برای هر ۱۶۷۷ سؤال: `docs/review/TEACHER_REVIEW_G1.csv` (ستون auto_verified و ستون تأیید معلم).
3. در نمونه‌برداری دستی، ترکیب‌های نامأنوس دیده می‌شود؛ مثلاً در `G1-L15` «۵ عدد گنجشک در سینی میوه» یا «تعداد ۴ عدد توپ کوچک در قفسه کتابخانه». جواب ریاضی درست است، اما متن داستان با شیء و مکان هم‌خوان نیست.
4. هدف‌ها و داستان آغازین درس‌ها قالبی و مشابه‌اند (`آشنایی با مفهوم ... با مدل تصویری زنده`).
5. تأیید معلم رسمی (`T-10`) همچنان `BLOCKED` است.

## جمع‌بندی

- صحت محاسباتی قابل بررسی خودکار: **PASS (۰ خطا)**
- تنوع و کیفیت ادبی/کاربردی سؤال‌ها: **نیازمند بهبود — ثبت‌شده در `docs/REMAINING_ISSUES.md`**
- تأیید آموزشی مستقل انسانی: **انجام نشده**
