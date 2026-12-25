# Review summary: G1-L27 to G1-L39 (rows where auto_verified = no)

Lessons with rows in range: L27, L28, L29, L30, L31, L34, L36, L37, L38, L39. L32, L33 and L35 have no rows with auto_verified = no.

## Counts
| | rows |
|---|---|
| Reviewed | 392 |
| OK | 24 |
| FIX, total | 368 |
| FIX, critical | 2 |
| FIX, major | 277 |
| FIX, minor | 89 |

By lesson:
| Lesson | OK | critical | major | minor |
|---|---|---|---|---|
| L27 | 9 | 0 | 24 | 10 |
| L28 | 0 | 0 | 43 | 0 |
| L29 | 9 | 0 | 14 | 6 |
| L30 | 6 | 0 | 14 | 9 |
| L31 | 0 | 2 | 41 | 0 |
| L34 | 0 | 0 | 43 | 0 |
| L36 | 0 | 0 | 0 | 43 |
| L37 | 0 | 0 | 28 | 15 |
| L38 | 0 | 0 | 43 | 0 |
| L39 | 0 | 0 | 27 | 6 |

Every stored correct answer was checked against the prompt, payload and options. No stored answer is wrong, and no `correct_answer` is changed.

## Files
- `findings_L27-39.tsv`: one line per row. In `field`, a single change is written as `prompt_fa` or `options`. When a row needs several changes, `field` joins them (for example `prompt_fa+hint`, `prompt_fa+options+hint+feedback`). In that case `new_value` is a compact JSON object keyed by the exact field names (`prompt_fa`, `options`, `hint_on_first_error_fa`, `scaffolded_hint_fa`, `success_message_fa`, `post_submit_feedback_fa`).
- `patch_L27-39.json`: maps each question_id to a list of `{file, json_path, old, new}` (368 question ids, 1048 entries).
  - Independent-practice questions exist twice, in `lessons/*_lesson.json` and in `lessons/*_independent_30q.json`. The patch has an entry for both copies.
  - Feedback and hint paths point to `….feedback_policy.<key>`.
  - Tested by applying every entry in memory: every `old` value matched the current file, and every changed `prompt_fa` keeps its U+2066…U+2069 wrapping. Nothing was written to the repo.
- Every new prompt was checked against all prompts in content_v2. None is identical to another prompt, and none repeats another new prompt.

## Critical (answer ambiguous)
- **G1-L31-IND-05** and **G1-L31-IND-26**: one distractor reads «⁦۱۱ = ۱۱⁩», which is itself a true statement. The question asks «کدام رابطه ریاضی درست است؟», so two options are correct. Fix: change that label to «⁦۱۱ = ۱۰⁩».

## Patterns found
1. **Hints that give away the answer (most of the major rows).** The second hint (`scaffolded_hint_fa`) states the result:
   - «پاسخ درست ۴ است»
   - «مهره را روی ۱۴ قرار بده»
   - «وزنه ۳ را در کفه راست بگذار»
   - «۲ مکعب یکی انتخاب کن»
   - «رابطه درست … عبارت ⁦…⁩ است»
   - «حاصل ⁦۱۰ + ۲ = ۱۲⁩ است»
   - «مبلغ ۱۳ واحد را روی ابزار بساز»
   - «طول برابر ۴ گام کوچک است»
   - «عدد ۲۰ یعنی ۴ دسته ۵تایی»

   Each one is replaced with a counting step that does not state the number.
2. **Hints and prompts that point to a picture that is not drawn.** `visual_multiple_choice` shows only text options. Yet hints say «خانه‌های خالی قاب ۱۰تایی را بشمار» (L27) or «در تصویر دنبال کن» (L39 shape questions), and one prompt opens with «خوب به تصویر نگاه کن».
3. **The prompt contains the answer.**
   - L39 shape builders: «شکلی را که دارای ۳ ضلع است … فعال کن».
   - L37 length questions: «۴ گام کوچک جا شده؛ طول چقدر است؟». These are rewritten so the child counts the units.
   - L39-IND-25: the correct option's label «کاشی مربعی تاشده از خط وسط» repeats the cue from the prompt.
