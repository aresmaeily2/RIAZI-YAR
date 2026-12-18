# Visual Content Audit — Hana poses (2026-12-18)

مبنا: `docs/HANA_CHARACTER_BIBLE.md` (مرجع چهره R1). بررسی دیداری فایل‌های `app/src/main/res/drawable-nodpi/hana_*.png` در commit `a9fa418`.

| فایل | مو | اکسسوری | لباس | تناسب | نتیجه |
|---|---|---|---|---|---|
| hana_happy_welcome.png | باب کوتاه موج‌دار ✗ | گل‌سر سفید ✗ | صورتی/سفید ستاره‌دار ✗ | چشم بسیار درشت ✗ | REGENERATE |
| hana_thinking.png | ✗ | ✗ | راه‌راه صورتی ✗ | ✗ | REGENERATE |
| hana_surprised.png | ✗ | ✗ | ستاره‌دار ✗ | ✗ | REGENERATE |
| hana_explaining.png | ✗ | ✗ | ستاره‌دار ✗ | ✗ | REGENERATE |
| hana_counting.png | ✗ | ✗ | صورتی/سفید ✗ | ✗ | REGENERATE |
| hana_solving.png | ✗ | ✗ | صورتی/سفید ✗ | ✗ | REGENERATE |
| hana_manipulatives.png | ✗ | ✗ | صورتی ✗ | ✗ | REGENERATE |
| hana_celebrating.png | ✗ | ✗ | صورتی/سفید ✗ | ✗ | REGENERATE |
| hana_guiding_error.png | ✗ | ✗ | صورتی/سفید ✗ | ✗ | REGENERATE |
| hana_try_again.png | ✗ | ✗ | صورتی/سفید ✗ | ✗ | REGENERATE |

جمع‌بندی: کیفیت فنی رندر قابل قبول است، اما هویت (مو، هدبند بنفش، سویشرت خردلی) با مرجع تأییدشده‌ی مالک مطابقت ندارد و لباس بین پوزها ثابت نیست. Promptهای بازتولید: `media_production/Hana Poses.md`. فایل‌های فعلی تا جایگزینی در برنامه باقی می‌مانند تا UI بدون تصویر نماند.

`ic_mascot_owl.xml`: هیچ ارجاعی در کد/منابع نداشت؛ در commit `8dad67e` حذف شد.
