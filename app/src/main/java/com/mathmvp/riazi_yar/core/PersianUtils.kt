package com.mathmvp.riazi_yar.core

object PersianUtils {
    private val enDigits = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
    private val faDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val arDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    const val LRI: Char = '\u2066' // Left-to-Right Isolate
    const val PDI: Char = '\u2069' // Pop Directional Isolate

    fun Int.toFa(): String = this.toString().toFa()
    fun Long.toFa(): String = this.toString().toFa()

    fun String.toFa(): String {
        val sb = StringBuilder(length)
        for (c in this) {
            val idx = enDigits.indexOf(c)
            val arIdx = arDigits.indexOf(c)
            when {
                idx >= 0 -> sb.append(faDigits[idx])
                arIdx >= 0 -> sb.append(faDigits[arIdx])
                else -> sb.append(c)
            }
        }
        return sb.toString()
    }

    fun String.toAsciiDigits(): String {
        val sb = StringBuilder(length)
        for (c in this) {
            val faIdx = faDigits.indexOf(c)
            val arIdx = arDigits.indexOf(c)
            when {
                faIdx >= 0 -> sb.append(enDigits[faIdx])
                arIdx >= 0 -> sb.append(enDigits[arIdx])
                else -> sb.append(c)
            }
        }
        return sb.toString()
    }

    fun numberToPersianWords(n: Int): String {
        if (n < 0) return "منفی ${numberToPersianWords(-n)}"
        val under20 = arrayOf(
            "صفر", "یک", "دو", "سه", "چهار", "پنج", "شش", "هفت", "هشت", "نه",
            "ده", "یازده", "دوازده", "سیزده", "چهارده", "پانزده", "شانزده", "هفده", "هجده", "نوزده"
        )
        if (n < 20) return under20[n]
        val tens = arrayOf("", "", "بیست", "سی", "چهل", "پنجاه", "شصت", "هفتاد", "هشتاد", "نود")
        if (n < 100) {
            val t = n / 10
            val o = n % 10
            return if (o == 0) tens[t] else "${tens[t]} و ${under20[o]}"
        }
        if (n == 100) return "صد"
        return n.toFa()
    }
}
