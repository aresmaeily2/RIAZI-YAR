package com.mathmvp.riazi_yar.adaptive

import com.mathmvp.riazi_yar.core.StudentNames
import com.mathmvp.riazi_yar.content.*
import com.mathmvp.riazi_yar.data.LessonProgressEntity
import com.mathmvp.riazi_yar.data.ReviewQueueEntity

data class PlacementRecommendation(
    val recommendedTerm: Int,
    val recommendedLessonId: String,
    val scoreOutOfSix: Int,
    val summaryFa: String
)

data class NextLessonSuggestion(
    val lessonId: String,
    val titleFa: String,
    val reasonFa: String
)

object PlacementDiagnosticEngine {

    fun buildDiagnosticQuestions(): List<PracticeQuestion> = listOf(
        PracticeQuestion(
            questionId = "DIAG-01",
            lessonId = "G1-L03",
            skillCode = "G1_SN03",
            section = "placement",
            difficulty = "easy",
            interactionType = "visual_multiple_choice",
            promptFa = "الگوی رنگی «🔴 🔵 🔴 🔵 🔴 ؟» با کدام شکل کامل می‌شود؟",
            options = listOf(
                QuestionOption("opt_1", "🔵 دایره آبی", 1),
                QuestionOption("opt_2", "🔴 دایره قرمز", 2),
                QuestionOption("opt_3", "🟩 مربع سبز", 3),
                QuestionOption("opt_4", "🔺 مثلث", 4)
            ),
            correctAnswer = CorrectAnswer(value = 1, optionId = "opt_1", canonicalForm = "opt_1")
        ),
        PracticeQuestion(
            questionId = "DIAG-02",
            lessonId = "G1-L11",
            skillCode = "G1_SN11",
            section = "placement",
            difficulty = "easy",
            interactionType = "visual_multiple_choice",
            promptFa = "در سبد اول ۲ سیب و در سبد دوم ۳ سیب داریم؛ حاصل \u2066۲ + ۳ = ؟\u2069 چند می‌شود؟",
            options = listOf(
                QuestionOption("opt_1", "۴ سیب", 4),
                QuestionOption("opt_2", "۵ سیب", 5),
                QuestionOption("opt_3", "۳ سیب", 3),
                QuestionOption("opt_4", "۶ سیب", 6)
            ),
            correctAnswer = CorrectAnswer(value = 5, optionId = "opt_2", canonicalForm = "opt_2")
        ),
        PracticeQuestion(
            questionId = "DIAG-03",
            lessonId = "G1-L15",
            skillCode = "G1_SN15",
            section = "placement",
            difficulty = "easy",
            interactionType = "visual_multiple_choice",
            promptFa = "از ۵ مداد رنگی، ۲ مداد را هدیه دادیم؛ حاصل \u2066۵ − ۲ = ؟\u2069 چند مداد است؟",
            options = listOf(
                QuestionOption("opt_1", "۲ مداد", 2),
                QuestionOption("opt_2", "۳ مداد", 3),
                QuestionOption("opt_3", "۴ مداد", 4),
                QuestionOption("opt_4", "۱ مداد", 1)
            ),
            correctAnswer = CorrectAnswer(value = 3, optionId = "opt_2", canonicalForm = "opt_2")
        ),
        PracticeQuestion(
            questionId = "DIAG-04",
            lessonId = "G1-L24",
            skillCode = "G1_SN24",
            section = "placement",
            difficulty = "medium",
            interactionType = "visual_multiple_choice",
            promptFa = "شکل هندسی «مثلث» چند ضلع و چند گوشه دارد؟",
            options = listOf(
                QuestionOption("opt_1", "۳ ضلع و ۳ گوشه", 3),
                QuestionOption("opt_2", "۴ ضلع و ۴ گوشه", 4),
                QuestionOption("opt_3", "بدون گوشه", 0),
                QuestionOption("opt_4", "۵ ضلع", 5)
            ),
            correctAnswer = CorrectAnswer(value = 3, optionId = "opt_1", canonicalForm = "opt_1")
        ),
        PracticeQuestion(
            questionId = "DIAG-05",
            lessonId = "G1-L29",
            skillCode = "G1_SN29",
            section = "placement",
            difficulty = "medium",
            interactionType = "visual_multiple_choice",
            promptFa = "عددی که از «۱ بسته ده‌تایی و ۴ یکی» ساخته شده کدام است؟ (\u2066۱۰ + ۴ = ؟\u2069)",
            options = listOf(
                QuestionOption("opt_1", "۱۴", 14),
                QuestionOption("opt_2", "۴۱", 41),
                QuestionOption("opt_3", "۱۱", 11),
                QuestionOption("opt_4", "۱۵", 15)
            ),
            correctAnswer = CorrectAnswer(value = 14, optionId = "opt_1", canonicalForm = "opt_1")
        ),
        PracticeQuestion(
            questionId = "DIAG-06",
            lessonId = "G1-L32",
            skillCode = "G1_SN32",
            section = "placement",
            difficulty = "challenge",
            interactionType = "visual_multiple_choice",
            promptFa = "با روش کامل کردن بسته ده‌تایی، حاصل \u2066۸ + ۵ = ؟\u2069 برابر کدام گزینه است؟",
            options = listOf(
                QuestionOption("opt_1", "۱۲", 12),
                QuestionOption("opt_2", "۱۳", 13),
                QuestionOption("opt_3", "۱۴", 14),
                QuestionOption("opt_4", "۱۵", 15)
            ),
            correctAnswer = CorrectAnswer(value = 13, optionId = "opt_2", canonicalForm = "opt_2")
        )
    )

