# تابلو وضعیت وظایف و ایجنت‌ها (`governance/TASK_BOARD.md`)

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
