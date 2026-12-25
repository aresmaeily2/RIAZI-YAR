# Pre-release audit — Hana Math 3.0.0 (2026-12-23)

Owner directive 50f1178a (re-issued 12-point directive): no merge / tag / GitHub Release until every item is done and documented. Supersedes the status column of `PRE_RELEASE_AUDIT_2026-12-19.md` (its §8 protocol and §10 security notes still apply).

| # | Item | Status 12-23 | Evidence |
|---|---|---|---|
| 1a | Offline edition independent | DONE-CODE + emulator | no INTERNET permission in offline flavour; CI emulator run with airplane mode on Android 10/11/12/13/14 (API 29/30/31/33/34): app starts, 0 crashes (run 51294621431) |
| 1a | Airplane mode on a real phone | PARTIAL 12-24 | Firebase Test Lab physical devices can't toggle airplane mode; proof = offline APK declares no INTERNET permission (aapt, CI) + app ran on 5 real phones with 0 crashes and no network samples (see §8 table) |
| 1b | Online edition (repo content, staged download, cache, delta) | DONE-CODE | `media/ContentSync.kt`; manifest `content_version 2026.12.23.1` |
| 2 | Content management | DONE-CODE | see 12-19 audit §2 |
| 3 | Owner panel additions | DONE-CODE | `ContentAdminScreen` + server endpoints |
| 4 | Duplicate prompts | DONE | `tools/audit_content.py`: verbatim 0, number-only templates 0, warnings 0 (50 prompts rewritten 12-23) |
| 4 | 1144 questions without human review | AI-REVIEWED + FIXED; teacher sign-off BLOCKED | every one of the 1144 read in full against its payload: 1093 fixed (45 critical: two right answers / ambiguous; 804 major: answer-leaking hints/prompts, mismatches; 244 minor), 51 OK, 0 stored answers wrong. Files: `docs/review/ai_review_2026-12-23/`; `TEACHER_REVIEW_G1.csv` now has `ai_review_2026-12-23` columns for the teacher |
| 4b | App bugs found by the review | DONE | 14 fixed (balance scale showed answer, MC had no picture, apples-only counter, symmetry check, place value ≤99 + bundles, hints in deferred mode, criteria leak, number line, tally bundle, isolates, default name «دوست من», sorting criterion, items_count, assessment hint clamp) + 16 regression tests |
| 5 | L13 and L22 | DONE-CODE | 12-19 audit |
| 6 | Gemini media packs for 39 lessons | DONE | `media_production/` |
| 7 | One visual identity | DONE | `docs/HANA_CHARACTER_BIBLE.md` + `media_production/reference/` |
| 8 | Real devices Android 10–14 | PARTIAL 12-24 (offline) | Firebase Test Lab run 51592927139: Android 12/13/14 PASS; Android 10/11 failed the UI test at the profiles «back to home» button (below the fold on small phones) → fixed 2a80d1f, verified on Test Lab virtual small phones API 29/30 (run 51594456081); physical re-run of the offline edition and the online edition pending (Spark quota 5 physical runs/day, used 12-24). Table below |
| 9 | Size optimisation | DONE (v2) | films re-encoded from the 1080p originals: H.264 High 720p CRF 28 veryslow tune animation, AAC-LC 40 kb/s mono 32 kHz, faststart → 42.28 MB → 30.54 MB (−27.7 %; −63.7 % vs originals 84.07 MB); SSIM vs original mean 0.994, min 0.991; durations ±0.03 s; 0 duplicates. `docs/MEDIA_OPTIMIZATION_SSIM_v2.csv`. HEVC tested: no meaningful gain, kept H.264 for compatibility |
| 10 | Online security | DONE-CODE | 12-19 audit §10 |
| 11 | Signed APK/AAB | BLOCKED (owner key) | no `KEYSTORE_*` secrets in the repo; release build compiles with 0 Kotlin warnings (lint prints AGP "Missing analysis API method" tool messages only) |
| 12 | Merge, tag, release | NOT STARTED (by directive) | — |

## Emulator evidence (CI run 51294621431, commit 7fb0251) — not a substitute for §8 real devices
Cold start = `am start -W` TotalTime, mean of 3, offline edition in airplane mode, idle screen (CPU and jank at idle are not meaningful).

