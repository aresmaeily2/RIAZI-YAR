package com.mathmvp.riazi_yar.ui.interactions

import com.mathmvp.riazi_yar.content.FeedbackPolicy
import com.mathmvp.riazi_yar.content.InteractionPayload
import com.mathmvp.riazi_yar.core.PersianUtils.toAsciiDigits
import kotlin.random.Random

/**
 * Pure (Compose-free) reading of a question's interaction_payload, criteria and prompt.
 *
 * Content files only carry target_value, items_count and criteria for most questions, so the
 * interaction widgets derive what to draw from those plus the prompt text. Optional payload
 * fields (object_fa, object_emoji, color, min_value, max_value, allow_bundles, require_bundle,
 * left_cells, visual_type) override the derived values when content provides them.
 *
 * Rule for every function here: derive only what the child is GIVEN (known terms, the
 * stimulus), never the value the child has to produce.
 */
object PayloadInterpreter {

    private val isolateMarks = Regex("[\u2066\u2067\u2068\u2069\u200e\u200f]")

    /** Removes bidi isolate marks and converts Persian/Arabic digits to ASCII. */
    fun plain(text: String): String = isolateMarks.replace(text, "").toAsciiDigits()

    private fun normalizeHam(text: String): String =
        text.replace("هم\u200c", "هم").replace("هم ", "هم")

    // ------------------------------------------------------------------ equations

    /** An equation such as «۷ + □ = ۱۰»; a null term is the unknown (؟ or □). */
    data class ParsedEquation(
        val operands: List<Int?>,
        /** "+" or "−", one per gap between operands. */
        val operators: List<String>,
        val result: Int?
    ) {
        val unknownIsResult: Boolean get() = result == null && operands.none { it == null }
        val unknownOperandIndex: Int get() = operands.indexOfFirst { it == null }
        val allAddition: Boolean get() = operators.all { it == "+" }
    }

    private const val TERM = """([0-9]+|[؟?□])"""
    private val equationRegex = Regex("""$TERM((?:\s*[+−\-]\s*$TERM)+)\s*=\s*$TERM""")
    private val opTermRegex = Regex("""([+−\-])\s*$TERM""")

    private fun termValue(t: String): Int? = t.toIntOrNull()

    /** Parses the first «a ± b (± c…) = r» in [text]. */
    fun parseEquation(text: String): ParsedEquation? = parseEquations(text).firstOrNull()

    /** Every «a ± b (± c…) = r» in [text], in order. */
    fun parseEquations(text: String): List<ParsedEquation> =
        equationRegex.findAll(plain(text)).mapNotNull { toEquation(it) }.toList()

    private fun toEquation(m: MatchResult): ParsedEquation? {
        val operands = mutableListOf(termValue(m.groupValues[1]))
        val operators = mutableListOf<String>()
        for (om in opTermRegex.findAll(m.groupValues[2])) {
            operators += if (om.groupValues[1] == "+") "+" else "−"
            operands += termValue(om.groupValues[2])
        }
        val result = termValue(m.groupValues[m.groupValues.size - 1])
        val unknowns = operands.count { it == null } + if (result == null) 1 else 0
        if (unknowns > 1) return null
        return ParsedEquation(operands, operators, result)
    }

    /**
     * The equation the child is solving, with its unknown marked. The prompt's own equation
     * (with ؟ or □) wins; otherwise the unknown in the criteria equation is inferred from the
     * stored answer (result first, then the right-most operand equal to the answer).
     */
    fun equationWithUnknown(prompt: String, criteria: String, answer: Int): ParsedEquation? {
        parseEquations(prompt).firstOrNull { eq -> eq.result == null || eq.operands.any { it == null } }
            ?.let { return it }
        val firstSegment = plain(criteria).split('،', ',').firstOrNull { it.contains('=') } ?: return null
        val eq = parseEquation(firstSegment) ?: return null
        if (eq.result == null || eq.operands.any { it == null }) return eq
        if (eq.result == answer) return eq.copy(result = null)
        val idx = eq.operands.lastIndexOf(answer)
        if (idx >= 0) return eq.copy(operands = eq.operands.toMutableList().also { it[idx] = null })
        return null
    }

