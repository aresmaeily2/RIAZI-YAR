# تابلو وظایف — Hana Math 3.0.0

به‌روزرسانی: 2026-12-18 — شاخه `feat/hana-math-v3.0.0` — PR: https://github.com/aresmaeily2/RIAZI-YAR/pull/2
اجرای CI مرجع: https://github.com/aresmaeily2/RIAZI-YAR/actions/runs/50277310446 (موفق، هر دو Job)
قاعده: هیچ وظیفه‌ای بدون مدرک واقعی PASS اعلام نمی‌شود.

## ایجنت ۱ — هماهنگ‌کننده و Git
| ID | وظیفه | مسئول | وضعیت | وابستگی | فایل‌ها | کامیت | نتیجه تست | مدرک |
|---|---|---|---|---|---|---|---|---|
| T-01 | بررسی زنده مخزن و حل اختلاف با master | A1 | PASS | — | تاریخچه Git | `0a13df4`, `5a98100` | merge-base `a020776`، ۰ عقب | `git log` |
| T-02 | PR رسمی | A1 | PASS (ساخته شد) | CI سبز | — | — | باز | PR #2 |
| T-03 | Merge، تگ `v3.0.0`، GitHub Release | A1 | BLOCKED_OWNER_INPUT | T-02، Secretهای keystore | — | — | — | `docs/GITHUB_RELEASE_REPORT.md` |
| T-04 | مستندات ۱۵گانه | A1 | PASS | — | `docs/*`, `governance/TASK_BOARD.md`, `SHA256SUMS.txt` | کامیت مستندات | — | همین فایل |

## ایجنت ۲ — معماری و UI اندروید
| ID | وظیفه | مسئول | وضعیت | وابستگی | فایل‌ها | کامیت | نتیجه تست | مدرک |
|---|---|---|---|---|---|---|---|---|
| T-05 | اصلاح تست Compose (LazyColumn) | A2 | PASS | — | `AppNavigation.kt`, `MainNavigationUiTest.kt` | `f13887e` | تست UI ۱/۱ قبول | `docs/ANDROID_EMULATOR_TEST_REPORT.md` |
| T-06 | بررسی UI با اسکرین‌شات واقعی | A2 | PASS | — | — | — | صفحه خانه RTL و هانا دیده شد | `01_home_welcome_hana.png` |
| T-07 | مدل دیداری اختصاصی برای ۱۶ نوع باقی‌مانده | A2 | OPEN | T-21 | `LessonVisualModelView.kt` | — | — | `docs/VISUAL_CONTENT_AUDIT.md` |
| T-08 | تست اندازه صفحه کوچک/بزرگ | A2 | OPEN | — | — | — | — | `docs/QUALITY_GATES.md` |

## ایجنت ۳ — تربیت و محتوا
| ID | وظیفه | مسئول | وضعیت | وابستگی | فایل‌ها | کامیت | نتیجه تست | مدرک |
|---|---|---|---|---|---|---|---|---|
| T-09 | ممیزی مستقل محتوا (۳۹ درس، ۱۶۷۷ سؤال) | A3 | PASS | — | `tools/audit_content.py` | `307ee85` | ۰ خطا، ۱ هشدار (۱۷۹ پرامپت تکراری) | `docs/CONTENT_VALIDATION_REPORT.md` |
| T-10 | تأیید معلم رسمی پایه اول | A3 | BLOCKED | معلم انسانی | — | — | — | — |
| T-11 | تنوع بخشی به ۱۷۹ پرامپت تکراری و متن‌های قالبی | A3 | OPEN | T-10 | `assets/content_v2/` | — | — | `docs/CONTENT_VALIDATION_REPORT.md` |
| T-12 | بازبینی ۱۱۴۴ سؤال غیرمحاسباتی | A3 | OPEN | T-10 | `assets/content_v2/` | — | — | `docs/CONTENT_VALIDATION_REPORT.md` |
| T-13 | محتوای کامل پایه‌های ۲ تا ۶ | A3 | NOT DONE | — | `assets/content_v2/` | — | — | `GRADES_CURRICULUM_STRUCTURE.json` |

