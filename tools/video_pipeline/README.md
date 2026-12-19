# Lesson video pipeline (G1)

Source: owner's `outputs.zip` (2026-12-19), patched on 2026-12-19:
- TTS (edge-tts `fa-IR-DilaraNeural`) reads the diacritized script `diacritized.json`; subtitles use the plain text.
- Per-lesson environment and Hana outfit: `LESSON_BG=<bg.png> HANA_ASSETS=<dir with p0..p3.png> HANA_POSESET=1` (p0 greet, p1 explain, p2 think, p3 cheer). Generated images are kept outside the repo.
- Fixes: multi-equation strips drawn as separate lines; missing result tokens (L38); L10 count-down number; L30 successive 17/18/19; L37 units laid end to end; option highlight no longer sweeps through wrong answers; Pillow BASIC layout so Persian is not double-reversed.
Run: `./run10.sh G1-L37 ...` → `out/G1-LXX/lesson.mp4`.
