# درس ۳۰ — آشنایی با اعداد ۱۶ تا ۲۰ و جدول ارزش مکانی

**شناسه:** `G1-L30`  
**هدف آموزشی فیلم:** شناخت عددهای ۱۶ تا ۲۰ و جدول ارزش مکانی (دهگان و یکان)  
**بدفهمی هدف:** کودک رقم دهگان و یکان را جابه‌جا می‌کند (مثلاً ۱۸ را ۸۱ می‌نویسد).  
**مدت:** 48 ثانیه (6 نما × 8 ثانیه)  
**نسبت تصویر:** 16:9 (نسخه 9:16 با برش مرکزی)  
**فایل خروجی مقصد:** `app/src/main/assets/media/video/G1-L30.mp4` (H.264, 1080p, ≤ 6 MB)

## اشیا و مدل‌های سه‌بعدی

- [ ] place-value board with columns دهگان and یکان
- [ ] 2 bundles of 10 sticks
- [ ] 9 loose sticks

## پس‌زمینه / صحنه

- [ ] classroom with a large place-value board

## کاراکتر

- [ ] هانا — مطابق `docs/HANA_CHARACTER_BIBLE.md` (لباس پیش‌فرض)
- [ ] پوز مرجع `hana_celebrating` (`app/src/main/res/drawable-nodpi/hana_celebrating.png`)
- [ ] پوز مرجع `hana_counting` (`app/src/main/res/drawable-nodpi/hana_counting.png`)
- [ ] پوز مرجع `hana_explaining` (`app/src/main/res/drawable-nodpi/hana_explaining.png`)
- [ ] پوز مرجع `hana_happy_welcome` (`app/src/main/res/drawable-nodpi/hana_happy_welcome.png`)
- [ ] پوز مرجع `hana_thinking` (`app/src/main/res/drawable-nodpi/hana_thinking.png`)

## متن‌ها و نمادهای روی صفحه (Overlay در تدوین)

- [ ] نمای 1: `دهگان | یکان`
- [ ] نمای 2: `دهگان ۱ | یکان ۶  →  ۱۶ = ۱۰ + ۶`
- [ ] نمای 3: `۱۷ ۱۸ ۱۹`
- [ ] نمای 4: `دهگان ۲ | یکان ۰  →  ۲۰ = ۱۰ + ۱۰`
- [ ] نمای 5: `دهگان ۱ | یکان ۸  →  ؟`
- [ ] نمای 6: `۱۸`

## صدا

- [ ] `G1-L30_s01` نریشن نمای 1
- [ ] `G1-L30_s02` نریشن نمای 2
- [ ] `G1-L30_s03` نریشن نمای 3
- [ ] `G1-L30_s04` نریشن نمای 4
- [ ] `G1-L30_s05` نریشن نمای 5
- [ ] `G1-L30_s06` نریشن نمای 6
- [ ] موسیقی زمینه: ماریمبا یا زایلوفون ملایم، 90–100 BPM، بدون کلام، −24 LUFS زیر صدا
- [ ] افکت‌ها: «پاپ» نرم هنگام ظاهر شدن عدد، «دینگ» ملایم برای پاسخ درست، تشویق کوتاه در نمای ۶ (بدون صدای ناگهانی بلند)

## انیمیشن‌های تدوین

- [ ] ظاهر شدن عددها با scale 0.8→1.0 و fade 200ms
- [ ] درخشش (glow) روی اشیای شمرده‌شده هم‌زمان با شمارش گوینده
- [ ] کارت پایان ۲ ثانیه‌ای با پوز `hana_celebrating` (در اپ، نه داخل فیلم)
