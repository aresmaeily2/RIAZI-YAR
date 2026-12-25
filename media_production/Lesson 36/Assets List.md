# درس ۳۶ — آشنایی با ساعت و خواندن ساعت‌های تمام

**شناسه:** `G1-L36`  
**هدف آموزشی فیلم:** آشنایی با ساعت عقربه‌ای و خواندن ساعت‌های تمام  
**بدفهمی هدف:** کودک عقربه‌ی کوچک (ساعت‌شمار) و بزرگ (دقیقه‌شمار) را جابه‌جا می‌خواند.  
**مدت:** 48 ثانیه (6 نما × 8 ثانیه)  
**نسبت تصویر:** 16:9 (نسخه 9:16 با برش مرکزی)  
**فایل خروجی مقصد:** `app/src/main/assets/media/video/G1-L36.mp4` (H.264, 1080p, ≤ 6 MB)

## اشیا و مدل‌های سه‌بعدی

- [ ] large analog clock with Persian numerals ۱–۱۲
- [ ] short thick hour hand
- [ ] long thin minute hand

## پس‌زمینه / صحنه

- [ ] Hana's bedroom wall clock and a morning routine

## کاراکتر

- [ ] هانا — مطابق `docs/HANA_CHARACTER_BIBLE.md` (لباس پیش‌فرض)
- [ ] پوز مرجع `hana_celebrating` (`app/src/main/res/drawable-nodpi/hana_celebrating.png`)
- [ ] پوز مرجع `hana_explaining` (`app/src/main/res/drawable-nodpi/hana_explaining.png`)
- [ ] پوز مرجع `hana_happy_welcome` (`app/src/main/res/drawable-nodpi/hana_happy_welcome.png`)
- [ ] پوز مرجع `hana_thinking` (`app/src/main/res/drawable-nodpi/hana_thinking.png`)

## متن‌ها و نمادهای روی صفحه (Overlay در تدوین)

- [ ] نمای 2: `عقربه بزرگ ← ۱۲`
- [ ] نمای 3: `عقربه کوچک ← ۷`
- [ ] نمای 4: `ساعت ۷`
- [ ] نمای 5: `ساعت چند است؟`
- [ ] نمای 6: `ساعت ۳`

## صدا

- [ ] `G1-L36_s01` نریشن نمای 1
- [ ] `G1-L36_s02` نریشن نمای 2
- [ ] `G1-L36_s03` نریشن نمای 3
- [ ] `G1-L36_s04` نریشن نمای 4
- [ ] `G1-L36_s05` نریشن نمای 5
- [ ] `G1-L36_s06` نریشن نمای 6
- [ ] موسیقی زمینه: ماریمبا یا زایلوفون ملایم، 90–100 BPM، بدون کلام، −24 LUFS زیر صدا
- [ ] افکت‌ها: «پاپ» نرم هنگام ظاهر شدن عدد، «دینگ» ملایم برای پاسخ درست، تشویق کوتاه در نمای ۶ (بدون صدای ناگهانی بلند)

## انیمیشن‌های تدوین

- [ ] ظاهر شدن عددها با scale 0.8→1.0 و fade 200ms
- [ ] درخشش (glow) روی اشیای شمرده‌شده هم‌زمان با شمارش گوینده
- [ ] کارت پایان ۲ ثانیه‌ای با پوز `hana_celebrating` (در اپ، نه داخل فیلم)
