# Lesson video review — 2026-12-19

Source: owner upload `outputs.zip` (777 files, 306 MB). Reviewed file per lesson: `G1-LXX/style/lesson.mp4` (identical to `G1-LXX_style.mp4`), 1920×1080, 24 fps, 33–81 s, 1.8–4.3 MB.
Method: frame captures at the end of every storyboard scene (6 per lesson) + mid-cue frames for L01–L08, cue text vs on-screen text, quiz answers recomputed, audio RMS per cue (all 37 have speech in every cue). Not a human listening test.

## Coverage
- Delivered: 37 of 39. **Missing: G1-L13, G1-L22.**
- Voice: Microsoft Edge neural TTS `fa-IR-DilaraNeural` (synthetic), not the owner's Gemini voices. Exception: `G1-L15_final.mp4` / `v2` (48 s, owner voices).
- Hana: static poses, no lip-sync.

## Pass — no content error found (27)
L01, L02, L03, L05, L06, L07, L08, L09, L11, L14, L15, L16, L18, L20, L21, L23, L24, L25, L26, L27, L29, L31, L32, L33, L34, L36, L39
Cosmetic notes: L16 "کانگورو" drawn as a bird; L18 ladybug drawn as six red dots; L21 shells look like mushrooms; L23/L25/L27/L29/L30 quiz caption overlaps the drawing; L31 "دوازده بزرگ‌تر است یا نه؟" is ambiguous (نه = nine / no) → suggest «یا عدد نه»; L39 mentions a clock ("ساعت هم نه است") but none is shown.

## Fix required before integration (10)
| Lesson | Problem |
|---|---|
| L04 | Narration: «ردیف پایین پنج سیب دارد»; screen shows rows side by side labelled ردیف اول/دوم. |
| L10 | Scene 2: cookies are all given away but the number «۳» stays on screen (should become ۰). |
| L12 | «دوست‌های عدد پنج»: equation strip overflows the card, cut at both edges. |
| L17 | «خانواده جمع و تفریق» and quiz: equation strip overflows / is cut. |
| L19 | Scene 3 «پنج و سه می‌شود هشت»: equation ends «۵ + ۳ =» without ۸. |
| L28 | Scene 2 «۷ + ۳ =» without ۱۰; «دوست‌های عدد ده» strip overflows. |
| L30 | Scene 3: numbers ۱۷ and ۱۸ drawn on top of each other; ۱۹ never shown. |
| L35 | Answer screen: «۶ + ۴ = ۱۰ | ۱۰ − ۲ =» cut at the left edge and missing ۸. |
| L37 | Narration says pencils/hand-spans are laid end-to-end «بی‌فاصله», but they are drawn with gaps — teaches the opposite. |
| L38 | Scenes 3–4 «۱۰ + ۵ + ۲ + ۱ =» without ۱۸; answer «۱۰ + ۵ + ۵ ۲۰» missing «=». |

## Status
Not integrated into the app (owner condition: integrate only if complete). Next: fix 10, produce L13 and L22, re-check, then wire into lesson screen.
