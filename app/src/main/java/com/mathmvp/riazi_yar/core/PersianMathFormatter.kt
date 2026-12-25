package com.mathmvp.riazi_yar.core

import com.mathmvp.riazi_yar.core.PersianUtils.LRI
import com.mathmvp.riazi_yar.core.PersianUtils.PDI
import com.mathmvp.riazi_yar.core.PersianUtils.toAsciiDigits
import com.mathmvp.riazi_yar.core.PersianUtils.toFa

/**
 * Enforces Unicode BiDi Left-to-Right Isolation (\u2066...\u2069) on all Persian mathematical
 * expressions so formulas like «۱۳ − ۶ = ۷» always render strictly left-to-right inside RTL pages,
 * and converts math formulas into natural spoken Persian in exact logical order.
 */
object PersianMathFormatter {

    // Equations, comparisons, multi-operator expressions and clock times written without isolates.
    // «،» is NOT an operator: «۲، ۳ و ۴» in a sentence is Persian text, not a formula. Number
    // sequences that should read left-to-right are already wrapped in U+2066…U+2069 by content.
    private val mathSpanRegex = Regex(
        """([۰-۹0-9□]+(?:\s*[+−\-×*÷/=<>≤≥≠:]\s*[۰-۹0-9□؟?]+)+)"""
    )

    // Inside an existing isolate the author marked the span as math, so a «،» sequence is spoken too.
    private val isolatedMathRegex = Regex(
        """([۰-۹0-9□؟?]+(?:\s*(?:[+−\-×*÷/=<>≤≥≠:]|،)\s*[۰-۹0-9□؟?]+)+)"""
    )

    private val operatorFixMinus = Regex("""(?<=[۰-۹0-9□\s])\-(?=\s*[۰-۹0-9□؟?])""")
    private val operatorFixMul = Regex("""(?<=[۰-۹0-9□\s])\*(?=\s*[۰-۹0-9□؟?])""")
    private val operatorFixDiv = Regex("""(?<=[۰-۹0-9□\s])/(?=\s*[۰-۹0-9□؟?])""")

    private const val NAME_TOKEN = "{{STUDENT_NAME}}"
    private val nameWithHonorific = Regex("""\{\{STUDENT_NAME\}\}\s*(?:جان|عزیز)""")

    /**
     * Replaces {{STUDENT_NAME}}. Without a real name the neutral «دوست من» is used (never the
     * mascot's name), and «{{STUDENT_NAME}} جان/عزیز» collapses to just «دوست من».
     */
    fun personalize(rawText: String, studentName: String = StudentNames.NEUTRAL): String {
        val cleanName = studentName.trim()
        return if (StudentNames.isNeutral(cleanName)) {
            nameWithHonorific.replace(rawText, StudentNames.NEUTRAL).replace(NAME_TOKEN, StudentNames.NEUTRAL)
        } else {
            rawText.replace(NAME_TOKEN, cleanName)
        }
    }

    /** Persian digits and typographic operators. Existing bidi isolates are kept. */
    fun normalizeOperatorsAndDigits(text: String): String {
        var res = text.toFa()
        res = operatorFixMinus.replace(res, "−")
        res = operatorFixMul.replace(res, "×")
        res = operatorFixDiv.replace(res, "÷")
        return res
    }

    private fun stripIsolates(text: String): String =
        text.filterNot { it == LRI || it == PDI || it == '\u2067' || it == '\u2068' || it == LRO || it == PDF }

    private const val LRO = '\u202D'
    private const val PDF = '\u202C'

