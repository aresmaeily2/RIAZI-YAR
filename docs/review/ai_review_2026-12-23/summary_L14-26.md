# Teacher review – G1-L14 … G1-L26 (rows with auto_verified = "no")

Scope: in G1-L14 to G1-L26, only **L18, L19, L20, L23, L24, L25 and L26** have rows with `auto_verified = no` (43 each). L14–L17, L21 and L22 are all `yes`, so they are out of scope. I read every question object in full (prompt, options, payload, correct_answer, both hints, success/post-submit feedback) from `content_v2/{lessons,assessments,remedial}`. I also checked each one against what the app actually draws (`ui/interactions/InteractionRouter.kt`, `InteractionValidator.kt`).

## Counts

| | rows |
|---|---|
| Reviewed | **301** |
| OK | **18** |
| FIX | **283** |
| – critical | 16 |
| – major | 230 |
| – minor | 37 |

Per lesson (severity is the worst issue in the row):

| Lesson | OK | critical | major | minor |
|---|---|---|---|---|
| L18 (numbers 6–7) | 9 | 0 | 17 | 17 |
| L19 (numbers 8–9, tally) | 9 | 0 | 17 | 17 |
| L20 (compare 0–9) | 0 | 5 | 38 | 0 |
| L23 (basic shapes) | 0 | 0 | 43 | 0 |
| L24 (sides/corners) | 0 | 0 | 43 | 0 |
| L25 (symmetry) | 0 | 11 | 29 | 3 |
| L26 (patterns) | 0 | 0 | 43 | 0 |

Stored correct answers: none had to change. Every answer was re-derived (dot counts, tally 5+n, relations, shape button codes 1 circle / 2 triangle / 3 square / 4 rectangle, side counts, symmetry counts, pattern period). All of them are right. The critical rows are critical because a **second option is also correct**, not because the key is wrong.

## Output format note
Many rows need more than one field changed. As the brief asks, each row is one line. `field`/`new_value` hold the most severe fix (ties: options > prompt_fa > hint). Every other fix is in `issue` as `|| ALSO (severity) <key>: <reason> → <exact new value>`. `field = hint` means a `feedback_policy` hint, and the exact key (`scaffolded_hint_fa` or `hint_on_first_error_fa`) is in brackets in `issue`. The same changes are also in machine-readable form, keyed by question_id and exact JSON key, in `patch_L14-26.json`.

Checks run on the proposed values:
- No new prompt matches any other prompt in the whole content (1,677 prompts).
- Option ids and the correct option id are unchanged, and all options in each row are unique.
- Every math expression or relation symbol is wrapped in U+2066 … U+2069.
- `{{STUDENT_NAME}}` is kept wherever it appeared.

## Critical (16)
- **L20 – 5 rows (IND-02, IND-12, IND-17, IND-27, REM-02):** one distractor is a true statement on its own (`⁦۳ = ۳⁩`, `⁦۸ = ۸⁩`). The question asks «کدام رابطه ریاضی درست است؟», so there are two right answers. Fix: replace it with a false relation of the same pair.
- **L25 – 11 symmetry multiple-choice rows:**
  - Sets with the correct option «برگ متقارن…»: «پرچم سه‌گوش» and «مداد تراش‌خورده» are symmetric too.
  - Sets with the correct option «چهره آدمک…»: «دو دایره کوچک و بزرگ» is symmetric about the line through both centres.
  - Fix: new option labels for all four L25 option sets.

## Recurring major patterns
1. **Hints give away the answer (all 7 lessons).** In nearly every multiple-choice, number-line and pattern item, the level-2 hint states the answer. Examples: «مجموع مهره‌ها برابر ۷ است», «رابطه درست … ⁦۴ > ۱⁩ است», «مهره را روی عدد ۹ ببر», «نام این شکل «مثلث» است», «نوبت به «بزرگ» می‌رسد». The hint button is available before the first attempt (`InteractionRouter`), so two taps reveal the answer. Replaced with method hints that don't name the answer.
2. **Prompt names the answer (L23 and L24 shape-builder).** For example: «شکل هندسی «مربع» را روی تخته هندسه انتخاب کن» on a board whose buttons are labelled «مربع»; «شکلی را که دارای ۵ ضلع است … فعال کن» on a chip labelled «۵ ضلع». Rewritten so the child has to recognise the shape or recall how many sides it has.
3. **Answer given away in option text (L25).** For example «برگ متقارن…» and «…با دو بال هم‌شکل» against «نامتقارن / کج / نامنظم».
4. **Odd place/object pairings and unnatural Persian.**
   - Place/object: sparrows «در کیف مدرسه», dragonflies «در قفسه کتابخانه», leaves/cherries/butterflies «در ویترین اسباب‌بازی», a counting card «در سینی میوه», a road sign or classroom door seen «در باغچه / روی نیمکت حیاط», a wall clock or bicycle wheel «روی میز کلاس», a circle built from straws or matchsticks.
   - Unnatural Persian: the L23 frame «در مشاهده وسایل … توسط X»; the L18/L19 tally frame «تعداد ۷ عدد … که … شمرده است را با چوب‌خط استاندارد نمایش بده»; leftover template tokens «(فرفره)», «(برگ)» in the L20 number-line prompts; parenthetical places «(در سینی میوه)» in the L25 grid prompts.
5. **Direction (L26).** The prompts and H1 say «از چپ به راست», but the sequence sits inside an RTL Persian sentence, so «؟» shows at the left end. Direction words are removed. The original LRI-wrapped math was not affected.
6. **Text doesn't match what the app shows.**
   - L24 H1 says «در تصویر دنبال کن», but visual_multiple_choice draws no picture.
   - L25 grid prompts name cells as زرد/بنفش/سبز/نارنجی/قرمز, but the board always draws blue.
7. **Wrong concept in a hint (L26 dot pattern).** H1 talks about a «واحد تکرارشونده» (repeating unit), but ۱،۲،۳،۴ نقطه is a growing pattern with no repeating unit.
8. **Grade fit (minor).** L19 count distractors ۱۰/۱۱ and L20 relations with ۱۰ fall outside the 0–9 range; replaced with in-range values. A pizza slice is not a 3-straight-sided triangle (curved crust), so it was replaced with a triangular sandwich.

## Left unchanged (judgement calls)
- The 18 OK rows are L18/L19 drag-and-drop items with a sensible object and place (books, notebooks or toy cars on a class desk, red apples, spinning tops in a toy window).
- Tally level-2 hints («برای ۷ به ۱ بسته ۵تایی و ۲ خط تکی نیاز داری») are kept. They teach the bundling method and the target number is already in the prompt.
- In L24, the names «پنج‌ضلعی/شش‌ضلعی» carry their number by nature. This is accepted as normal vocabulary.
- L23 rectangle distractor «پنج‌ضلعی» and L26 distractors «◇ لوزی», «نقطه‌ای», «نازک/خمیده» are a bit outside the core syllabus or odd, but they are clearly wrong and don't create ambiguity. Left as is.

## App-level issues found (not fixable in content; flagged for developers)
- `DragAndDropCountView` always draws an apple icon (`ic_apple_counter`), whatever object the prompt names (books, cars, butterflies…).
- The symmetry board (`GeometryShapeBuilderView`, «تقارن») only checks *how many* right-hand cells are lit (`bitCount`), not *which* ones. A non-mirrored answer is marked correct.
- `VisualMultipleChoiceView` draws only option buttons. Any "picture" must be in the prompt text (emoji), so item wording should never refer to an image.
