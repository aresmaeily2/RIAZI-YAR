package com.mathmvp.riazi_yar

import com.mathmvp.riazi_yar.content.AssessmentBank
import com.mathmvp.riazi_yar.content.ContentManifest
import com.mathmvp.riazi_yar.content.FeedbackPolicy
import com.mathmvp.riazi_yar.content.InteractionPayload
import com.mathmvp.riazi_yar.content.LessonContentV2
import com.mathmvp.riazi_yar.content.PracticeQuestion
import com.mathmvp.riazi_yar.content.RemedialBank
import com.mathmvp.riazi_yar.core.PersianMathFormatter
import com.mathmvp.riazi_yar.core.StudentNames
import com.mathmvp.riazi_yar.data.DEFAULT_PROFILE_ID
import com.mathmvp.riazi_yar.ui.interactions.HintPolicy
import com.mathmvp.riazi_yar.ui.interactions.InteractionValidator
import com.mathmvp.riazi_yar.ui.interactions.PayloadInterpreter
import com.mathmvp.riazi_yar.ui.interactions.PayloadInterpreter.QuestionVisual
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Regression tests for the app bugs found in the Grade-1 content review. */
class ReviewBugFixesTest {

    private val json = Json { ignoreUnknownKeys = true }
    private val lri = '\u2066'
    private val pdi = '\u2069'

    private fun payload(target: Int, items: Int, criteria: String) =
        InteractionPayload(targetValue = target, itemsCount = items, criteria = criteria)

    // ---------------------------------------------------------------- 1. balance scale

    @Test
    fun balance_showsKnownTermsOnly_neverTheAnswerAsTarget() {
        // «۷ + □ = ۱۰», answer 3: left pan 10, right pan already holds 7, child adds 3.
        val s = PayloadInterpreter.balanceSetup(
            payload(3, 10, "${lri}۷ + ۳ = ۱۰${pdi}"),
            "{{STUDENT_NAME}} ۷ دفترچه دارد و می‌خواهد ۱۰ تا داشته باشد (${lri}۷ + □ = ۱۰${pdi}). عدد جای خالی را در کفهٔ راست ترازو بگذار.",
            3
        )
        assertEquals("10", s.leftLabel)
        assertEquals(10, s.leftValue)
        assertEquals("7", s.rightKnownLabel)
        assertEquals(7, s.rightKnownValue)
        assertEquals(3, s.answer)
        assertTrue(InteractionValidator.validateBalanceScale(3, s.answer).isCorrect)

        // Answer is the result: left pan shows the expression, not its value.
        val r = PayloadInterpreter.balanceSetup(
            payload(8, 20, "${lri}۷ + ۳ = ۱۰ ، ۱۰ − ۲ = ۸${pdi}"),
            "مقدار عبارت ${lri}۷ + ۳ − ۲ = ؟${pdi} را در کفه راست ترازو بساز.",
            8
        )
        assertEquals("7 + 3 − 2", r.leftLabel)
        assertEquals(8, r.leftValue)
        assertNull(r.rightKnownLabel)

        // A known equation earlier in the prompt is skipped in favour of the one with ؟.
        val z = PayloadInterpreter.balanceSetup(
            payload(0, 6, "${lri}۴ − ۴ = ۰${pdi}"),
            "رابطه ${lri}۰ + ۴ = ۴${pdi} برقرار است؛ پس حاصل ${lri}۴ − ۴ = ؟${pdi} را در کفه راست ترازو نشان بده.",
            0
        )
        assertEquals("4 − 4", z.leftLabel)

        // «تعادل ۳»: the left pan holds the given 3 items.
        val t = PayloadInterpreter.balanceSetup(payload(3, 6, "تعادل ۳"), "در کفه چپ ترازو ۳ مدادشمعی هست.", 3)
        assertEquals("3", t.leftLabel)
    }

    @Test
    fun balance_itemsCountLimitsWeights() {
        val s = PayloadInterpreter.balanceSetup(payload(3, 6, "تعادل ۳"), "", 3)
        assertEquals(6, s.maxAdd)
        val tooSmall = PayloadInterpreter.balanceSetup(payload(9, 2, "تعادل ۹"), "", 9)
        assertEquals("max weight is never below the answer", 9, tooSmall.maxAdd)
    }

    // ---------------------------------------------------------------- 2. visual multiple choice

