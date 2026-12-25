package com.mathmvp.riazi_yar

import com.mathmvp.riazi_yar.core.PersianMathFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «؟» inside an LTR math isolate: the whole letter-free formula goes under one LTR override (LRI LRO … PDF PDI) so
 * Android draws it as a single run with «؟» right of «=»; outside isolates nothing changes.
 */
class QuestionMarkBidiTest {
    @Test
    fun questionMarkInsideMathIsolateIsForcedLtr() {
        val s = "تا پاسخ \u2066۳ − ۲ = ؟\u2069 پیدا شود؟"
        val out = PersianMathFormatter.formatForUi(s)
        assertTrue(out, out.contains("\u2066\u202D۳ − ۲ = ؟\u202C\u2069"))
        assertTrue(out.endsWith("شود؟")) // a sentence-final «؟» outside math stays as it was
        assertEquals("\u2066\u202D۱۲ + ۳ = ؟\u202C\u2069", PersianMathFormatter.formatEquationLtr("12 + 3 = ؟"))
        assertFalse(PersianMathFormatter.formatForUi("سلام؟").contains('\u202D'))
        // isolates without «؟» are untouched
        assertFalse(PersianMathFormatter.formatForUi("\u2066۳ − ۲ = ۱\u2069").contains('\u202D'))
        // runtime-detected math «3 - 2 = ؟» is isolated and overridden as one run
        assertTrue(PersianMathFormatter.formatForUi("حاصل 3 - 2 = ؟ را بگو").contains("\u2066\u202D۳ − ۲ = ؟\u202C\u2069"))
        // an isolate that also holds words only overrides the «؟» (never reverses letters)
        assertEquals("\u2066سیب ۳ = \u202D؟\u202C\u2069", PersianMathFormatter.formatForUi("\u2066سیب ۳ = ؟\u2069"))
        // Spoken text is unaffected
        assertFalse(PersianMathFormatter.toSpokenPersian(s, "هانا").contains('\u202D'))
    }
}