    fun evaluate(operands: List<Int>, operators: List<String>): Int {
        var acc = operands.first()
        operators.forEachIndexed { i, op -> acc = if (op == "+") acc + operands[i + 1] else acc - operands[i + 1] }
        return acc
    }

    fun expressionLabel(operands: List<Int?>, operators: List<String>): String {
        val sb = StringBuilder()
        operands.forEachIndexed { i, v ->
            if (i > 0) sb.append(' ').append(operators[i - 1]).append(' ')
            sb.append(v?.toString() ?: "؟")
        }
        return sb.toString()
    }

    // ------------------------------------------------------------------ balance scale

    /**
     * What the balance scale shows. The child adds weights to the right pan; the pans balance when
     * [rightKnownValue] + added == [leftValue]. The answer the child must place is [answer].
     */
    data class BalanceSetup(
        /** Known side of the equation, e.g. "10" or "7 + 3 − 2"; null when nothing is known. */
        val leftLabel: String?,
        val leftValue: Int,
        /** Terms already on the right pan, e.g. "2"; null when the right pan starts empty. */
        val rightKnownLabel: String?,
        val rightKnownValue: Int,
        val answer: Int,
        /** Most weight the child can put on the right pan (items_count, at least the answer). */
        val maxAdd: Int
    )

    private val balanceSingleNumber = Regex("""(?:تعادل|مساوی)\D*([0-9]+)""")
    private val plainEquality = Regex("""^\s*([0-9]+)\s*=\s*([0-9]+)\s*$""")

    fun balanceSetup(payload: InteractionPayload, prompt: String, answer: Int): BalanceSetup {
        val maxAdd = maxOf(payload.itemsCount, answer, 1)
        val eq = equationWithUnknown(prompt, payload.criteria, answer)
        if (eq != null) {
            if (eq.unknownIsResult) {
                val ops = eq.operands.filterNotNull()
                val value = evaluate(ops, eq.operators)
                return BalanceSetup(expressionLabel(eq.operands, eq.operators), value, null, 0, answer, maxAdd)
            }
            val idx = eq.unknownOperandIndex
            val result = eq.result
            if (idx >= 0 && result != null && eq.allAddition) {
                val known = eq.operands.filterNotNull()
                val label = if (known.isEmpty()) null else known.joinToString(" + ")
                return BalanceSetup(result.toString(), result, label, known.sum(), answer, maxAdd)
            }
            if (idx >= 0 && result != null) {
                // Unknown inside a subtraction: show the equation itself with its ؟ on the left.
                val label = expressionLabel(eq.operands, eq.operators) + " = " + result
                return BalanceSetup(label, answer, null, 0, answer, maxAdd)
            }
        }
        val crit = plain(payload.criteria)
        plainEquality.find(crit)?.let { m ->
            val left = m.groupValues[1].toInt()
            return BalanceSetup(left.toString(), left, null, 0, answer, maxAdd)
        }
        balanceSingleNumber.find(crit)?.let { m ->
            val left = m.groupValues[1].toInt()
            return BalanceSetup(left.toString(), left, null, 0, answer, maxAdd)
        }
        // Nothing known can be derived: hide the number but keep the pans working.
        return BalanceSetup(null, answer, null, 0, answer, maxAdd)
    }

    // ------------------------------------------------------------------ objects & colours

    private val stopWords = setOf(
        "را", "در", "داخل", "روی", "کنار", "از", "به", "با", "و", "که", "هم", "دیگر", "تا", "عدد",
        "لازم", "پیدا", "بردار", "بگذار", "بچین", "داشت", "دارد", "دارم", "گرفت", "برداشت", "بشمار",
        "بشمارد", "بشمارید", "یکی‌یکی", "می‌خواهد", "است", "هست", "بود", "شمرده", "شمرد", "دید",
        "برای", "داشته", "باشد", "خواست", "جمع", "کرد", "کرده", "شد", "شده", "بگذارد", "آورد", "بیاور", "بیاورد"
    )