| Device | Android | Startup ms | PSS MB | Crash | Airplane OK | Data MB (online first start) |
|---|---|---|---|---|---|---|
| emulator pixel_6 | 10 (API 29) | 2829 | 61.3 | 0 | yes | 0.03 |
| emulator pixel_6 | 11 (API 30) | 1659 | 66.0 | 0 | yes | 0.07 |
| emulator pixel_6 | 12 (API 31) | 2508 | 66.7 | 0 | yes | 18.37 |
| emulator pixel_6 | 13 (API 33) | 3665 | 73.3 | 0 | yes | 0.07 |
| emulator pixel_6 | 14 (API 34) | 3221 | 69.0 | 0 | yes | n/a |

Instrumented UI test passes on all five API levels. Evidence artifacts: `hana-math-v3.0.0-emulator-evidence-api<NN>`.

## Real devices — Firebase Test Lab (offline edition, 2026-12-24)

Workflow `.github/workflows/firebase-testlab.yml` (manual). Run [51592927139](https://github.com/aresmaeily2/RIAZI-YAR/actions/runs/51592927139), commit ccb50af, matrix `matrix-34h911p0fpg4y`, one instrumented UI test (`MainNavigationUiTest`) per device. Offline APK: no INTERNET permission (aapt). Startup = Test Lab app start time (initial display; Pixel 9 from the logcat «Displayed» line). Memory/CPU = Test Lab performance samples during the test. Test Lab gives no FPS for instrumentation runs (gfxinfo jank logging added to the test in 2a80d1f for the next run).

| Device | Android | UI test | Crashes | Startup ms | Mem avg MB | Mem peak MB | CPU avg % | FPS / jank | Network |
|---|---|---|---|---|---|---|---|---|---|
| Samsung Galaxy S9 (starlte) | 10 (API 29) | FAIL* | 0 | 1199 | 109.4 | 160.2 | 14.8 | n/a | no samples (offline) |
| Google Pixel 5 (redfin) | 11 (API 30) | FAIL* | 0 | 681 | 98.5 | 140.5 | 15.8 | n/a | no samples (offline) |
| Google Pixel 6 (oriole) | 12 (API 31) | PASS | 0 | 477 | 128.0 | 169.3 | 14.9 | n/a | no samples (offline) |
| Google Pixel 7 (panther) | 13 (API 33) | PASS | 0 | 374 | 138.1 | 179.0 | 12.5 | n/a | no samples (offline) |
| Google Pixel 9 (tokay) | 14 (API 34) | PASS | 0 | 323 | 151.7 | 192.5 | 13.5 | n/a | no samples (offline) |

\* `Expected exactly '1' node … 'بازگشت به صفحه اصلی'`: on the smaller screens the back button (last item of the profiles LazyColumn) was not composed and the keyboard stayed open. Fixed in 2a80d1f (keyboard closes after creating a profile, test scrolls lists to their targets); virtual re-check run 51594456081 PASS on Generic Small Phone API 29 and Medium Phone API 30. App itself did not crash on any device.

Pending: physical re-run of the offline edition on Android 10/11 (or all five) and the online edition (network bytes) — next day's quota.

## Owner feedback 2026-12-25 (offline APK f632c0e) — navigation, voice, deep audit

Owner report: (1) menus not attractive or simple, no back button, can't move forward/backward; (2) voices don't play; (3) wants navigation like «ریاضی‌یار ششم ۲» (child picks any lesson / any part, previous/next part and lesson, back and home everywhere, Android back works); (4) deep audit. Still: no merge, no tag, no public release.

### 1. Navigation (modelled on SIX-2 `MainActivity`/`HomeScreen`/`LessonPlayerScreen`, read-only reference clone)
| Before | After |
|---|---|
| Home = 12 long text buttons; Chapters → Lessons → lesson menu of 6 text buttons | Home = Hana greeting + 6 big colour tiles (درس‌ها، ادامه بده، مرور امروز، جایزه‌ها، کارنامه، پروفایل) and a small «برای بزرگترها» row |
| No top bar, no back/home buttons; screens pushed on top of each other (`navigate(HOME)` added a new Home) | `HanaTopBar` on every screen: big «بازگشت» (→ in RTL) + title + 🏠 Home. `HanaNavigator` keeps the back stack = hierarchy Home → درس‌ها → درس → بخش, so on-screen Back and Android system Back always go exactly one level up; Home pops to the single Home |
| Chapter list then lesson list | One lesson grid: all 39 lessons as big cards (number bubble, title, ⭐/progress, colour = new/in progress/done), chapter filter chips «همه، فصل ۱…۸»; filter and scroll are kept when coming back |
| Lesson parts reachable only from the lesson menu; forward-only buttons | Part chips under the top bar on every lesson screen: 🎬 فیلم و شروع · 🔍 کشف · 💡 مثال · 🤝 با هم · ✏️ تمرین · 🛟 کمک بیشتر · 📝 آزمون · 🏆 جایزه — tap any part. Lesson start screen also shows the parts as big tiles |
| — | Bottom bar inside a lesson: «درس قبل» · «قبلی» (part) · «بعدی» (part) · «درس بعد»; disabled at the first/last lesson; «بعدی» on the last part opens the next lesson. Remedial «کمک بیشتر» is a side trip (next → آزمون, previous → تمرین) |
| Inside a part only «next example / next step» | `StepNavigator` in کشف/مثال/با هم/تمرین/کمک بیشتر: ‹ previous · «تمرین ۵ از ۳۰» · next › plus numbered circles to jump to any step. The final test keeps forward order (it is scored) and shows a progress bar |
| — | ≥ 48 dp touch targets (bars 52–60 dp), auto-mirrored arrows (correct in RTL), Vazirmatn on every text style, `statusBarsPadding` (Android 15 edge-to-edge), `adjustResize` for the keyboard |

Files: `ui/navigation/LessonNav.kt` (LessonPart, LessonOrder, HanaNavigator), `ui/components/HanaNavChrome.kt` (top bar, part chips, bottom bar, step navigator, big tiles), `ui/navigation/AppNavigation.kt` (rewritten shell + screens).

### 2. Voice — root causes and fix
What the app has: **no recorded voice files** for in-app speech (repo and APK). Hana's in-app voice is 100 % Android text-to-speech; the 39 lesson films carry their own narration (AAC mono 32 kHz, verified with ffprobe) and play through VideoView independently of TTS.
Root causes found:
1. **Manifest had no `<queries>` for `android.intent.action.TTS_SERVICE`.** With targetSdk 35, Android 11+ hides every TTS engine from the app (package visibility) → `TextToSpeech` finds no engine → init error → every «🔊» did nothing. Fixed in `AndroidManifest.xml`.
2. **The engine was released when MainActivity was destroyed** (`AudioEngine.onDestroy → release()`), but the engine is a process-wide singleton: after rotation, theme change or leaving with Back and reopening, the backend stayed `null` forever → silent until the process was killed. Now `onDestroy` only stops speech; the backend is re-created on demand if it was ever released.
3. **Most phones' default engine (Google/Samsung) has no Persian voice.** The backend now checks the voices of the default engine and then every other installed engine (eSpeak NG, etc.), picks an installed offline Persian voice (`setVoice`, then `fa-IR`/`fa`), and routes speech to the media stream (volume keys work).
4. Text asked for while the engine was still starting was dropped; it is now spoken when Persian becomes ready (6 s window).
Fallback when no Persian voice exists on the phone: no crash; the text stays on screen, the audio bar says «صدای فارسی روی این گوشی نصب نیست», Home shows a notice for parents, and «تنظیمات صدا» shows a diagnostic (status, installed engines, chosen engine/voice, recorded clips, last error) with buttons «تنظیمات متن به گفتار», «نصب داده صدا», «دوباره بررسی کن». New: short «correct / try again» chimes synthesised in code (no files, work without TTS; switch in sound settings).
Recorded voice (optional, owner decision): `AudioEngine` now plays `assets/voice/<key>.m4a|mp3|ogg` instead of TTS when a clip exists for the exact sentence. `docs/voice/VOICE_LINES_G1.csv` lists **2,481 unique read-aloud lines** (stories, discovery steps, examples, questions, hints, remedial, test) with their keys; 183 question templates contain the child's name and can only be spoken by TTS. No voice was generated or invented; producing recordings needs the owner's choice of voice and approval.

### 3. Deep audit — other issues found and fixed
| # | Issue | Fix |
|---|---|---|
| A1 | «تلاش مجدد» on error cards in کشف/مثال/فعالیت/تمرین/جبرانی/سنجش did nothing (`onRetry = {}`) | real reload for every part |
| A2 | Lesson completion «بازگشت به خانه», profiles «بازگشت» and parent settings pushed a NEW Home/screen on the stack (Back then walked through old screens) | `HanaNavigator.goHome()/back()` |
| A3 | Practice: with free step navigation, solving question 20 would have counted 20 answered (inflated stars/completion) | `PracticeProgressRules`: «answered» grows only along the unbroken run from question 1 (unit-tested) |
| A4 | Guided activity jumped straight to practice after the last step (child never saw the feedback) | stays, shows feedback and a «ادامه: تمرین» button |
| A5 | Practice end jumped straight to the test | «همهٔ تمرین‌ها تمام شد! برو به آزمون» button |
| A6 | Speech kept running after leaving a screen; film and TTS could overlap | speech stops on every screen change and when the film starts |
| A7 | Assessment hint button never spoke (no speak callback) | wired |
| A8 | Child-facing text showed Latin IDs/digits: «درس G1-L03 (G1_SN03_…)», achievements «درس G1-L01 با 3 ستاره», completion «درس G1-L15» | lesson number + title, Persian digits (old achievements reformatted on display) |
| A9 | Only 5 typography styles used Vazirmatn; bodyMedium/bodySmall/labels (most text) fell back to the system font | all 15 styles Vazirmatn, larger line height |
| A10 | Parent gate: text keyboard for a numeric answer; header text could push «خروج و قفل» off small screens; no scroll with keyboard open | numeric keyboard, weighted text, scrollable |
| A11 | Progress dashboard rows not tappable, raw lesson IDs | tap opens the lesson; number + title |
| A12 | Apple counter row (9 × 30 dp) clipped on 360 dp phones | 26 dp icons, 4 dp gaps |
| A13 | Small touch targets: Hana «🔊» text button (~36 dp), audio bar 42–44 dp | ≥ 48 dp |
| A14 | Empty-content crash risk (`coerceIn(0, -1)` on an empty list) in guided/practice/remedial/assessment | empty-part card with «ادامه» |
| A15 | Unused `CHAPTER_COMPLETION` route, chapter screen duplicated the lesson list | removed / merged into the grid |
| A16 | **Math «؟» drawn on the wrong side on Android**: «۳ − ۲ = ؟» appeared as «؟۳ − ۲ =» (seen in the API 34 emulator screenshot of the practice screen). «؟» (U+061F) is a strong RTL character and escaped the LTR isolate; affects every «… = ؟» prompt, sequences «۵، ۱۰، ؟» and the balance-scale labels | 730f602 wrapped only «؟» in LRO…PDF — **not enough**: the API 34 screenshot of 730f602 still showed «؟۳ − ۲ =» (the «؟» stays on a deeper bidi level than the formula and Android draws that run on the wrong side; ICU4J 75 gives the right order for both versions, so this is the Android text stack). Fix (next commit): a letter-free LTR isolate holding «؟» is put whole under one override, LRI LRO «۳ − ۲ = ؟» PDF PDI → one level, one LTR run; isolates with words keep LRO only around «؟»; spoken text unchanged; `QuestionMarkBidiTest`. **Confirmed** on the CI screenshots `nav_04_practice_step.png` of a019e7e (API 34 and API 29, run 51818654016): «۳ − ۲ = ؟» |
| A17 | Lesson-skip glyphs ⏮/⏭ pointed the LTR way in the RTL bottom bar | swapped (emoji are never mirrored) |
| A18 | Chapter header «ترم ۱ · فصل ۱»: the middle dot looks like Persian zero («ترم ۰۱») | «فصل ۱ (ترم ۱) — ۰ از ۵ ✅» |
| A19 | Audio transcript of the previous screen («متن استاندارد خوانش…») showed on the next screen | reset on every screen change |
| A20 | **Not fixed, watch**: one intermittent app crash inside Compose itself on API 34 during the UI test (`NullPointerException … LayoutNode.getZIndex()` while drawing an overscrolled list; PR run 51818660143, job re-run green, same commit green in run 51818654016). No app frame in the stack; Compose BOM 2024.10.01. If it shows up again or on a real device, try a newer Compose BOM | — |

### 4. Tests
Unit (JVM): `NavigationAndAudioRulesTest` (10 tests: part order and remedial side trip, route round-trip, lesson prev/next at edges, practice-progress rule, backend re-created after release, startup speech, text fallback, recorded clip beats TTS, clip keys, chime setting) + `VoiceLinesExportTest`. Instrumented: `MainNavigationUiTest` rewritten — lesson grid, chapter filter, part chips, next/previous part, Android system back from a part and from a lesson, step next/previous/jump in practice, next/previous lesson, Home from inside a part, no Back on Home; second test waits until the audio engine leaves INITIALIZING, logs the diagnostics and opens the sound screen. Screenshots `nav_*.png` saved in the CI evidence artifacts (`emulator_evidence/nav_shots/`), plus `audio_log.txt` and `tts_engines.txt` per API level.