4. **Scenes that don't make sense.** These came from mixing names, places and objects without checking the result. Examples:
   - «مسابقهِ در سینی میوه با کمک پرتقال»
   - «گنجشک‌ها در قاب ده‌تایی، در سینی میوه»
   - «در ویترین اسباب‌بازی دفترچه جمع کرده»
   - «در کیف مدرسه می‌پرسد»
   - waking up by the classroom clock; breakfast in the library; class starting in the kitchen
   - measuring a pencil case or a notebook with footsteps
   - «چوب‌کبریت بی‌خطر»
5. **Spelling.** Broken plurals: «سنجاقکهایِ», «گل لالههایِ», «توپ کوچکها», «مدادشمعیها», «ستاره طلاییها». Wrong ezafe marker: «روزانهِ», «مسابقهِ».
6. **Filler openers in L39** («با حوصله تصمیم بگیر؛», «هانا کنارت نشسته است؛», …), which say nothing to the child.
7. **Text that contradicts the screen.** L39-IND-17 and REM-03 call the left cells red or green, but the app always draws them blue, and the red bar is the symmetry line. Their feedback text is fixed too.
8. **Nonsense hint for 20 on the number line.** L30: «از عدد ۲۰ به اندازه ۰ واحد به راست برو».
9. **Minor, left as is (mentioned in the issue text only).**
   - L37 strip comparison: the distractor «هیچ‌کدام طولی ندارند» is silly, and options say «مورد» where the prompt says «نوار».
   - L31 distractors such as «⁦۱۸ = ۲۰⁩» compare a different pair of numbers, so they are easy to rule out.

Rows marked OK are construction tasks where the prompt gives the target on purpose (L27, L29 and L30 place-value rows with a sensible scene).

## App code bugs (not fixable in content; for the developer)
All in `app/src/main/java/com/mathmvp/riazi_yar/ui/interactions/InteractionRouter.kt` unless noted.
1. **The balance scale shows the answer.** `BalanceScaleView` prints «کفه چپ (هدف): ${leftTarget}», where `leftTarget = correctAnswer.value`. The status text then shows «(x = y)». Every `balance_scale_equation` question therefore displays its own answer on screen: L28 (15 rows), L38 (15 rows), L39 (2 rows) in this range. The left pan should show the known side of the equation, such as «۷ + □ = ۱۰», or the coins, never the target.
2. **Multiple-choice questions draw no picture.** `VisualMultipleChoiceView` renders only text option buttons; `interaction_payload` (items_count, criteria) is ignored. Content written as "look at / count the picture" cannot work. Either render the payload visual or keep all such prompts text-only (as the patch now does).
3. **"Make one bundle of ten" is not enforced.** `InteractionValidator.validatePlaceValueBlocks` checks only `tens*10 + ones == target`. For L27 «۱۰ تکی را به ۱ بسته ده‌تایی تبدیل کن», 10 single cubes are also accepted, so the bundling concept is not checked. Likewise, 13 ones is accepted for «۱ ده‌تایی و ۳ یکی».
4. **Symmetry grid ignores colour and position.** `GeometryShapeBuilderView` always draws the left cells blue, whatever colour the content names. `validateGeometryBuilder` compares only the number of lit cells, not which cells mirror which, so any cell counts as the "mirror".
5. **Place-value limits.** The tens button stops at 2 and only 3 rods are drawn. This is fine up to 20 but will break any content above 29.
6. **Hints are hidden in deferred mode.** The hint button exists only when `show_immediate_feedback` is true. Every row reviewed uses `mode: DEFERRED`, `show_immediate_feedback: false`, `max_attempts: 1`, so children never see either hint today. The leaking hints are still fixed in case that setting changes.
7. **`items_count` does nothing** for place_value, tally, clock and balance. Values like 11, 13 or 14 (e.g. L28 balance, L36 clock 11/12) have no effect and are confusing data.