    @Test
    fun visualMultipleChoice_rendersPayloadStimulus() {
        val card = PayloadInterpreter.multipleChoiceVisual(
            payload(7, 9, "نمایش تصویری عدد ۷"),
            "روی کارتِ بهار این مهره‌ها را می‌بینی: «🟢🟢🟢🟢🟢 🔵🔵». روی هم چند مهره است؟", 7
        ) as QuestionVisual.Counters
        assertEquals(listOf(5, 2), card.groups.map { it.count })

        val add = PayloadInterpreter.multipleChoiceVisual(
            payload(4, 6, "${lri}۰ + ۴ = ۴${pdi}"),
            "۰ مدادشمعی در ظرف اول و ۴ مدادشمعی در ظرف دوم است؛ حاصل ${lri}۰ + ۴ = ؟${pdi} چند مدادشمعی است؟", 4
        ) as QuestionVisual.Counters
        assertEquals(listOf(0, 4), add.groups.map { it.count })
        assertEquals("🖍️", add.groups.first().emoji)

        val sub = PayloadInterpreter.multipleChoiceVisual(
            payload(4, 10, "${lri}۷ − ۳ = ۴${pdi}"),
            "ترانه از ۷ مدادشمعی، تعداد ۳ تا برداشت (${lri}۷ − ۳ = ؟${pdi})؛ اکنون چند مدادشمعی وجود دارد؟", 4
        ) as QuestionVisual.Counters
        assertEquals(7, sub.groups.single().count)
        assertEquals(3, sub.groups.single().crossedOut)

        // Missing addend to ten, no equation in the prompt: ten frame with the known part filled.
        val frame = PayloadInterpreter.multipleChoiceVisual(
            payload(4, 10, "${lri}۶ + ۴ = ۱۰${pdi}"),
            "در جعبهٔ ده‌تاییِ ترانه، ۶ مدادشمعی هست. چند مدادشمعی دیگر لازم است تا جعبه پر شود؟", 4
        ) as QuestionVisual.TenFrame
        assertEquals(6, frame.filled)
        assertEquals(10, frame.total)

        assertEquals(
            QuestionVisual.Clock(6),
            PayloadInterpreter.multipleChoiceVisual(payload(6, 12, "ساعت ۶ تمام"), "ساعت چند است؟", 6)
        )
        assertEquals(
            QuestionVisual.Shape(PayloadInterpreter.ShapeKind.TRIANGLE),
            PayloadInterpreter.multipleChoiceVisual(payload(3, 6, "مثلث:3"), "این شکل چند گوشه دارد؟", 3)
        )
        val seq = PayloadInterpreter.multipleChoiceVisual(payload(1, 6, "⭐ 🌙 ⭐ 🌙 ⭐ ؟"), "", 1) as QuestionVisual.Sequence
        assertEquals("؟", seq.tokens.last())
        val sizes = PayloadInterpreter.multipleChoiceVisual(payload(1, 6, "کوچک، متوسط، بزرگ، کوچک، متوسط، ؟"), "", 1)
        assertEquals(QuestionVisual.SizeSequence(listOf(1, 2, 3, 1, 2, null)), sizes)

        // Comparisons: two groups to pair, the relation symbol itself is not drawn.
        val cmp = PayloadInterpreter.multipleChoiceVisual(payload(1, 5, "${lri}۳ < ۴${pdi}"), "۳ توپ کوچک را با ۴ توپ کوچک مقایسه می‌کند", 1) as QuestionVisual.Counters
        assertEquals(listOf(3, 4), cmp.groups.map { it.count })

        // Purely verbal questions get no picture; content can also switch it off.
        assertNull(PayloadInterpreter.multipleChoiceVisual(payload(1, 4, "تشخیص تقارن محوری"), "کدام تصویر متقارن است؟", 1))
        assertNull(PayloadInterpreter.multipleChoiceVisual(payload(1, 6, "رنگ آبی"), "کدام دو تا آبی هستند؟", 1))
        assertNull(
            PayloadInterpreter.multipleChoiceVisual(
                InteractionPayload(targetValue = 6, itemsCount = 12, criteria = "ساعت ۶ تمام", visualType = "none"), "", 6
            )
        )
    }

    // ---------------------------------------------------------------- 3 & 14. drag and drop

