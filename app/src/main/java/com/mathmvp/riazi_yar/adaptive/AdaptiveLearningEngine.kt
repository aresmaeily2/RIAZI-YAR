package com.mathmvp.riazi_yar.adaptive

import com.mathmvp.riazi_yar.data.*
import kotlin.math.max
import kotlin.math.roundToInt

enum class AdaptiveAction {
    CONTINUE_LESSON, SHOW_HINT, STEP_DOWN_DIFFICULTY, STEP_UP_DIFFICULTY,
    TRIGGER_REMEDIAL, ENTER_ASSESSMENT, SCHEDULE_FUTURE_REVIEW
}

data class Sm2ScheduleResult(
    val repetitionCount: Int,
    val intervalDays: Int,
    val easeFactor: Float
)

data class AdaptiveDecision(
    val updatedMastery: SkillMasteryEntity,
    val nextAction: AdaptiveAction,
    val errorCategory: MathErrorCategory?,
    val parentExplanationFa: String
)

class AdaptiveLearningEngine(private val dao: RiaziDao) {

    fun computeSm2Schedule(
        currentRepetitionCount: Int,
        currentIntervalDays: Int,
        easeFactor: Float,
        quality: Int
    ): Sm2ScheduleResult {
        val clampedQ = quality.coerceIn(0, 5)
        val newEase = max(
            1.3f,
            easeFactor + (0.1f - (5 - clampedQ) * (0.08f + (5 - clampedQ) * 0.02f))
        ).coerceAtMost(3.0f)

        return if (clampedQ < 3) {
            Sm2ScheduleResult(
                repetitionCount = 0,
                intervalDays = 1,
                easeFactor = newEase
            )
        } else {
            val nextRep = currentRepetitionCount + 1
            val nextInterval = when (nextRep) {
                1 -> 1
                2 -> 6
                else -> max(1, (currentIntervalDays * newEase).roundToInt())
            }
            Sm2ScheduleResult(
                repetitionCount = nextRep,
                intervalDays = nextInterval,
                easeFactor = newEase
            )
        }
    }

    suspend fun recordAttempt(
        profileId: String,
        lessonId: String,
        skillId: String,
        questionId: String,
        interactionType: String,
        isCorrect: Boolean,
        misconceptionCode: String? = null,
        hintsUsed: Int = 0,
        responseTimeMs: Long = 3000L,
        nowMs: Long = System.currentTimeMillis()
    ): AdaptiveDecision {
        val current = dao.getSkillMastery(profileId, skillId)
            ?: SkillMasteryEntity(profileId = profileId, skillId = skillId, lessonId = lessonId)
        val quality = when {
            isCorrect && hintsUsed == 0 -> 5
            isCorrect && hintsUsed == 1 -> 4
            isCorrect -> 3
            else -> 1
        }
        val delta = when {
            isCorrect && hintsUsed == 0 -> 0.14f
            isCorrect -> 0.08f
            else -> -0.10f
        }
        val newScore = (current.masteryScore + delta).coerceIn(0.0f, 1.0f)
        val newConsecErrors = if (isCorrect) 0 else current.consecutiveErrors + 1
        val sm2 = computeSm2Schedule(
            currentRepetitionCount = current.repetitionCount,
            currentIntervalDays = current.reviewIntervalDays,
            easeFactor = current.easeFactor,
            quality = quality
        )
        val nextReviewMs = if (isCorrect) {
            nowMs + sm2.intervalDays * 86_400_000L
        } else {
            nowMs
        }
        val needsRemedial = newConsecErrors >= 2 || (current.attemptsCount + 1 >= 3 && newScore < 0.50f)
        val difficulty = when {
            newScore < 0.45f -> "EASY"
            newScore < 0.80f -> "MEDIUM"
            else -> "CHALLENGE"
        }

        val updated = current.copy(
            profileId = profileId,
            masteryScore = newScore,
            attemptsCount = current.attemptsCount + 1,
            correctCount = current.correctCount + if (isCorrect) 1 else 0,
            wrongCount = current.wrongCount + if (!isCorrect) 1 else 0,
            totalResponseTimeMs = current.totalResponseTimeMs + responseTimeMs,
            hintsUsedTotal = current.hintsUsedTotal + hintsUsed,
            consecutiveErrors = newConsecErrors,
            repetitionCount = sm2.repetitionCount,
            easeFactor = sm2.easeFactor,
            reviewIntervalDays = sm2.intervalDays,
            nextReviewEpochMs = nextReviewMs,
            lastMisconceptionCode = if (isCorrect) null else misconceptionCode,
            difficultyLevel = difficulty,
            remedialRecommended = needsRemedial,
            updatedAtEpochMs = nowMs
        )

        val errCat = if (isCorrect) null else ErrorTaxonomy.classify(misconceptionCode)
        val action = when {
            needsRemedial -> AdaptiveAction.TRIGGER_REMEDIAL
            !isCorrect -> AdaptiveAction.SHOW_HINT
            newScore >= 0.85f -> AdaptiveAction.ENTER_ASSESSMENT
            newScore >= 0.65f -> AdaptiveAction.STEP_UP_DIFFICULTY
            else -> AdaptiveAction.CONTINUE_LESSON
        }

        val reasonFa = when {
            needsRemedial -> "نیاز به مرور فوری در «${errCat?.titleFa ?: "مفهوم"}»؛ راهبرد: ${errCat?.remedialStrategyFa ?: "تمرین جبرانی"}."
            !isCorrect -> "مرور تقویتی برای رفع «${errCat?.titleFa ?: "خطا"}»."
            newScore >= 0.85f -> "تسلط ${(newScore * 100).roundToInt()}٪؛ مرور بعدی طبق الگوریتم SM-2 در ${sm2.intervalDays} روز آینده."
            else -> "سطح فعلی: $difficulty (تسلط: ${(newScore * 100).roundToInt()}٪)."
        }

        val log = AttemptLogEntity(
            profileId = profileId,
            lessonId = lessonId,
            skillId = skillId,
            questionId = questionId,
            interactionType = interactionType,
            isCorrect = isCorrect,
            misconceptionCode = if (isCorrect) null else misconceptionCode,
            hintsUsed = hintsUsed,
            responseTimeMs = responseTimeMs,
            timestampEpochMs = nowMs
        )
        val reviewItem = ReviewQueueEntity(
            profileId = profileId,
            skillId = skillId,
            lessonId = lessonId,
            dueEpochMs = nextReviewMs,
            priorityReasonFa = reasonFa
        )
        val masteryAchievement = if (newScore >= 0.85f && current.masteryScore < 0.85f) {
            AchievementEntity(
                profileId = profileId,
                achievementId = "mastery_$skillId",
                titleFa = "تسلط پایدار در مهارت $skillId (درس $lessonId)",
                unlockedAtEpochMs = nowMs
            )
        } else null

        dao.recordAttemptTransaction(updated, log, reviewItem, masteryAchievement)

        return AdaptiveDecision(
            updatedMastery = updated,
            nextAction = action,
            errorCategory = errCat,
            parentExplanationFa = reasonFa
        )
    }