    /** «پروانهٔ» / «پروانهِ» → «پروانه» so ezafe marks do not break word lookups. */
    private fun stripEzafe(word: String): String =
        word.replace("\u0654", "").replace("\u0650", "").replace("\u06C0", "ه")
    private val sameAttributeWords = listOf("همرنگ", "هماندازه", "همشکل")

    /** The counted object named in a prompt: «۴ تا سیب سرخ هم‌رنگ پیدا کن» → «سیب سرخ». */
    fun objectNameFromPrompt(prompt: String): String? {
        val text = plain(prompt).replace("{{STUDENT_NAME}}", " ")
        val numberThenWords = Regex("""(?<![0-9])[0-9]+\s+(?:(?:تا|عدد)\s+)?([^\s؛،,.:()«»؟!]+(?:\s+[^\s؛،,.:()«»؟!]+){0,2})""")
        for (m in numberThenWords.findAll(text)) {
            val words = m.groupValues[1].split(Regex("\\s+"))
            val picked = mutableListOf<String>()
            for (raw in words) {
                val w = stripEzafe(raw)
                val n = normalizeHam(w)
                if (w in stopWords || n in sameAttributeWords || w.startsWith("بشمار") || w.startsWith("می") && picked.isNotEmpty()) break
                if (w.any { it.isDigit() }) break
                picked += w
            }
            if (picked.isNotEmpty() && picked.first() !in stopWords) return picked.joinToString(" ")
        }
        return null
    }

    private val emojiByNoun: Map<String, String> = linkedMapOf(
        "سیب" to "🍎", "گلابی" to "🍐", "پرتقال" to "🍊", "موز" to "🍌", "توت‌فرنگی" to "🍓",
        "گیلاس" to "🍒", "آلبالو" to "🍒", "هندوانه" to "🍉", "انگور" to "🍇", "هویج" to "🥕",
        "برگ" to "🍃", "گلبرگ" to "🌸", "گل" to "🌸", "گل لاله" to "🌷", "لاله" to "🌷", "شکوفه" to "🌸",
        "پروانه" to "🦋", "گنجشک" to "🐦", "پرنده" to "🐦", "کبوتر" to "🕊️", "ماهی" to "🐟",
        "زنبور" to "🐝", "جوجه" to "🐥", "اردک" to "🦆", "خرگوش" to "🐇", "لاک‌پشت" to "🐢",
        "توپ" to "⚽", "بادکنک" to "🎈", "ستاره" to "⭐", "مداد" to "✏️", "مداد رنگی" to "🖍️",
        "مدادرنگی" to "🖍️", "مدادشمعی" to "🖍️", "کتاب" to "📘", "دفتر" to "📒", "دفترچه" to "📒",
        "ماشین" to "🚗", "قطار" to "🚂", "دوچرخه" to "🚲", "اتوبوس" to "🚌", "صدف" to "🐚",
        "گردو" to "🌰", "سکه" to "🪙", "کلید" to "🔑", "عروسک" to "🧸", "شکلات" to "🍫",
        "بستنی" to "🍦", "کیک" to "🍰", "قارچ" to "🍄", "مهره" to "🟢", "تیله" to "🔵",
        "مکعب" to "🧊", "پاک‌کن" to "🧽", "قاشق" to "🥄", "کفش" to "👟", "کلاه" to "🧢"
    )

    /** Emoji for an object name; matches the whole first word or first two words only. */
    fun emojiFor(objectName: String?): String? {
        if (objectName.isNullOrBlank()) return null
        val words = objectName.trim().split(Regex("\\s+")).map { stripEzafe(it) }
        if (words.size >= 2) emojiByNoun[words[0] + " " + words[1]]?.let { return it }
        return emojiByNoun[words[0]]
    }

    data class NamedColor(val nameFa: String, val argb: Long)

