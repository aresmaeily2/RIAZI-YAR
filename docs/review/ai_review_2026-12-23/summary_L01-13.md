# Pedagogical review: Grade-1 lessons L01–L13 (auto_verified = no)

Source: `docs/review/TEACHER_REVIEW_G1.csv` (branch feat/hana-math-v3.0.0). Every question object was read in full from `app/src/main/assets/content_v2/**` (prompt, options, payload, correct_answer, every feedback/hint field). The repo was not modified.

Outputs:
- `findings_L01-13.tsv`: one line per reviewed row
- `patch_L01-13.json`: changes that a script can apply (see the format section below)

## Counts

| Lesson | Reviewed | OK | FIX critical | FIX major | FIX minor |
|---|---|---|---|---|---|
| L01 | 43 | 4 | 4 | 4 | 31 |
| L02 | 43 | 0 | 18 | 25 | 0 |
| L03 | 43 | 0 | 0 | 43 | 0 |
| L04 | 43 | 0 | 0 | 10 | 33 |
| L05 | 43 | 0 | 0 | 43 | 0 |
| L06 | 43 | 2 | 0 | 26 | 15 |
| L07 | 43 | 0 | 0 | 28 | 15 |
| L08 | 43 | 2 | 0 | 28 | 13 |
| L09 | 43 | 0 | 5 | 38 | 0 |
| L10 | 43 | 1 | 0 | 31 | 11 |
| L11 | 0 | – | – | – | – |
| L12 | 21 | 0 | 0 | 21 | 0 |
| L13 | 0 | – | – | – | – |
| **Total** | **451** | **9** | **27** | **297** | **118** |

L11 and L13 have no rows with auto_verified = no. FIX rows total 442.

**Mechanical checks (all passed):**
- Stored answer = recomputed answer, for every row:
  - counts in drag/tally/balance rows
  - 🟢 counts on cards
  - next item in each pattern
  - truth value of every comparison
  - zero rows
  - number bonds to 5
  - larger number on the number line
  - the bigger set in one-to-one matching
- Every math expression in the new values stays wrapped in U+2066…U+2069.
- `{{STUDENT_NAME}}` is kept wherever it appeared.
- After all changes, every prompt in the whole content_v2 is unique. 19 new prompts were reworded only to avoid colliding with a sibling question.

## Critical findings (wrong or ambiguous answer, or answer shown on screen)

1. **L09 IND-02, IND-12, IND-17, IND-27, REM-02:** the distractor «⁦۴ = ۴⁩» is a true statement, so "which relation is correct?" has two correct answers. It is replaced with a false relation.
2. **L01 GUIDED-03, IND-10:** in «گنجشک، کبوتر، پروانه، ماهی», a butterfly is not a bird. "Odd one out" is therefore ambiguous (پروانه or ماهی). The prompt now asks "which one can't fly?".
3. **L01 IND-07, IND-09:** "which pair belongs to «اندازه بزرگ‌تر/کوچک‌تر»" makes no sense for a pair. The stored answer is only unique under "the first item is bigger/smaller than the second", so the prompt now says exactly that. The hint "both objects must have this property" was also wrong.
4. **L02 IND-03, IND-23, REM-03:** the option «تراش داخل کیف» is also outside the pencil case, which makes two correct answers. It is replaced with «مداد سبز».
5. **L02, all 15 `pattern_completer` rows:** `interaction_payload.criteria` holds the answer itself (e.g. «چراغ سقفی», «سمت راست بشقاب»). PatternCompleterView prints criteria in the «الگو:» card above the options, so **the answer appears on screen**. criteria is replaced with a neutral list of the scene's objects. See app bug #1.

## Patterns found (major/minor)

- **Hints that give away the answer (major):** this affects almost every templated row.
  - L02: «…؛ پاسخ «X» است»
  - L03/L05: «نوبت به «X» می‌رسد»
  - L04: «ردیف ۲تایی … بیشتر دارد»
  - L06–L10 cards: «مجموع مهره‌ها برابر N است»
  - tally rows: «… و N خط تکی»
  - L09: «رابطه درست … عبارت ⁦…⁩ است» and «مهره را روی عدد N ببر»
  - L10 zero rows: «یعنی عدد ۰»
  - L12: «مقدار N را در کفه راست قرار بده»
  - L01 odd-one-out rows: the hint names the answer.

  All are replaced with process hints that leave the answer out.
- **Left/right contradicts the RTL text (major):**
  - L03/L05 say «ردیفِ از چپ به راستِ «…»» and «از چپ به راست بخوان». In the RTL text the sequence actually starts on the right and «؟» sits on the left.
  - L02 emoji rows such as «🍎 در چپ — ⭐ در وسط — 📘 در راست» render reversed: the item labelled "left" appears on the right of the screen.
  - The count hint «از چپ به راست بشمار» has the same problem.
- **Ungrammatical or odd Persian:**
  - «در تصویرِ در ویترین … که X نشان می‌دهد»
  - «ترازوی آموزشی کفه چپ را با … نشان می‌دهد؛ … برای تعادل با سارا»
  - «برای تکمیل سبدِ گروهِ «۴ تاییِ مرتب» همراه با رها»
  - «تعداد ۴ عدد … را با چوب‌خط استاندارد نمایش بده»
  - «۰ دفترچه … دارد»
  - «۱ صدف … همه آن‌ها» and the plural «آن‌ها» for a single item
  - jargon: «تناظر یک‌به‌یک», «مجموع», «واحد», «استاندارد»
  - empty filler openings: «هانا کنارت نشسته است؛», «اول صورت مسئله را کامل بخوان؛», «آرام بخوان و پاسخ بده؛»
  - the meaningless «(فرفره)» in L09 number-line rows
