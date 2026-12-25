package com.mathmvp.riazi_yar

import com.mathmvp.riazi_yar.core.PersianMathFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** «؟» inside an LTR math isolate must be kept on the right of «=» (LRO … PDF), outside isolates untouched. */
class QuestionMarkBidiTest {
    @Test
    fun questionMarkInsideMathIsolateIsForcedLtr() {
        val s = "تا پاسخ \u2066۳ − ۲ = ؟\u2069 پیدا شود؟"
        val out = PersianMathFormatter.formatForUi(s)
        assertTrue(out.contains("\u2066۳ − ۲ = \u202D؟\u202C\u2069"))
        assertTrue(out.endsWith("شود؟")) // a sentence-final «؟» outside math stays as it was
        assertEquals("\u2066۱۲ + ۳ = \u202D؟\u202C\u2069", PersianMathFormatter.formatEquationLtr("12 + 3 = ؟"))
        assertFalse(PersianMathFormatter.formatForUi("سلام؟").contains('\u202D'))
        // Spoken text is unaffected
        assertFalse(PersianMathFormatter.toSpokenPersian(s, "هانا").contains('\u202D'))
    }
}