    private val colors = listOf(
        NamedColor("قرمز", 0xFFE53935), NamedColor("سرخ", 0xFFE53935), NamedColor("نارنجی", 0xFFFB8C00),
        NamedColor("زرد", 0xFFFDD835), NamedColor("سبز", 0xFF43A047), NamedColor("آبی", 0xFF1E88E5),
        NamedColor("بنفش", 0xFF8E24AA), NamedColor("صورتی", 0xFFEC407A), NamedColor("قهوه‌ای", 0xFF6D4C41),
        NamedColor("طلایی", 0xFFFFB300), NamedColor("سیاه", 0xFF212121), NamedColor("مشکی", 0xFF212121),
        NamedColor("خاکستری", 0xFF757575)
    )
    val defaultColor = NamedColor("آبی", 0xFF42A5F5)
    /** Colours used for distractors (never equal to the target colour). */
    val distractorPalette = listOf(0xFF1E88E5, 0xFFE53935, 0xFFFDD835, 0xFF43A047, 0xFF8E24AA, 0xFFFB8C00)

    /** First colour word in [text], matched as a whole word. */
    fun colorFromText(text: String?): NamedColor? {
        if (text.isNullOrBlank()) return null
        val words = plain(text).split(Regex("[\\s،,.؛:()«»]+")).map { stripEzafe(it) }
        for (w in words) colors.firstOrNull { it.nameFa == w }?.let { return it }
        return null
    }

    // ------------------------------------------------------------------ drag and drop

    enum class SortAttribute(val labelFa: String) { COLOR("رنگ"), SIZE("اندازه"), SHAPE("شکل") }

    data class PoolItem(val matches: Boolean, val distractorIndex: Int)

    data class DragSetup(
        val target: Int,
        val pool: List<PoolItem>,
        val objectName: String?,
        /** Null means draw a generic counter labelled with [objectName]. */
        val emoji: String?,
        val attribute: SortAttribute?,
        val targetColor: NamedColor
    )

    fun sortAttribute(payload: InteractionPayload, prompt: String): SortAttribute? {
        val text = normalizeHam(plain(payload.criteria) + " " + plain(prompt))
        return when {
            "همرنگ" in text -> SortAttribute.COLOR
            "هماندازه" in text -> SortAttribute.SIZE
            "همشکل" in text -> SortAttribute.SHAPE
            payload.color != null -> SortAttribute.COLOR
            else -> null
        }
    }

    fun dragSetup(payload: InteractionPayload, prompt: String, target: Int, seedKey: String): DragSetup {
        val attribute = sortAttribute(payload, prompt)
        var poolSize = maxOf(payload.itemsCount, target).coerceAtMost(20)
        if (attribute != null && poolSize - target < 2) poolSize = (target + 2).coerceAtMost(20)
        val objectName = payload.objectFa?.takeIf { it.isNotBlank() } ?: objectNameFromPrompt(prompt)
        val emoji = payload.objectEmoji?.takeIf { it.isNotBlank() } ?: emojiFor(objectName)
        val color = payload.color?.let { colorFromText(it) } ?: colorFromText(objectName) ?: colorFromText(prompt) ?: defaultColor
        val items = MutableList(poolSize) { i -> PoolItem(matches = attribute == null || i < target, distractorIndex = 0) }
        if (attribute != null) {
            var d = 0
            for (i in items.indices) if (!items[i].matches) items[i] = PoolItem(false, d++)
            items.shuffle(Random(seedKey.hashCode()))
        }
        return DragSetup(target, items, objectName, emoji, attribute, color)
    }

    // ------------------------------------------------------------------ number line

    private val axisUpTo = Regex("""محور[^.؛]*?تا\s*([0-9]+)""")

    /** Range of the number line: payload min/max, else 0..items_count (at least every number in play). */
    fun numberLineRange(payload: InteractionPayload, prompt: String, answer: Int): IntRange {
        val min = payload.minValue ?: 0
        val critNumbers = Regex("[0-9]+").findAll(plain(payload.criteria)).mapNotNull { it.value.toIntOrNull() }.toList()
        val stated = axisUpTo.find(plain(prompt))?.groupValues?.get(1)?.toIntOrNull()
        val derived = maxOf(payload.itemsCount, answer, critNumbers.maxOrNull() ?: 0, stated ?: 0)
        val max = (payload.maxValue ?: derived).coerceAtLeast(answer).coerceAtMost(100)
        return min..maxOf(max, min + 1)
    }

    // ------------------------------------------------------------------ tally