    @Test
    fun dragAndDrop_usesPromptObjectNotApples() {
        assertEquals("برگ سبز", PayloadInterpreter.objectNameFromPrompt("نیلوفر می‌خواهد در ویترین دقیقاً ۲ عدد برگ سبز بشمارد؛ آن‌ها را داخل سبد قرار بده."))
        assertEquals("سیب سرخ", PayloadInterpreter.objectNameFromPrompt("به پارسا کمک کن: ۴ تا سیب سرخ هم‌رنگ پیدا کن و در سبد بگذار."))
        assertEquals("کتاب داستان", PayloadInterpreter.objectNameFromPrompt("به آرش کمک کن: ۱ کتاب داستان بردار و در سبد بگذار."))
        assertEquals("سنجاقک", PayloadInterpreter.objectNameFromPrompt("مینا کنار تخته کلاس ابتدا ۵ سنجاقک داشت و ۰ سنجاقک دیگر گرفت"))
        assertEquals("گلبرگ", PayloadInterpreter.objectNameFromPrompt("به رها کمک کن: ۴ تا گلبرگ را یکی‌یکی و مرتب در سبد بچین."))

        assertEquals("پروانه آبی", PayloadInterpreter.objectNameFromPrompt("سارا ۴ پروانهٔ آبی برای کاردستی جمع کرد."))
        assertEquals("🦋", PayloadInterpreter.emojiFor("پروانهٔ آبی"))
        assertEquals("🍃", PayloadInterpreter.emojiFor("برگ سبز"))
        assertEquals("🌸", PayloadInterpreter.emojiFor("گلبرگ"))
        assertEquals("🍐", PayloadInterpreter.emojiFor("گلابی"))
        assertNull("unknown objects fall back to a labelled generic counter", PayloadInterpreter.emojiFor("فرفره رنگی"))

        val s = PayloadInterpreter.dragSetup(payload(3, 6, "شمارش ۳"), "۳ تا دفترچه بشمار و در سبد بگذار.", 3, "Q1")
        assertEquals("دفترچه", s.objectName)
        assertEquals("📒", s.emoji)
        assertEquals("items_count is the pool size", 6, s.pool.size)
        assertNull(s.attribute)
        assertTrue(s.pool.all { it.matches })

        val override = PayloadInterpreter.dragSetup(
            InteractionPayload(targetValue = 2, itemsCount = 5, criteria = "شمارش ۲", objectFa = "فرفره", objectEmoji = "🌀"),
            "۲ عدد چیز بشمار", 2, "Q2"
        )
        assertEquals("🌀", override.emoji)
        assertEquals("فرفره", override.objectName)
    }

    @Test
    fun dragAndDrop_criterionIsDrawnAndChecked() {
        val color = PayloadInterpreter.dragSetup(payload(4, 7, "دسته ۴تایی هم\u200cرنگ"), "۴ تا سیب سرخ هم‌رنگ پیدا کن و در سبد بگذار.", 4, "L01-ASM-02")
        assertEquals(PayloadInterpreter.SortAttribute.COLOR, color.attribute)
        assertEquals("سرخ", color.targetColor.nameFa)
        assertEquals(4, color.pool.count { it.matches })
        assertEquals(3, color.pool.count { !it.matches })

        val size = PayloadInterpreter.dragSetup(payload(2, 2, "دسته ۲تایی هم\u200cاندازه"), "۲ تا توت‌فرنگی هم‌اندازه پیدا کن", 2, "x")
        assertEquals(PayloadInterpreter.SortAttribute.SIZE, size.attribute)
        assertTrue("a sorting task always has something to leave out", size.pool.count { !it.matches } >= 2)

        assertEquals(
            PayloadInterpreter.SortAttribute.SHAPE,
            PayloadInterpreter.sortAttribute(payload(4, 7, "دسته ۴تایی هم\u200cشکل"), "")
        )
        assertNull(PayloadInterpreter.sortAttribute(payload(4, 7, "دسته ۴تایی مرتب"), "۴ تا گلبرگ را مرتب بچین"))

        assertTrue(InteractionValidator.validateDragSort(4, 0, 4).isCorrect)
        assertEquals("CRITERION_MISMATCH", InteractionValidator.validateDragSort(4, 1, 4).misconceptionCode)
        assertEquals("UNDERCOUNT_BY_ONE", InteractionValidator.validateDragSort(3, 0, 4).misconceptionCode)
    }

    // ---------------------------------------------------------------- 4. symmetry