    /**
     * «؟» (U+061F) is a strong right-to-left character. Inside an LTR math isolate such as «۳ − ۲ = ؟» it gets a
     * deeper bidi level than the rest of the formula, and the Android text stack drew that one-character run on the
     * far LEFT («؟۳ − ۲ =», API 34 emulator 2026-12-25). Overriding only the «؟» (LRO…PDF around it, 730f602) still
     * left it on its own deeper level and the API 34 screenshot of 730f602 showed the same «؟۳ − ۲ =».
     * Fix: when an LTR isolate holds no letters (digits, operators, □, «،», «؟» only) its whole body is put under a
     * left-to-right override, so every character of the formula is on ONE level and is drawn as one LTR run:
     * LRI LRO «۳ − ۲ = ؟» PDF PDI. An isolate that also holds words keeps the narrow LRO…PDF around «؟».
     */
    internal fun protectQuestionMarksInLtrIsolates(text: String): String {
        if (!text.contains('؟')) return text
        val sb = StringBuilder(text.length + 8)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (c == LRI) {
                var depth = 1
                var j = i + 1
                while (j < text.length && depth > 0) {
                    when (text[j]) {
                        LRI, '\u2067', '\u2068' -> depth++
                        PDI -> depth--
                    }
                    if (depth > 0) j++
                }
                val body = text.substring(i + 1, minOf(j, text.length))
                val closed = j < text.length
                val nested = body.any { it == LRI || it == '\u2067' || it == '\u2068' || it == LRO || it == PDF }
                when {
                    !body.contains('؟') -> sb.append(c).append(body)
                    !nested && body.none { it.isLetter() } -> sb.append(c).append(LRO).append(body).append(PDF)
                    else -> sb.append(c).append(body.replace("؟", "$LRO؟$PDF"))
                }
                if (closed) sb.append(PDI)
                i = j + 1
            } else {
                sb.append(c)
                i++
            }
        }
        return sb.toString()
    }

    /**
     * Splits [text] into runs outside and inside bidi isolates (LRI/RLI/FSI … PDI) and maps each
     * run; inside runs keep their isolate marks around them.
     */
    private fun mapAroundIsolates(text: String, outside: (String) -> String, inside: (String) -> String): String {
        val sb = StringBuilder()
        var i = 0
        val plainRun = StringBuilder()
        fun flushPlain() {
            if (plainRun.isNotEmpty()) { sb.append(outside(plainRun.toString())); plainRun.clear() }
        }
        while (i < text.length) {
            val c = text[i]
            if (c == LRI || c == '\u2067' || c == '\u2068') {
                flushPlain()
                var depth = 1
                var j = i + 1
                while (j < text.length && depth > 0) {
                    when (text[j]) {
                        LRI, '\u2067', '\u2068' -> depth++
                        PDI -> depth--
                    }
                    if (depth > 0) j++
                }
                val body = text.substring(i + 1, minOf(j, text.length))
                sb.append(c).append(inside(body)).append(PDI)
                i = j + 1
            } else if (c == PDI) {
                i++ // stray PDI without an opener: drop it
            } else {
                plainRun.append(c)
                i++
            }
        }
        flushPlain()
        return sb.toString()
    }

    /**
     * Formats any UI string (question prompt, option, worked example, step, hint, feedback)
     * with student name substitution, Persian digits, mathematical operators, and LRI..PDI isolation.
     * Spans the content already isolated are kept as they are.
     */
    fun formatForUi(rawText: String, studentName: String = StudentNames.NEUTRAL): String {
        if (rawText.isBlank()) return rawText
        val personalized = personalize(rawText, studentName)
        return protectQuestionMarksInLtrIsolates(mapAroundIsolates(
            personalized,
            outside = { run ->
                mathSpanRegex.replace(normalizeOperatorsAndDigits(run)) { match ->
                    val expr = match.value.trim()
                    val leadingSpace = if (match.value.startsWith(" ")) " " else ""
                    val trailingSpace = if (match.value.endsWith(" ")) " " else ""
                    "$leadingSpace$LRI$expr$PDI$trailingSpace"
                }
            },
            inside = { run -> normalizeOperatorsAndDigits(run) }
        ))
    }

    /**
     * Formats a standalone formula strictly as LTR isolated Persian expression, e.g. "13 - 6 = 7" -> "\u2066۱۳ − ۶ = ۷\u2069"
     */
    fun formatEquationLtr(equation: String): String {
        val clean = normalizeOperatorsAndDigits(stripIsolates(equation)).trim()
        return protectQuestionMarksInLtrIsolates("$LRI$clean$PDI")
    }

    /**
     * Converts Persian text + mathematical formulas into clear, logical-order spoken Persian for TTS.
     * Example: "حاصل ⁦۱۳ − ۶ = ۷⁩ است" -> "حاصل سیزده منهای شش مساوی هفت است"
     */
    fun toSpokenPersian(rawText: String, studentName: String = StudentNames.NEUTRAL): String {
        if (rawText.isBlank()) return ""
        val personalized = personalize(rawText, studentName)

        // Expand mathematical spans in strict LTR token order; isolated spans may be «،» sequences.
        val expandedMath = stripIsolates(
            mapAroundIsolates(
                personalized,
                outside = { run -> mathSpanRegex.replace(normalizeOperatorsAndDigits(run)) { expandMathSpanToWords(it.value) } },
                inside = { run -> isolatedMathRegex.replace(normalizeOperatorsAndDigits(run)) { expandMathSpanToWords(it.value) } }
            )
        )

        // Clean decorative emojis that confuse TTS while keeping words crystal clear
        return expandedMath
            .replace("□", " جای خالی ")
            .replace(Regex("""[🎯🔊💡🛠️🎉🌟⭐🏆🔒🔄➕➖⬅️➡️⚖️🧺ℹ️✅⏳🆕]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun expandMathSpanToWords(span: String): String {
        // Handle clock pattern like ۷:۰۰
        val clockMatch = Regex("""^([۰-۹0-9]+):۰۰$""").find(span.trim())
        if (clockMatch != null) {
            val hr = clockMatch.groupValues[1].toAsciiDigits().toIntOrNull()
            if (hr != null) return "ساعت ${PersianUtils.numberToPersianWords(hr)} تمام"
        }

        val tokenRegex = Regex("""[۰-۹0-9]+|[+−×÷=<>≤≥≠□؟?،]""")
        val parts = mutableListOf<String>()
        for (m in tokenRegex.findAll(span)) {
            val tok = m.value
            val asInt = tok.toAsciiDigits().toIntOrNull()
            when {
                asInt != null -> parts.add(PersianUtils.numberToPersianWords(asInt))
                tok == "+" -> parts.add("به‌اضافه")
                tok == "−" -> parts.add("منهای")
                tok == "×" -> parts.add("ضربدر")
                tok == "÷" -> parts.add("تقسیم بر")
                tok == "=" -> parts.add("مساوی")
                tok == ">" -> parts.add("بزرگ‌تر از")
                tok == "<" -> parts.add("کوچک‌تر از")
                tok == "≤" -> parts.add("کوچک‌تر یا مساوی")
                tok == "≥" -> parts.add("بزرگ‌تر یا مساوی")
                tok == "≠" -> parts.add("نامساوی با")
                tok == "□" -> parts.add("جای خالی")
                tok == "؟" || tok == "?" -> parts.add("چند")
                tok == "،" -> parts.add("،")
            }
        }
        return " " + parts.joinToString(" ") + " "
    }
}