    /** Ready-made five-bundles are offered only when bundling is part of the task. */
    fun tallyAllowsBundles(payload: InteractionPayload, prompt: String, target: Int): Boolean {
        payload.allowBundles?.let { return it }
        val text = plain(payload.criteria) + " " + plain(prompt)
        val mentionsBundles = listOf("5تایی", "پنج‌تایی", "پنجتایی", "دسته", "بسته", "استاندارد").any { it in text }
        return mentionsBundles || target > 5
    }

    fun tallyMaxStrokes(payload: InteractionPayload, target: Int): Int = maxOf(payload.itemsCount, target, 1)

    // ------------------------------------------------------------------ place value

    data class PlaceValueSetup(val requireBundle: Boolean, val maxTens: Int, val maxOnes: Int, val maxTotal: Int)

    fun placeValueSetup(payload: InteractionPayload, prompt: String, target: Int): PlaceValueSetup {
        val require = payload.requireBundle
            ?: ((target >= 10) && ("بسته" in payload.criteria || "بسته" in prompt))
        // items_count is the supply of loose cubes; rods go up to 9 (numbers up to 99).
        val onesNeeded = if (require) target % 10 else target
        val maxOnes = maxOf(payload.itemsCount, onesNeeded, 9).coerceAtMost(99)
        return PlaceValueSetup(require, maxTens = 9, maxOnes = maxOnes, maxTotal = 99)
    }

    // ------------------------------------------------------------------ clock

    /** items_count on the clock = how many hour numerals are printed on the dial (12, 4 or none). */
    fun clockNumerals(payload: InteractionPayload): List<Int> = when {
        payload.itemsCount >= 12 -> (1..12).toList()
        payload.itemsCount >= 4 -> listOf(12, 3, 6, 9)
        else -> emptyList()
    }

    // ------------------------------------------------------------------ symmetry

    data class SymmetrySetup(
        val rows: Int,
        /** Bit (row * 2 + d) set = cell lit; d = 0 next to the axis, d = 1 outer. */
        val leftMask: Int,
        val color: NamedColor
    ) {
        val cellsPerSide: Int get() = rows * 2
        val litCount: Int get() = Integer.bitCount(leftMask)
    }

    fun symmetrySetup(payload: InteractionPayload, prompt: String, target: Int, seedKey: String): SymmetrySetup {
        val count = target.coerceAtLeast(0)
        val rows = payload.itemsCount.coerceIn(maxOf(3, (count + 1) / 2), 6)
        val cells = rows * 2
        val mask = payload.leftCells?.filter { it in 0 until cells }?.fold(0) { acc, i -> acc or (1 shl i) }
            ?: run {
                val order = (0 until cells).shuffled(Random(seedKey.hashCode()))
                order.take(count.coerceAtMost(cells)).fold(0) { acc, i -> acc or (1 shl i) }
            }
        val color = payload.color?.let { colorFromText(it) } ?: cellColorFromPrompt(prompt) ?: defaultColor
        return SymmetrySetup(rows, mask, color)
    }

    private val lineColorPhrase = Regex("""خط(?:\s+تقارن)?\s+\S+""")

    /**
     * Colour of the coloured cells named in a symmetry prompt. «خط قرمز» / «خط تقارن قرمز» is
     * the axis, not the cells, so those phrases are ignored.
     */
    fun cellColorFromPrompt(prompt: String): NamedColor? {
        val withoutAxis = lineColorPhrase.replace(plain(prompt)) { m ->
            if (colorFromText(m.value.substringAfterLast(' ')) != null) " " else m.value
        }
        return colorFromText(withoutAxis)
    }

    // ------------------------------------------------------------------ multiple-choice picture

    sealed interface QuestionVisual {
        data class Counters(val groups: List<CounterGroup>) : QuestionVisual
        /** [total] slots in rows of five, [filled] of them filled. */
        data class TenFrame(val filled: Int, val total: Int, val emoji: String?) : QuestionVisual
        data class Sequence(val tokens: List<String>) : QuestionVisual
        /** 1 small, 2 medium, 3 large, null = ؟ */
        data class SizeSequence(val sizes: List<Int?>) : QuestionVisual
        data class DotGroups(val counts: List<Int?>) : QuestionVisual
        data class Clock(val hour: Int) : QuestionVisual
        data class Shape(val kind: ShapeKind) : QuestionVisual
        data class LengthStrips(val lengths: List<Int>, val unitFa: String?) : QuestionVisual
        data class Coins(val values: List<Int>) : QuestionVisual
    }