    @Test
    fun symmetry_requiresExactMirror_andUsesPayloadColour() {
        val s = PayloadInterpreter.symmetrySetup(
            payload(3, 5, "تقارن:3"),
            "سمت چپ خط تقارن ۳ خانه نارنجی رنگ شده است؛ قرینه آن را روشن کن.", 3, "G1-L25-IND-29"
        )
        assertEquals(3, s.litCount)
        assertEquals("نارنجی", s.color.nameFa)
        assertTrue(InteractionValidator.validateSymmetryMirror(s.leftMask, s.leftMask).isCorrect)

        // Same number of lit cells but not mirrored: rejected (old code only counted bits).
        val wrong = (0 until s.cellsPerSide).map { 1 shl it }.filter { it and s.leftMask == 0 }.take(3).fold(0) { a, b -> a or b }
        assertEquals(3, Integer.bitCount(wrong))
        val out = InteractionValidator.validateSymmetryMirror(s.leftMask, wrong)
        assertFalse(out.isCorrect)
        assertEquals("SYMMETRY_REVERSAL", out.misconceptionCode)

        // «خط قرمز» names the axis, not the cells.
        val axisRed = PayloadInterpreter.symmetrySetup(
            payload(3, 5, "تقارن:3"),
            "کیان روی کاغذ شطرنجی سمت چپ خط قرمز ۳ خانه را رنگ کرده است. در سمت راست، خانه‌های روبه‌رویشان را روشن کن.", 3, "q2"
        )
        assertEquals(PayloadInterpreter.defaultColor, axisRed.color)
        assertEquals(
            "آبی",
            PayloadInterpreter.cellColorFromPrompt("سمت چپ خط تقارن ۱ خانه آبی رنگ شده است.")?.nameFa
        )

        val fixed = PayloadInterpreter.symmetrySetup(
            InteractionPayload(targetValue = 2, itemsCount = 4, criteria = "تقارن:2", leftCells = listOf(0, 3), color = "سبز"), "", 2, "q"
        )
        assertEquals(0b1001, fixed.leftMask)
        assertEquals("سبز", fixed.color.nameFa)
        assertEquals("items_count sets the rows", 4, fixed.rows)
    }

    // ---------------------------------------------------------------- 5. place value

    @Test
    fun placeValue_bundleRequiredWhenAsked_andTensUpToNine() {
        val bundleTask = PayloadInterpreter.placeValueSetup(
            payload(10, 12, "۱ بسته ده\u200cتایی = ۱۰ یکی"),
            "۱۰ دفترچه روی میزش گذاشته است؛ آن‌ها را روی ابزار ارزش مکانی به ۱ بسته ده‌تایی (۱۰) تبدیل کن.", 10
        )
        assertTrue(bundleTask.requireBundle)
        assertEquals(9, bundleTask.maxTens)
        assertEquals("items_count is the cube supply", 12, bundleTask.maxOnes)
        assertEquals("UNBUNDLED_TEN", InteractionValidator.validatePlaceValueBlocks(0, 10, 10, requireBundle = true).misconceptionCode)
        assertTrue(InteractionValidator.validatePlaceValueBlocks(1, 0, 10, requireBundle = true).isCorrect)
        assertTrue(InteractionValidator.validatePlaceValueBlocks(9, 9, 99, requireBundle = true).isCorrect)

        val looseTask = PayloadInterpreter.placeValueSetup(
            payload(10, 15, "۱۰ پاک\u200cکن هم\u200cاندازه"),
            "بدون فاصله ۱۰ پاک‌کن شد. همین تعداد مکعب یکی روی ابزار بچین.", 10
        )
        assertFalse(looseTask.requireBundle)
        assertTrue(InteractionValidator.validatePlaceValueBlocks(0, 10, 10, looseTask.requireBundle).isCorrect)

        val explicit = PayloadInterpreter.placeValueSetup(
            InteractionPayload(targetValue = 45, itemsCount = 9, criteria = "", requireBundle = true), "", 45
        )
        assertTrue(explicit.requireBundle)
        assertTrue(explicit.maxTotal >= 99)
    }

    // ---------------------------------------------------------------- 6 & 11. hints

