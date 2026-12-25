# گزارش تست شبیه‌ساز اندروید — Hana Math 3.0.0

- اجرای مرجع: https://github.com/aresmaeily2/RIAZI-YAR/actions/runs/50277310446 (commit `fe9737f`)
- Job: «Connected Android Emulator UI & Persistence Tests (API 34)» → **success**
- دستگاه: `sdk_gphone64_x86_64`، Android 14 (API 34) (از `device_info.txt`)
- Job اول این اجرا: https://github.com/aresmaeily2/RIAZI-YAR/actions/runs/50277310446 — هر دو Job سبز

## تست ابزاردقیق (instrumented)
فایل نتیجه: `app/build/outputs/androidTest-results/connected/debug/TEST-emulator-5554 - 14-_app-.xml`
```
tests="1" failures="0" errors="0" skipped="0" time="10.626"
MainNavigationUiTest.homeWelcomeHanaProfileEditInteractionToolsFlow → PASS (9.085 s)
```
نام کامل متد: `homeWelcomeHanaProfileEditLessonVisualAndInteractiveToolsFlow`

مسیر تست (روی شبیه‌ساز واقعی):
1. صفحه خانه: دیدن کارت خوشامد هانا با تصویر هانا و متن «سلام هانا عزیز! خوش آمدی».
2. پروفایل: تغییر نام و بازگشت.
3. بازگشت به خانه و بررسی ذخیره نام/پروفایل.
4. ورود به درس: انتظار متن «راهنمای سطح ۱» و اسکرول تا `lesson_intro_list`.
5. بررسی مدل دیداری و تعامل (`visual_model_interact_btn`).
6. اسکرول در `independent_practice_list` تا دکمه `btn_enter_practice` («۴. تمرین مستقل») با `performScrollToNode`.
7. ابزارهای تعاملی.

## اصلاح این دوره
در اجرای `48490583330` تست با خطای
`Action performScrollTo() failed ... (TestTag = 'btn_enter_practice')`
رد شده بود، چون آیتم در `LazyColumn` ساخته نشده بود. اصلاح (کامیت `f13887e`): افزودن `testTag` به دو `LazyColumn` در `AppNavigation.kt` و استفاده از `performScrollToNode` در تست. در اجرای `50276896127` و `50277310446` تست قبول شد.

## اسکرین‌شات‌های واقعی (Artifact `hana-math-v3.0.0-emulator-evidence`)
| فایل | حجم | آنچه در تصویر دیده شد |
|---|---|---|
| `emulator_evidence/01_home_welcome_hana.png` | 443 KB | صفحه خانه RTL، عنوان «Hana Math – ریاضی‌یار هانا (نسخه ۳.۰.۰)»، کارت خوشامد با تصویر واقعی هانا (موی قهوه‌ای فرفری، گل سفید، بلوز صورتی)، «پیشرفت هانا: ۰ از ۳۹ درس پایه اول | ۰ ستاره»، کارت دانش‌آموز فعال «هانا / تعداد پروفایل‌ها: ۱»، بنر زرد «موتور خوانش صوتی فارسی (TTS) روی این دستگاه فعال نیست»، پیشنهاد هوشمند `G1-L01`، دکمه «شروع یادگیری (۸ فصل / ۳۹ درس)»، «آزمون تعیین سطح»، «پایه‌های ۱ تا ۶ (۱۸ ترم)»، «صف مرور هوشمند امروز (۰)»، «کارنامه پیشرفت درس‌ها (هانا)». بدون دیالوگ ANR. |
| `emulator_evidence/02_relaunch_persistence.png` | 443 KB | اسکرین‌شات یکسان (همان حجم) پس از relaunch — متن یکسان صفحه خانه. |
| `emulator_evidence/03_after_instrumented_tests.png` | 1.37 MB | اسکرین‌شات پس از اجرای تست‌های ابزاردقیق (ذخیره‌شده؛ برای بررسی جزئیات باز نشد). |

## Logcat
- `emulator_evidence/logcat_tail.txt` (۳۶ KB): **۰ مورد `FATAL EXCEPTION`**.
- یک هشدار بی‌ضرر `AppInfoHelper: NameNotFoundException: com.mathmvp.riazi_yar.debug.test` (مربوط به بسته تست) دیده شد.

## صوت
- `emulator_evidence/tts_dumpsys.txt` **۰ بایت** است: شبیه‌ساز موتور TTS فارسی ندارد و برنامه بنر fallback نشان می‌دهد. پخش واقعی صدا در شبیه‌ساز تأیید نشد.

## تست‌های واحد (Job اول، اجرای 50277310446)
`InteractionValidatorTest`: ۷ تست، ۰ شکست — شامل ۲۴۷ JSON محتوا، ۳۹ درس، ۱۰ تصویر هانا، شش ابزار، پروفایل چندگانه، BiDi، منطق صوت با backend ساختگی.