    data class CounterGroup(val count: Int, val emoji: String?, val argb: Long, val crossedOut: Int = 0)

    enum class ShapeKind(val nameFa: String) {
        CIRCLE("دایره"), TRIANGLE("مثلث"), SQUARE("مربع"), RECTANGLE("مستطیل"),
        PENTAGON("پنج‌ضلعی"), HEXAGON("شش‌ضلعی")
    }

    private val counterEmoji = Regex("[🟢🔵🔴🟡🟠🟣🟤⚫⚪]")
    private val sizeWords = mapOf("کوچک" to 1, "متوسط" to 2, "بزرگ" to 3)
    private val numberWords = mapOf("یک" to 1, "دو" to 2, "سه" to 3, "چهار" to 4, "پنج" to 5, "شش" to 6)
    private const val MAX_COUNTERS = 20

    private fun isUnknownToken(t: String) = t == "؟" || t == "?" || t == "□"

    fun multipleChoiceVisual(payload: InteractionPayload, prompt: String, answer: Int): QuestionVisual? {
        if (payload.visualType.equals("none", ignoreCase = true)) return null
        val crit = plain(payload.criteria).trim()
        val objectName = payload.objectFa ?: objectNameFromPrompt(prompt)
        val emoji = payload.objectEmoji ?: emojiFor(objectName)

        // Picture cards: «روی کارت … «🟢🟢 🔵🔵»» → the same counters, drawn large.
        if (crit.startsWith("نمایش تصویری عدد")) {
            val runs = counterEmoji.findAll(prompt).map { it.value }.toList()
            if (runs.isNotEmpty()) {
                val groups = mutableListOf<CounterGroup>()
                for (e in runs) {
                    val last = groups.lastOrNull()
                    if (last != null && last.emoji == e) groups[groups.lastIndex] = last.copy(count = last.count + 1)
                    else groups += CounterGroup(1, e, 0xFF43A047)
                }
                return QuestionVisual.Counters(groups)
            }
            return if (answer in 0..MAX_COUNTERS) QuestionVisual.Counters(listOf(CounterGroup(answer, null, 0xFF43A047))) else null
        }

        Regex("""^ساعت\s*([0-9]+)""").find(crit)?.let { m ->
            val h = m.groupValues[1].toInt()
            if (h in 1..12) return QuestionVisual.Clock(h)
        }

        val shapeName = crit.substringBefore(':').trim()
        ShapeKind.entries.firstOrNull { it.nameFa == shapeName }?.let { return QuestionVisual.Shape(it) }

        if (crit.contains('؟') || crit.contains('?')) {
            val tokens = crit.split(Regex("[\\s،,]+")).filter { it.isNotBlank() }
            if (tokens.size >= 3) {
                if (tokens.all { it in sizeWords || isUnknownToken(it) }) {
                    return QuestionVisual.SizeSequence(tokens.map { sizeWords[it] })
                }
                if (tokens.all { it.all(Char::isDigit) || isUnknownToken(it) }) {
                    return QuestionVisual.Sequence(tokens)
                }
                if (tokens.none { t -> t.any { it.isLetter() && it.code in 0x0600..0x06FF } }) {
                    return QuestionVisual.Sequence(tokens)
                }
            }
        }
        // «یک نقطه، دو نقطه، …» growing dot pattern.
        if ("نقطه" in crit) {
            val parts = crit.split('،', ',').map { it.trim() }.filter { it.isNotEmpty() }
            val counts = parts.map { p -> if (isUnknownToken(p)) null else numberWords[p.substringBefore(' ')] ?: -1 }
            if (counts.size >= 3 && counts.none { it == -1 }) {
                val withUnknown = if (counts.last() == null) counts else counts + listOf(null)
                return QuestionVisual.DotGroups(withUnknown)
            }
        }

        // Length measured in units.
        if ("مقایسه طول" in crit) {
            val nums = Regex("[0-9]+").findAll(plain(prompt)).map { it.value.toInt() }.toList()
            if (nums.size >= 2 && nums[0] <= MAX_COUNTERS && nums[1] <= MAX_COUNTERS) {
                return QuestionVisual.LengthStrips(listOf(nums[0], nums[1]), crit.substringAfter("با").trim().ifBlank { null })
            }
        }
        Regex("""^([0-9]+)\s+(.+)$""").find(crit)?.let { m ->
            val n = m.groupValues[1].toInt()
            if (n in 1..MAX_COUNTERS && ("اندازه" in prompt || "طول" in prompt)) {
                return QuestionVisual.LengthStrips(listOf(n), m.groupValues[2])
            }
        }

        // Comparisons «a < b», «مقایسه a و b»: two groups to pair up (the relation is not shown).
        val cmp = Regex("""^([0-9]+)\s*[<>=]\s*([0-9]+)$""").find(crit)
            ?: Regex("""^مقایسه\s*([0-9]+)\s*و\s*([0-9]+)""").find(crit)
        if (cmp != null) {
            val a = cmp.groupValues[1].toInt()
            val b = cmp.groupValues[2].toInt()
            if (a <= MAX_COUNTERS && b <= MAX_COUNTERS) {
                return QuestionVisual.Counters(listOf(CounterGroup(a, emoji, 0xFF1E88E5), CounterGroup(b, emoji, 0xFFFB8C00)))
            }
            return null
        }

        val eq = equationWithUnknown(prompt, payload.criteria, answer) ?: return null
        val known = eq.operands.filterNotNull()
        if (eq.unknownIsResult) {
            if ("سکه" in prompt && eq.allAddition) return QuestionVisual.Coins(known)
            if (known.any { it > MAX_COUNTERS }) return null
            if (eq.allAddition && known.size == 2) {
                return QuestionVisual.Counters(
                    listOf(CounterGroup(known[0], emoji, 0xFF1E88E5), CounterGroup(known[1], emoji, 0xFFFB8C00))
                )
            }
            if (known.size == 2 && eq.operators.single() == "−" && known[1] <= known[0]) {
                return QuestionVisual.Counters(listOf(CounterGroup(known[0], emoji, 0xFF1E88E5, crossedOut = known[1])))
            }
            return null
        }
        val result = eq.result
        if (result != null && eq.allAddition && result in 1..MAX_COUNTERS && known.sum() < result) {
            return QuestionVisual.TenFrame(filled = known.sum(), total = if (result <= 10) 10 else 20, emoji = emoji)
        }
        return null
    }
}