    fun evaluatePlacement(correctFlags: List<Boolean>, studentName: String = StudentNames.NEUTRAL): PlacementRecommendation {
        val score = correctFlags.count { it }
        return when {
            score <= 1 -> PlacementRecommendation(
                recommendedTerm = 1,
                recommendedLessonId = "G1-L01",
                scoreOutOfSix = score,
                summaryFa = "${StudentNames.withHonorific(studentName, "عزیز")}، بهترین نقطه شروع برای تو «ترم اول — فصل ۱ (درس ۱: مقایسه و دسته‌بندی)» است تا پایه ریاضی را گام‌به‌گام بسازیم."
            )
            score == 2 -> PlacementRecommendation(
                recommendedTerm = 1,
                recommendedLessonId = "G1-L11",
                scoreOutOfSix = score,
                summaryFa = "${StudentNames.withHonorific(studentName, "جان")}، مفاهیم پایه را بلدی! پیشنهاد هانا شروع از «ترم اول — فصل ۳ (درس ۱۱: مفهوم جمع تا ۵)» است."
            )
            score == 3 -> PlacementRecommendation(
                recommendedTerm = 2,
                recommendedLessonId = "G1-L18",
                scoreOutOfSix = score,
                summaryFa = "آفرین $studentName! مهارت‌های ترم اول عالی است. مسیر پیشنهادی تو «ترم دوم — فصل ۴ (درس ۱۸: اعداد ۶ تا ۹)» است."
            )
            score == 4 -> PlacementRecommendation(
                recommendedTerm = 2,
                recommendedLessonId = "G1-L27",
                scoreOutOfSix = score,
                summaryFa = "فوق‌العاده است $studentName! پیشنهاد می‌شود از «ترم دوم — فصل ۶ (درس ۲۷: بسته ده‌تایی)» ادامه دهی."
            )
            else -> PlacementRecommendation(
                recommendedTerm = 3,
                recommendedLessonId = "G1-L32",
                scoreOutOfSix = score,
                summaryFa = "تبریک قهرمان $studentName! آماده ورود مستقیم به «ترم سوم — فصل ۷ (درس ۳۲: جمع با کامل کردن بسته ده‌تایی)» هستی."
            )
        }
    }

    fun recommendNextLesson(
        lessons: List<ManifestLessonEntry>,
        progressList: List<LessonProgressEntity>,
        dueReviews: List<ReviewQueueEntity>,
        placementLessonId: String?
    ): NextLessonSuggestion? {
        if (lessons.isEmpty()) return null
        // 1. Urgent due review takes pedagogical priority
        val urgent = dueReviews.firstOrNull()
        if (urgent != null) {
            val entry = lessons.find { it.lessonId == urgent.lessonId }
            if (entry != null) {
                return NextLessonSuggestion(
                    lessonId = entry.lessonId,
                    titleFa = entry.titleFa,
                    reasonFa = "مرور هوشمند سررسیدشده: ${urgent.priorityReasonFa}"
                )
            }
        }
        // 2. Any in-progress lesson
        val inProgress = progressList
            .filter { !it.completed && (it.practiceAnsweredCount > 0 || it.examplesViewed) }
            .maxByOrNull { it.lastVisitedEpochMs }
        if (inProgress != null) {
            val entry = lessons.find { it.lessonId == inProgress.lessonId }
            if (entry != null) {
                return NextLessonSuggestion(
                    lessonId = entry.lessonId,
                    titleFa = entry.titleFa,
                    reasonFa = "ادامه درسی که در حال یادگیری آن بودی"
                )
            }
        }
        // 3. Placement recommendation if not completed yet
        if (!placementLessonId.isNullOrBlank()) {
            val startIdx = lessons.indexOfFirst { it.lessonId == placementLessonId }.coerceAtLeast(0)
            val candidate = lessons.drop(startIdx).firstOrNull { l ->
                progressList.none { it.lessonId == l.lessonId && it.completed }
            }
            if (candidate != null) {
                return NextLessonSuggestion(
                    lessonId = candidate.lessonId,
                    titleFa = candidate.titleFa,
                    reasonFa = "بر اساس نتیجه آزمون تعیین سطح تو"
                )
            }
        }
        // 4. First uncompleted lesson sequentially
        val firstNext = lessons.firstOrNull { l ->
            progressList.none { it.lessonId == l.lessonId && it.completed }
        } ?: lessons.last()
        return NextLessonSuggestion(
            lessonId = firstNext.lessonId,
            titleFa = firstNext.titleFa,
            reasonFa = "گام بعدی در مسیر استاندارد پایه اول"
        )
    }
}
