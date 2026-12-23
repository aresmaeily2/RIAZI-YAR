# Pre-release audit — Hana Math 3.0.0 (2026-12-23)

Owner directive 50f1178a (re-issued 12-point directive): no merge / tag / GitHub Release until every item is done and documented. Supersedes the status column of `PRE_RELEASE_AUDIT_2026-12-19.md` (its §8 protocol and §10 security notes still apply).

| # | Item | Status 12-23 | Evidence |
|---|---|---|---|
| 1a | Offline edition independent | DONE-CODE + emulator | no INTERNET permission in offline flavour; CI emulator run with airplane mode on Android 10/11/12/13/14 (API 29/30/31/33/34): app starts, 0 crashes (run 51294621431) |
| 1a | Airplane mode on a real phone | BLOCKED (device) | Firebase Test Lab or owner phone |
| 1b | Online edition (repo content, staged download, cache, delta) | DONE-CODE | `media/ContentSync.kt`; manifest `content_version 2026.12.23.1` |
| 2 | Content management | DONE-CODE | see 12-19 audit §2 |
| 3 | Owner panel additions | DONE-CODE | `ContentAdminScreen` + server endpoints |
| 4 | Duplicate prompts | DONE | `tools/audit_content.py`: verbatim 0, number-only templates 0, warnings 0 (50 prompts rewritten 12-23) |
| 4 | 1144 questions without human review | AI-REVIEWED + FIXED; teacher sign-off BLOCKED | every one of the 1144 read in full against its payload: 1093 fixed (45 critical: two right answers / ambiguous; 804 major: answer-leaking hints/prompts, mismatches; 244 minor), 51 OK, 0 stored answers wrong. Files: `docs/review/ai_review_2026-12-23/`; `TEACHER_REVIEW_G1.csv` now has `ai_review_2026-12-23` columns for the teacher |
| 4b | App bugs found by the review | DONE | 14 fixed (balance scale showed answer, MC had no picture, apples-only counter, symmetry check, place value ≤99 + bundles, hints in deferred mode, criteria leak, number line, tally bundle, isolates, default name «دوست من», sorting criterion, items_count, assessment hint clamp) + 16 regression tests |
| 5 | L13 and L22 | DONE-CODE | 12-19 audit |
| 6 | Gemini media packs for 39 lessons | DONE | `media_production/` |
| 7 | One visual identity | DONE | `docs/HANA_CHARACTER_BIBLE.md` + `media_production/reference/` |
| 8 | Real devices Android 10–14 | BLOCKED (devices) | emulator evidence below; real-device table still empty |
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