    @Test
    fun hints_availableInDeferredMode_andRevealClampedToAttempts() {
        val assessment = FeedbackPolicy(
            mode = "DEFERRED", showImmediateFeedback = false, maxAttempts = 1, revealSolutionAfterAttempt = 3,
            hintOnFirstErrorFa = "اول بشمار.", scaffoldedHintFa = "دوباره یکی‌یکی بشمار."
        )
        assertTrue(HintPolicy.isHintButtonVisible(assessment))
        assertEquals(2, HintPolicy.availableLevels(assessment))
        assertEquals(1, HintPolicy.effectiveRevealAfterAttempt(assessment))
        assertEquals("اول بشمار.", HintPolicy.hintText(assessment, 1))

        val onlySecond = FeedbackPolicy(hintOnFirstErrorFa = "", scaffoldedHintFa = "فقط این.")
        assertEquals(1, HintPolicy.availableLevels(onlySecond))
        assertEquals("فقط این.", HintPolicy.hintText(onlySecond, 1))
        assertFalse(HintPolicy.isHintButtonVisible(FeedbackPolicy(hintOnFirstErrorFa = "", scaffoldedHintFa = "")))

        val parsed = json.decodeFromString<FeedbackPolicy>("""{"mode":"DEFERRED","max_attempts":1,"reveal_solution_after_attempt":3}""")
        assertEquals(3, parsed.revealSolutionAfterAttempt)
        assertEquals(1, HintPolicy.effectiveRevealAfterAttempt(parsed))
    }

    // ---------------------------------------------------------------- 7. items_count

    @Test
    fun itemsCount_isHonouredByTallyClockNumberLine() {
        assertEquals(10, PayloadInterpreter.tallyMaxStrokes(payload(8, 10, "چوب\u200cخط عدد ۸"), 8))
        assertEquals((1..12).toList(), PayloadInterpreter.clockNumerals(payload(9, 12, "ساعت ۹:۰۰")))
        assertEquals(listOf(12, 3, 6, 9), PayloadInterpreter.clockNumerals(payload(9, 4, "ساعت ۹:۰۰")))
        assertEquals(0..7, PayloadInterpreter.numberLineRange(payload(5, 7, "بزرگ\u200cتر بین ۲ و ۵"), "", 5))
    }

    // ---------------------------------------------------------------- 9. number line

    @Test
    fun numberLine_usesPayloadRange() {
        assertEquals(0..20, PayloadInterpreter.numberLineRange(payload(14, 20, "${lri}۱۰ + ۴ = ۱۴${pdi}"), "", 14))
        assertEquals(
            0..11,
            PayloadInterpreter.numberLineRange(payload(9, 11, "${lri}۶ + ۳ = ۹${pdi}"), "عدد پایانی را روی محور اعداد تا ۹ مشخص کن.", 9)
        )
        assertEquals(
            5..15,
            PayloadInterpreter.numberLineRange(InteractionPayload(targetValue = 9, itemsCount = 6, criteria = "", minValue = 5, maxValue = 15), "", 9)
        )
        // The range always contains the answer and every number of the equation.
        assertEquals(0..16, PayloadInterpreter.numberLineRange(payload(9, 6, "${lri}۱۶ − ۷ = ۹${pdi}"), "", 9))
    }

    // ---------------------------------------------------------------- 10. tally bundles

    @Test
    fun tally_bundleButtonOnlyWhenBundlesAreTaught() {
        assertFalse(PayloadInterpreter.tallyAllowsBundles(payload(4, 6, "چوب\u200cخط عدد ۴"), "سارا ۴ سنجاقک شمرده است. برای هر کدام یک چوب‌خط بکش.", 4))
        assertFalse(PayloadInterpreter.tallyAllowsBundles(payload(5, 7, "چوب\u200cخط عدد ۵"), "برای هر کدام یک چوب‌خط بکش.", 5))
        assertTrue(PayloadInterpreter.tallyAllowsBundles(payload(7, 9, "چوب\u200cخط عدد ۷"), "با چوب‌خط، عدد ۷ را نشان بده.", 7))
        assertTrue(PayloadInterpreter.tallyAllowsBundles(payload(10, 12, "${lri}۵ + ۵ = ۱۰${pdi}"), "عدد ۱۰ را با دو دسته چوب‌خط ۵تایی نشان بده.", 10))
        assertFalse(PayloadInterpreter.tallyAllowsBundles(InteractionPayload(targetValue = 8, itemsCount = 10, allowBundles = false), "", 8))

        assertTrue("five singles are right before bundles are taught", InteractionValidator.validateTallyMarks(0, 5, 5, bundlesAllowed = false).isCorrect)
        assertEquals("UNBUNDLED_FIVE", InteractionValidator.validateTallyMarks(0, 7, 7, bundlesAllowed = true).misconceptionCode)
    }

