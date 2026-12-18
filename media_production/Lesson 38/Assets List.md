# درس ۳۸ — آشنایی با سکه‌ها و شمارش پول تا ۲۰ واحد

**شناسه:** `G1-L38`  
**هدف آموزشی فیلم:** آشنایی با سکه‌ها و شمردن پول تا ۲۰ واحد  
**بدفهمی هدف:** کودک تعداد سکه‌ها را می‌شمارد، نه ارزش آن‌ها را.  
**مدت:** 48 ثانیه (6 نما × 8 ثانیه)  
**نسبت تصویر:** 16:9 (نسخه 9:16 با برش مرکزی)  
**فایل خروجی مقصد:** `app/src/main/assets/media/video/G1-L38.mp4` (H.264, 1080p, ≤ 6 MB)

## اشیا و مدل‌های سه‌بعدی

- [ ] generic play coins with values 1, 2, 5, 10 (no real currency design)
- [ ] a toy car with price tag 18

## پس‌زمینه / صحنه

- [ ] a toy shop counter

## کاراکتر

- [ ] هانا — مطابق `docs/HANA_CHARACTER_BIBLE.md` (لباس پیش‌فرض)
- [ ] پوز مرجع `hana_celebrating` (`app/src/main/res/drawable-nodpi/hana_celebrating.png`)
- [ ] پوز مرجع `hana_counting` (`app/src/main/res/drawable-nodpi/hana_counting.png`)
- [ ] پوز مرجع `hana_explaining` (`app/src/main/res/drawable-nodpi/hana_explaining.png`)
- [ ] پوز مرجع `hana_happy_welcome` (`app/src/main/res/drawable-nodpi/hana_happy_welcome.png`)
- [ ] پوز مرجع `hana_thinking` (`app/src/main/res/drawable-nodpi/hana_thinking.png`)

## متن‌ها و نمادهای روی صفحه (Overlay در تدوین)

- [ ] نمای 1: `۱ ۲ ۵ ۱۰`
- [ ] نمای 2: `۱۰ = ۱+۱+…+۱`
- [ ] نمای 3: `۱۰+۵+۲+۱ = ۱۸`
- [ ] نمای 4: `۱۸`
- [ ] نمای 5: `۱۰ + ۵ + ۵ = ؟`
- [ ] نمای 6: `= ۲۰`

## صدا

- [ ] `G1-L38_s01` نریشن نمای 1
- [ ] `G1-L38_s02` نریشن نمای 2
- [ ] `G1-L38_s03` نریشن نمای 3
- [ ] `G1-L38_s04` نریشن نمای 4
- [ ] `G1-L38_s05` نریشن نمای 5
- [ ] `G1-L38_s06` نریشن نمای 6
- [ ] موسیقی زمینه: ماریمبا یا زایلوفون ملایم، 90–100 BPM، بدون کلام، −24 LUFS زیر صدا
- [ ] افکت‌ها: «پاپ» نرم هنگام ظاهر شدن عدد، «دینگ» ملایم برای پاسخ درست، تشویق کوتاه در نمای ۶ (بدون صدای ناگهانی بلند)

## انیمیشن‌های تدوین

- [ ] ظاهر شدن عددها با scale 0.8→1.0 و fade 200ms
- [ ] درخشش (glow) روی اشیای شمرده‌شده هم‌زمان با شمارش گوینده
- [ ] کارت پایان ۲ ثانیه‌ای با پوز `hana_celebrating` (در اپ، نه داخل فیلم)
