# Brief: line-by-line pedagogical review of RIAZI-YAR Grade-1 questions (not auto-verified)

Repo (read-only for you, do NOT git commit/push/checkout): /workspace/work/oss/RIAZI-YAR (branch feat/hana-math-v3.0.0)
List of rows: docs/review/TEACHER_REVIEW_G1.csv (UTF-8 BOM). Review only rows with auto_verified == "no" in YOUR lesson range.
Full question data (payload, visual spec, options, hints, feedback) lives in app/src/main/assets/content_v2/{lessons,assessments,remedial,interactions}/G1-Lxx_*.json — find each question_id there and read the whole object, not just the CSV.

Audience: Iranian first-graders (age 6–7), Persian. {{STUDENT_NAME}} is a placeholder; keep it.

For EVERY row check:
1. Correctness: given prompt + payload/visual + options, is the stored correct answer right and the only right answer? Count objects in visual payloads, check clock times, place values, balance equations, patterns, shapes.
2. Consistency: prompt numbers/objects match the payload/visual and options; options unique; no option leaks the answer; hint does not give the answer away.
3. Language: natural, grammatical Persian a 6-year-old understands; no odd combinations (e.g. "بازی محور با سارا", place/object mismatches like oranges in a craft box); measure words correct; short.
4. Grade fit: numbers and concepts inside Grade-1 syllabus for that lesson.
5. Math direction: math expressions must stay wrapped in U+2066 … U+2069 (LRI/PDI) as they are now.
6. No duplicate: the new prompt must not be identical to any other prompt in the whole content.

Output: write /workspace/work/riazi_review/findings_<range>.tsv with header
question_id\tverdict\tseverity\tissue\tfield\tnew_value
- verdict OK or FIX. One line per reviewed row (OK rows: issue/field/new_value empty).
- severity: critical (wrong/ambiguous answer), major (mismatch, leak, confusing), minor (wording).
- field: prompt_fa | options | correct_answer | hint | payload ; new_value = the exact full corrected value (for JSON fields, compact JSON). Never change the answer unless it is actually wrong; prefer fixing the prompt.
Also write summary_<range>.md: counts reviewed / OK / FIX by severity, and patterns found.
Be exhaustive; do not sample. Do not invent data you did not read. Finish with the counts in your final reply.