    // ---------------------------------------------------------------- 12 & 13. formatter, name

    @Test
    fun formatter_keepsExistingIsolates_andDoesNotTreatPersianCommaAsOperator() {
        val sentence = PersianMathFormatter.formatForUi("عددهای ۲، ۳ و ۴ را بشمار.")
        assertFalse("«،» in prose must not be isolated", sentence.contains(lri))

        val isolated = "دنباله ${lri}۵ ، ۱۰ ، ۱۵ ، ؟${pdi} را کامل کن."
        // 12-25: a letter-free LTR isolate holding «؟» goes under one LRO…PDF so Android draws it as one run (see QuestionMarkBidiTest).
        assertEquals(isolated.replace("${lri}۵", "${lri}\u202D۵").replace("؟${pdi}", "؟\u202C${pdi}"), PersianMathFormatter.formatForUi(isolated))
        assertEquals(1, PersianMathFormatter.formatForUi(isolated).count { it == lri })

        val mixed = PersianMathFormatter.formatForUi("حاصل ${lri}۷ + □ = ۱۰${pdi} و 3 + 4 = 7")
        assertTrue(mixed.contains("${lri}۷ + □ = ۱۰${pdi}"))
        assertTrue(mixed.contains("${lri}۳ + ۴ = ۷${pdi}"))
        assertEquals(2, mixed.count { it == lri })
        assertEquals(2, mixed.count { it == pdi })

        assertEquals("${lri}۷ + ۳ = ۱۰${pdi}", PersianMathFormatter.formatEquationLtr("${lri}۷ + ۳ = ۱۰${pdi}"))
        assertEquals(
            "پنج ، ده ، پانزده ، چند را بگو.",
            PersianMathFormatter.toSpokenPersian("${lri}۵ ، ۱۰ ، ۱۵ ، ؟${pdi} را بگو.")
        )
    }

    @Test
    fun studentName_neutralWordInsteadOfMascotName() {
        assertEquals("آفرین دوست من! دوباره بشمار.", PersianMathFormatter.personalize("آفرین {{STUDENT_NAME}} جان! دوباره بشمار.", ""))
        assertEquals("دوست من ۳ دفترچه دارد.", PersianMathFormatter.personalize("{{STUDENT_NAME}} ۳ دفترچه دارد."))
        assertEquals("آفرین علی جان!", PersianMathFormatter.personalize("آفرین {{STUDENT_NAME}} جان!", "علی"))
        assertFalse(PersianMathFormatter.formatForUi("سلام {{STUDENT_NAME}}").contains("هانا"))

        assertEquals(StudentNames.NEUTRAL, StudentNames.display("", "p1"))
        assertEquals("legacy placeholder in the default profile", StudentNames.NEUTRAL, StudentNames.display("هانا", DEFAULT_PROFILE_ID))
        assertEquals("a real child called Hana on another profile keeps her name", "هانا", StudentNames.display("هانا", "profile_2"))
        assertEquals("دوست من", StudentNames.withHonorific(StudentNames.NEUTRAL, "جان"))
        assertEquals("سارا جان", StudentNames.withHonorific("سارا", "جان"))
    }

    // ---------------------------------------------------------------- payload model

    @Test
    fun payload_optionalOverridesDeserialize() {
        val p = json.decodeFromString<InteractionPayload>(
            """{"target_value":3,"items_count":5,"criteria":"تقارن:3","color":"زرد","left_cells":[1,2,4],
               "object_fa":"برگ","object_emoji":"🍃","min_value":0,"max_value":9,"allow_bundles":false,
               "require_bundle":true,"visual_type":"none"}"""
        )
        assertEquals("زرد", p.color)
        assertEquals(listOf(1, 2, 4), p.leftCells)
        assertEquals(9, p.maxValue)
        assertEquals(false, p.allowBundles)
        assertEquals(true, p.requireBundle)
        val legacy = json.decodeFromString<InteractionPayload>("""{"target_value":3,"items_count":5,"criteria":"x"}""")
        assertNull(legacy.color)
        assertNull(legacy.leftCells)
    }

    // ---------------------------------------------------------------- sweep over real content

