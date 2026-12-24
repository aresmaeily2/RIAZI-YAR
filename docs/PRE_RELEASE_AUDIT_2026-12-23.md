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
