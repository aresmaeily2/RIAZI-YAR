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
| کد وظیفه | ایجنت مسئول | شرح وظیفه | وضعیت دقیق | شاهد واقعی |
|---|---|---|---|---|
| **T-01** | Agent 1 (Forensic GitHub Auditor) | ممیزی زنده GitHub، بررسی کامیت‌های `932cdae` و `7536074`، بررسی ZIP و محاسبه SHA-256 | **TESTED** | `docs/handoff/HANDOFF_INVENTORY.md`, `docs/handoff/ZIP_INTEGRITY_REPORT.md` |
| **T-02** | Agent 2 (Android Native Architect) | حفظ Flutter در `legacy/`، استقرار معماری Kotlin + Compose + Room v3 + DataStore | **TESTED** | کامیت‌های `144b429` و `d5d2bd3` در شاخه `feat/android-native-v2` |
| **T-03** | Agent 3 & 6 (Educational & Content) | بازنویسی و غنی‌سازی ۲۳۵ فایل JSON (حذف `EX_ANS_` و `(صحیح)`، افزودن گزینه‌های واقعی و فعالیت هدایت‌شده) | **TESTED** | کامیت `0515cd9` + تست `contentV2_all39LessonsAndBanksPassFullAudit` |
| **T-04** | Agent 4 & 5 (Interactions & Child UX) | بازطراحی ترازوی دوکفه‌ای، محور اعداد، چوب‌خط، الگو، سبد شمارش و چندگزینه‌ای با RTL کامل | **TESTED** | `InteractionRouter.kt`, `InteractionValidator.kt` |
| **T-05** | Agent 7 (Adaptive Learning Engineer) | پیاده‌سازی دقیق الگوریتم SM-2، اصلاح `dueReviews` و محاسبه واقعی تکمیل درس و ستاره‌ها | **TESTED** | `AdaptiveLearningEngine.kt`, `RiaziDatabase.kt` |
| **T-06** | Agent 8 (QA / Test Automation) | اجرای واقعی `./gradlew testDebugUnitTest` و `./gradlew lintDebug` با OpenJDK 17 و SDK 35 | **TESTED** | `TEST-com.mathmvp.riazi_yar.InteractionValidatorTest.xml` (11/11 PASS) |
| **T-07** | Agent 9 (Security & Privacy Auditor) | حذف مجوز `POST_NOTIFICATIONS`، افزودن قواعد منع Backup و ارتقای `ParentGate` | **TESTED** | `aapt2 dump permissions` (`docs/SECURITY_PRIVACY.md`) |
| **T-08** | Agent 10 (CI/CD & Release Engineer) | بیلد واقعی `app-debug.apk`، `app-release-unsigned.apk` و `app-release.aab` و آماده‌سازی Workflow | **TESTED** | فایل‌های `app/build/outputs/` با هش SHA-256 |
| **T-09** | Agent 11 (Independent Reviewer) | بازبینی مستقل Diff، تطبیق شواهد با کد و تأیید عبور از گیت‌های فنی | **TESTED** | `SOURCE_AUDIT.md`, `docs/QUALITY_GATES.md` |
| **T-10** | Human Teacher Reviewer | بازبینی میدانی و تأیید کتبی معلم رسمی پایه اول | **BLOCKED** | `PEDAGOGICAL_PENDING_TEACHER_REVIEW` |


## Session 2026-12-18 (single-operator mode per owner directive b7f683ca — no sub-agents, no in-sandbox media generation)

| ID | Task | Status | Evidence |
|---|---|---|---|
| S18-01 | Sync branch with master (was 2 behind) without force-push | DONE (local) | merge commit `622f7d7`; CI conflict resolved by adopting master's `android-actions/setup-android` |
| S18-02 | Root-cause emulator job failure (run 48490583330) | DONE (local, needs CI re-run) | `btn_enter_practice` off-screen in LazyColumn; fixed with `performScrollToNode`, commit `8dad67e` |
| S18-03 | Remove unused `ic_mascot_owl.xml` | DONE (local) | no references; commit `8dad67e` |
| S18-04 | Media production packs, 39 lessons × 6 files | DONE (local) | `media_production/`, `MEDIA_MANIFEST.json`, verify_math 60/60 |
| S18-05 | Hana Character Bible from owner references | DRAFT — BLOCKED_OWNER_INPUT (confirm R1 as sole face reference) | `docs/HANA_CHARACTER_BIBLE.md` |
| S18-06 | Visual audit of 10 existing poses | DONE — all 10 REGENERATE | `docs/VISUAL_CONTENT_AUDIT.md`, prompts in `media_production/Hana Poses.md` |
| S18-07 | Video/voice files | PENDING_GEMINI_GENERATION (owner-side) | packs ready |
| S18-08 | Push branch to GitHub | BLOCKED_OWNER_INPUT (explicit push approval) | — |
| S18-09 | Formal teacher review | BLOCKED (unchanged) | — |
| S18-10 | Owner panel durable storage (replace in-memory Maps) | DONE (local) — 11/11 node tests | commit `81c5107`, `docs/OWNER_PANEL_SECURITY_REPORT.md` |

## Session 2026-12-19

| ID | Task | Status | Evidence |
|---|---|---|---|
| S19-01 | Review owner's 37 lesson films | DONE | `docs/VIDEO_REVIEW_2026-12-19.md` (27 pass, 10 fix, L13/L22 missing) |
| S19-02 | Diacritized script + transliteration for rebuilt films | DONE | `media_production/PRONUNCIATION_FILMS.md` (72 sentences, 214 words; Moein spot checks) |
| S19-03 | Rebuild 10 faulty films + produce L13, L22 (new themes, princess outfits, same face) | DONE | `media/video/` (39 files, `MEDIA_VIDEOS.sha256`), pipeline `tools/video_pipeline/` |
| S19-04 | Offline + online editions | DONE (code) — CI pending | flavours `offline` (films bundled from `media/`) and `online` (films + content JSON fetched from repo, cached); `RepoMedia.kt`, `LessonVideoCard.kt` |
| S19-05 | Lesson JSON readiness claim | DONE | `production_readiness` → `PENDING_TEACHER_REVIEW` (40 files), SHA256SUMS regenerated |
| S19-06 | Regenerate 10 Hana poses to approved look | DONE | `res/drawable-nodpi/hana_*.png` |
| S19-07 | Formal teacher review | BLOCKED (needs a human teacher) | — |
