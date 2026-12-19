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

    // Matches equations, comparisons, multi-operator expressions, clock times, and comma sequences
    private val mathSpanRegex = Regex(
        """([۰-۹0-9□]+(?:\s*(?:[+−\-×*÷/=<>≤≥≠:]|،)\s*[۰-۹0-9□؟?]+)+)"""
    )

    private val operatorFixMinus = Regex("""(?<=[۰-۹0-9□\s])\-(?=\s*[۰-۹0-9□؟?])""")
    private val operatorFixMul = Regex("""(?<=[۰-۹0-9□\s])\*(?=\s*[۰-۹0-9□؟?])""")
    private val operatorFixDiv = Regex("""(?<=[۰-۹0-9□\s])/(?=\s*[۰-۹0-9□؟?])""")

    fun personalize(rawText: String, studentName: String = "هانا"): String {
        val cleanName = studentName.trim().ifBlank { "هانا" }
        return rawText.replace("{{STUDENT_NAME}}", cleanName)
    }

    fun normalizeOperatorsAndDigits(text: String): String {
        var res = text
            .replace(LRI.toString(), "")
            .replace(PDI.toString(), "")
            .toFa()
        res = operatorFixMinus.replace(res, "−")
        res = operatorFixMul.replace(res, "×")
        res = operatorFixDiv.replace(res, "÷")
        return res
    }

    /**
     * Formats any UI string (question prompt, option, worked example, step, hint, feedback)
     * with student name substitution, Persian digits, mathematical operators, and LRI..PDI isolation.
     */
    fun formatForUi(rawText: String, studentName: String = "هانا"): String {
        if (rawText.isBlank()) return rawText
        val personalized = personalize(rawText, studentName)
        val normalized = normalizeOperatorsAndDigits(personalized)
        return mathSpanRegex.replace(normalized) { match ->
            val expr = match.value.trim()
            val leadingSpace = if (match.value.startsWith(" ")) " " else ""
            val trailingSpace = if (match.value.endsWith(" ")) " " else ""
            "$leadingSpace$LRI$expr$PDI$trailingSpace"
        }
    }

    /**
     * Formats a standalone formula strictly as LTR isolated Persian expression, e.g. "13 - 6 = 7" -> "\u2066۱۳ − ۶ = ۷\u2069"
     */
    fun formatEquationLtr(equation: String): String {
        val clean = normalizeOperatorsAndDigits(equation).trim()
        return "$LRI$clean$PDI"
    }

    /**
     * Converts Persian text + mathematical formulas into clear, logical-order spoken Persian for TTS.
     * Example: "حاصل ⁦۱۳ − ۶ = ۷⁩ است" -> "حاصل سیزده منهای شش مساوی هفت است"
     */
    fun toSpokenPersian(rawText: String, studentName: String = "هانا"): String {
        if (rawText.isBlank()) return ""
        val personalized = personalize(rawText, studentName)
        val normalized = normalizeOperatorsAndDigits(personalized)

        // Expand mathematical spans first in strict LTR token order
        val expandedMath = mathSpanRegex.replace(normalized) { match ->
            expandMathSpanToWords(match.value)
        }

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