    private fun allQuestions(): List<PracticeQuestion> {
        val dir = listOf(File("src/main/assets/content_v2"), File("app/src/main/assets/content_v2")).first { it.exists() }
        val manifest = json.decodeFromString<ContentManifest>(File(dir, "CONTENT_MANIFEST.json").readText())
        return manifest.lessons.flatMap { e ->
            val lesson = json.decodeFromString<LessonContentV2>(File(dir, "lessons/${e.lessonId}_lesson.json").readText())
            val rem = json.decodeFromString<RemedialBank>(File(dir, lesson.remedialQuestionsRef).readText())
            val asm = json.decodeFromString<AssessmentBank>(File(dir, lesson.assessmentQuestionsRef).readText())
            lesson.guidedActivities + lesson.independentPracticeQuestions + rem.questions.map { it.toPracticeQuestion() } + asm.questions
        }
    }

    private val numberToken = Regex("[0-9]+")

    @Test
    fun contentSweep_balanceNeverPrintsAnUngivenAnswer_andWidgetsAreSolvable() {
        val qs = allQuestions()
        assertTrue(qs.isNotEmpty())
        for (q in qs) {
            val answer = q.correctAnswer.value ?: q.payload.targetValue
            val promptNumbers = numberToken.findAll(PayloadInterpreter.plain(q.promptFa)).map { it.value.toInt() }.toSet()
            when (q.interactionType) {
                "balance_scale_equation" -> {
                    val s = PayloadInterpreter.balanceSetup(q.payload, q.promptFa, answer)
                    val shown = listOfNotNull(s.leftLabel, s.rightKnownLabel)
                        .flatMap { l -> numberToken.findAll(l).map { it.value.toInt() }.toList() }
                    if (answer !in promptNumbers) {
                        assertFalse("${q.questionId}: balance shows answer $answer that the prompt does not give ($shown)", answer in shown)
                    }
                    assertTrue("${q.questionId}: answer must be placeable", s.maxAdd >= s.answer)
                    assertEquals("${q.questionId}: pans balance at the answer", s.leftValue, s.rightKnownValue + s.answer)
                }
                "number_line_jump" -> {
                    val r = PayloadInterpreter.numberLineRange(q.payload, q.promptFa, answer)
                    assertTrue("${q.questionId}: answer $answer outside $r", answer in r)
                }
                "place_value_blocks" -> {
                    val s = PayloadInterpreter.placeValueSetup(q.payload, q.promptFa, answer)
                    val tens = if (s.requireBundle) answer / 10 else 0
                    val ones = answer - tens * 10
                    assertTrue("${q.questionId}: cannot build $answer", tens <= s.maxTens && ones <= s.maxOnes)
                    assertTrue(InteractionValidator.validatePlaceValueBlocks(answer / 10, answer % 10, answer, s.requireBundle).isCorrect)
                }
                "tally_mark_builder" ->
                    assertTrue("${q.questionId}", PayloadInterpreter.tallyMaxStrokes(q.payload, answer) >= answer)
                "drag_and_drop_count" -> {
                    val s = PayloadInterpreter.dragSetup(q.payload, q.promptFa, answer, q.questionId)
                    assertTrue("${q.questionId}: not enough matching objects", s.pool.count { it.matches } >= answer)
                }
                "geometry_shape_builder" -> if (q.payload.criteria.startsWith("تقارن")) {
                    val s = PayloadInterpreter.symmetrySetup(q.payload, q.promptFa, answer, q.questionId)
                    assertEquals("${q.questionId}", answer, s.litCount)
                }
            }
        }
    }

    @Test
    fun contentSweep_multipleChoicePicturesExistForCountableItems() {
        val mc = allQuestions().filter { it.interactionType == "visual_multiple_choice" }
        val withVisual = mc.count { q ->
            PayloadInterpreter.multipleChoiceVisual(q.payload, q.promptFa, q.correctAnswer.value ?: q.payload.targetValue) != null
        }
        // Every picture-card item («نمایش تصویری عدد») must draw its counters.
        mc.filter { it.payload.criteria.startsWith("نمایش تصویری عدد") }.forEach { q ->
            assertNotNull(q.questionId, PayloadInterpreter.multipleChoiceVisual(q.payload, q.promptFa, q.correctAnswer.value ?: 0))
        }
        assertTrue("expected most MC items to draw a picture, got $withVisual of ${mc.size}", withVisual * 2 > mc.size)
    }
}