/** When the step-by-step hint button is offered and how far it goes. */
object HintPolicy {
    /** Number of hint levels the question actually has text for (0, 1 or 2). */
    fun availableLevels(policy: FeedbackPolicy): Int =
        when {
            policy.hintOnFirstErrorFa.isNotBlank() && policy.scaffoldedHintFa.isNotBlank() -> 2
            policy.hintOnFirstErrorFa.isNotBlank() || policy.scaffoldedHintFa.isNotBlank() -> 1
            else -> 0
        }

    /**
     * The hint button is shown whenever the question has hint text, in IMMEDIATE and DEFERRED mode
     * alike (assessments use DEFERRED feedback with a single attempt, so error-triggered hints never
     * fire there; the on-request button is the only way to get one).
     */
    fun isHintButtonVisible(policy: FeedbackPolicy): Boolean = availableLevels(policy) > 0

    /** Hint text for a 1-based level, falling back to whichever hint exists. */
    fun hintText(policy: FeedbackPolicy, level: Int): String {
        val first = policy.hintOnFirstErrorFa.ifBlank { policy.scaffoldedHintFa }
        val second = if (policy.hintOnFirstErrorFa.isNotBlank()) policy.scaffoldedHintFa else ""
        return if (level <= 1) first else second
    }

    /** reveal_solution_after_attempt can never be later than the last allowed attempt. */
    fun effectiveRevealAfterAttempt(policy: FeedbackPolicy): Int {
        val maxAttempts = policy.maxAttempts.coerceAtLeast(1)
        return policy.revealSolutionAfterAttempt.coerceIn(1, maxAttempts)
    }
}