- **Place or object mismatches:**
  - birds and fish «در قفسه کتابخانه»
  - «۴ گنجشک در سینی میوه»
  - shapes «در سبد پیک‌نیک»
  - sparrows, dragonflies and butterflies in a basket, on a scale, or in a bowl
  - leaves and butterflies «در ویترین اسباب‌بازی»

  New prompts drop the random place. Where the living object stays, the issue column says to swap it in the data.
- **Grade fit:**
  - Distractors «۶/۷ مهره» and «⁦۲ = ۶⁩ / ۵ = ۶⁩» are outside 1–5 in chapter 2.
  - «۰ مهره» appears in L06/L08, before zero is taught in L10.
  - The L07 tally hints talk about «بسته ۵تایی» and «۰ بسته» before those are taught.

  These options are replaced with numbers inside the range. Also, L01–L04 use the written numerals ۳–۵ before numbers are introduced (L06–L08). That is noted only, because changing it would mean redesigning the questions.
- **Lesson fit (noted, needs new content, not fixed by patch):**
  - L05 «نظم و ترتیب» is a copy of L03's patterns with only the names changed.
  - L08 «عدد ۵ و دسته‌های پنج‌تایی» mostly drills 1–4.
  - L10 «صفر» has only 9 of 43 rows about zero; the rest repeat L06–L08 counting.
  - Within L06, many questions are the same question with a different place (same name + same count), which is how the uniqueness collisions arose.
  - L09-IND-23 and L08-ASM-05 are labelled challenge but ask for ⁦۱ = ۱⁩ and counting 1.
- **L01 drag rows:** the payload never marks which items are «هم‌رنگ/هم‌شکل», and the answer is judged only by count. The classification criterion is therefore untestable (see app bug #2).

## App code bugs (separate from content)

1. **`InteractionRouter.kt`, PatternCompleterView (critical):** it always renders `payload.criteria` as «الگو: …». For any non-sequence pattern_completer question (L02 spatial, and any criteria equal to the answer) this shows the answer. Show criteria only for real sequence patterns, or add a dedicated `display_sequence` field.
2. **DragAndDropCountView (major):**
   - Every item is drawn as `ic_apple_counter` with the content description «سیب شمارشی», whatever the prompt object is (گلبرگ, گنجشک, مداد…).
   - The criterion (color/shape/size) is never drawn or checked, so L01 "classification" is only counting.
   - Only 6 items are shown at most (`coerceIn(0,6)`).
3. **BalanceScaleView (critical for L12, also L09):**
   - The header prints «کفه چپ (هدف): {correct answer}». The answer is visible before the child acts.
   - For L12 number bonds (⁦۲ + □ = ۵⁩) the left pan shows the missing addend (3), not 5. The model contradicts the equation: there is no representation of «۲ + □» against 5.
   - The status line («کفه چپ سنگین‌تر است…») also guides the child to the answer.
4. **NumberLineJumpView (minor/major for grade 1):**
   - The axis is 0–20 with unlabeled ticks; L09 only needs 0–5.
   - The live label «موقعیت مهره …: N» effectively tells the child where they are.
5. **TallyMarkBuilderView (minor):**
   - The «+ بسته ۵تایی» button is always available, even in L07 before five-bundles are taught.
   - Pressing it adds 5 at once, so the child never draws the 5th diagonal stroke.
   - The header shows «مجموع» (jargon) and the running total.
6. **Hints (major for assessments):** the hint button and panel appear only when `showImmediateFeedback` is true.
   - `hint_on_first_error_fa` is shown on request, not on first error.
   - Assessments (DEFERRED, max_attempts=1) never show hints, yet still have `reveal_solution_after_attempt: 3` (> max_attempts).
7. **`PersianMathFormatter.mathSpanRegex` (minor):** it treats «،» as an operator, so a Persian sentence like «۲، ۳ …» or a list of numbers inside a sentence gets LRI-wrapped as if it were an equation. It also strips every existing LRI/PDI and re-derives the spans, so the content's manual isolation is not actually honoured.
8. **`personalize` (minor):** the default name «هانا» replaces `{{STUDENT_NAME}}`, which produces sentences like «هانا … نشان می‌دهد» together with Hana the mascot's own lines («من هانا هستم»). This is confusing when no profile name is set.

## Format notes for applying fixes

- **TSV `field` / `new_value`:**
  - A single field `prompt_fa` → `new_value` is the plain string.
  - A single field `options` → compact JSON array.
  - Anything else, including `hint` alone or several fields joined with `+` (e.g. `prompt_fa+hint+options+payload`) → a compact JSON object keyed by the exact JSON keys (`prompt_fa`, `options`, `hint_on_first_error_fa`, `scaffolded_hint_fa`, `interaction_payload`).
  - Correct answers (option ids/values) were never changed. Where an option was replaced, the correct option keeps its id and value.
- **`patch_L01-13.json`:** `{question_id: [{file, json_path, old, new}, …]}`.
  - 442 questions, 1,679 field changes.
  - Each question is patched in **every** file where it occurs: 307 questions are duplicated in `lessons/*_independent_30q.json` and `lessons/*_lesson.json`.
  - `json_path` looks like `questions[3].feedback_policy.scaffolded_hint_fa`.
  - Every `old` value was checked against the current files.
  - `success_message_fa` and `post_submit_feedback_fa` were left unchanged; they only show after answering and stay consistent with the new values.