    companion object {
        fun evaluateLessonCompletion(
            existing: LessonProgressEntity?,
            profileId: String = DEFAULT_PROFILE_ID,
            lessonId: String,
            totalPracticeQuestions: Int,
            practiceAnsweredCount: Int,
            practiceCorrectCount: Int,
            examplesViewed: Boolean,
            guidedCompleted: Boolean,
            assessmentScorePercent: Int,
            passingThresholdPercent: Int = 80
        ): LessonProgressEntity {
            val safeTotal = totalPracticeQuestions.coerceAtLeast(1)
            val allPracticeDone = practiceAnsweredCount >= safeTotal
            val passedAssessment = assessmentScorePercent >= passingThresholdPercent
            val isFullyCompleted = examplesViewed && guidedCompleted && allPracticeDone && passedAssessment

            val stars = when {
                !passedAssessment -> 0
                isFullyCompleted && assessmentScorePercent >= 95 -> 3
                isFullyCompleted && assessmentScorePercent >= 85 -> 2
                passedAssessment -> 1
                else -> 0
            }

            return LessonProgressEntity(
                profileId = profileId,
                lessonId = lessonId,
                currentQuestionIndex = existing?.currentQuestionIndex ?: 0,
                totalQuestionsCount = safeTotal,
                practiceAnsweredCount = maxOf(existing?.practiceAnsweredCount ?: 0, practiceAnsweredCount),
                practiceCorrectCount = maxOf(existing?.practiceCorrectCount ?: 0, practiceCorrectCount),
                examplesViewed = (existing?.examplesViewed == true) || examplesViewed,
                guidedCompleted = (existing?.guidedCompleted == true) || guidedCompleted,
                assessmentScorePercent = maxOf(existing?.assessmentScorePercent ?: 0, assessmentScorePercent),
                assessmentPassed = (existing?.assessmentPassed == true) || passedAssessment,
                completed = (existing?.completed == true) || isFullyCompleted,
                starsEarned = maxOf(existing?.starsEarned ?: 0, stars),
                lastVisitedEpochMs = System.currentTimeMillis()
            )
        }
    }
}