## ایجنت ۴ — هنر و انیمیشن
| ID | وظیفه | مسئول | وضعیت | وابستگی | فایل‌ها | کامیت | نتیجه تست | مدرک |
|---|---|---|---|---|---|---|---|---|
| T-14 | بررسی ۱۰ تصویر هانا و حذف ماسکوت قدیمی | A4 | PASS | — | `drawable-nodpi/hana_*.png`, حذف `ic_mascot_owl.xml` | `fe9737f` | تست واحد + اسکرین‌شات | `docs/VISUAL_CONTENT_AUDIT.md` |
| T-15 | Character Bible هانا | A4 | PARTIAL | تأیید مرجع توسط مالک | `docs/HANA_CHARACTER_BIBLE.md` | کامیت مستندات | — | ناهماهنگی PNG و پرامپت ویدیو |
| T-16 | تصاویر اختصاصی ۳۹ درس | A4 | NOT DONE | تأیید مرجع، سهمیه تصویر | — | — | — | `docs/VISUAL_CONTENT_AUDIT.md` |
| T-17 | ویدیوهای درس ۱۵ (صحنه‌های ۴-۶ و صحنه ۱) | A4 | BLOCKED (سقف روزانه مدل؛ خارج از محدوده این دوره) | سهمیه | خارج از مخزن: `outputs/G1-L15/` | — | — | `docs/ANIMATION_VIDEO_AUDIT.md` |
| T-18 | ادغام ویدیو/انیمیشن در برنامه | A4 | NOT DONE | T-17 | — | — | — | `docs/ANIMATION_VIDEO_AUDIT.md` |

## ایجنت ۵ — صوت، BiDi، پروفایل
| ID | وظیفه | مسئول | وضعیت | وابستگی | فایل‌ها | کامیت | نتیجه تست | مدرک |
|---|---|---|---|---|---|---|---|---|
| T-19 | تست واحد منطق صوت، BiDi، چندپروفایلی | A5 | PASS | — | `AudioEngine.kt`, `PersianMathFormatter.kt` | (از قبل در شاخه) | ۷/۷ تست واحد | `docs/AUDIO_VALIDATION_REPORT.md` |
| T-20 | پخش واقعی صدای فارسی روی دستگاه | A5 | BLOCKED (شبیه‌ساز TTS فارسی ندارد) | دستگاه با TTS فارسی | — | — | `tts_dumpsys.txt` خالی | `docs/AUDIO_VALIDATION_REPORT.md` |

## ایجنت ۶ — QA، امنیت، انتشار
| ID | وظیفه | مسئول | وضعیت | وابستگی | فایل‌ها | کامیت | نتیجه تست | مدرک |
|---|---|---|---|---|---|---|---|---|
| T-21 | پنل مالک: ذخیره پایدار + تست Restart/prune | A6 | PASS | — | `owner-panel/server/persistentStore.mjs`, `authGateEngine.mjs`, `index.mjs`, `tests/ownerPanelSecurity.test.mjs` | `8d1446d` | ۷/۷ محلی و CI | `docs/OWNER_PANEL_SECURITY_REPORT.md` |
| T-22 | CI: امضا، apksigner، مهار ANR، گزارش | A6 | PASS (آماده؛ امضا اجرا نشد) | Secretهای keystore | `.github/workflows/android_native_ci.yml` | `38273c4`, `300635c` | هر دو Job سبز | اجرای 50277310446 |
| T-23 | Release امضاشده APK/AAB + GitHub Release | A6 | BLOCKED_OWNER_INPUT | T-03 | — | — | — | `docs/BUILD_REPORT.md` |
| T-24 | محدود کردن `/api/auth/history` به نشست مالک | A6 | OPEN | — | `owner-panel/server/index.mjs` | — | — | `docs/OWNER_PANEL_SECURITY_REPORT.md` |
