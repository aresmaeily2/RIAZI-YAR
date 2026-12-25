package com.mathmvp.riazi_yar.viewmodel

import com.mathmvp.riazi_yar.core.PersianUtils.toFa
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mathmvp.riazi_yar.adaptive.AdaptiveDecision
import com.mathmvp.riazi_yar.adaptive.AdaptiveLearningEngine
import com.mathmvp.riazi_yar.adaptive.NextLessonSuggestion
import com.mathmvp.riazi_yar.adaptive.PlacementDiagnosticEngine
import com.mathmvp.riazi_yar.adaptive.PlacementRecommendation
import com.mathmvp.riazi_yar.content.*
import com.mathmvp.riazi_yar.data.*
import com.mathmvp.riazi_yar.settings.AppSettings
import com.mathmvp.riazi_yar.settings.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class RiaziViewModel(
    private val contentRepo: ContentRepository,
    private val adaptiveEngine: AdaptiveLearningEngine,
    private val dao: RiaziDao,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    private val _manifestState = MutableStateFlow<UiState<ContentManifest>>(UiState.Loading)
    val manifestState: StateFlow<UiState<ContentManifest>> = _manifestState.asStateFlow()

    private val _gradesStructureState = MutableStateFlow<UiState<GradesCurriculumStructure>>(UiState.Loading)
    val gradesStructureState: StateFlow<UiState<GradesCurriculumStructure>> = _gradesStructureState.asStateFlow()

    val settings: StateFlow<AppSettings> =
        prefsRepo.settingsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val activeProfileId: StateFlow<String> =
        settings.map { it.activeProfileId }.distinctUntilChanged()
            .stateIn(viewModelScope, SharingStarted.Eagerly, DEFAULT_PROFILE_ID)

    val profiles: StateFlow<List<StudentProfileEntity>> =
        dao.observeProfiles().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProfile: StateFlow<StudentProfileEntity> =
        combine(profiles, activeProfileId) { list, activeId ->
            list.find { it.profileId == activeId }
                ?: list.firstOrNull()
                ?: StudentProfileEntity(profileId = DEFAULT_PROFILE_ID, name = DEFAULT_STUDENT_NAME)
        }.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            StudentProfileEntity(profileId = DEFAULT_PROFILE_ID, name = DEFAULT_STUDENT_NAME)
        )

    val masteryList: StateFlow<List<SkillMasteryEntity>> =
        activeProfileId.flatMapLatest { pid -> dao.observeAllMastery(pid) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lessonProgressList: StateFlow<List<LessonProgressEntity>> =
        activeProfileId.flatMapLatest { pid -> dao.observeLessonProgress(pid) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dueReviews: StateFlow<List<ReviewQueueEntity>> =
        activeProfileId.flatMapLatest { pid -> dao.observeDueReviews(pid, System.currentTimeMillis()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> =
        activeProfileId.flatMapLatest { pid -> dao.observeAchievements(pid) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val nextLessonSuggestion: StateFlow<NextLessonSuggestion?> =
        combine(manifestState, lessonProgressList, dueReviews, activeProfile) { mState, prog, reviews, prof ->
            val lessons = (mState as? UiState.Success)?.data?.lessons.orEmpty()
            PlacementDiagnosticEngine.recommendNextLesson(lessons, prog, reviews, prof.placementRecommendedLessonId)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _lastDecision = MutableStateFlow<AdaptiveDecision?>(null)
    val lastDecision: StateFlow<AdaptiveDecision?> = _lastDecision.asStateFlow()

    init {
        ensureDefaultHanaProfile()
        retryLoadManifest()
    }

    private fun ensureDefaultHanaProfile() {
        viewModelScope.launch {
            val all = dao.getAllProfiles()
            if (all.isEmpty()) {
                dao.upsertProfile(
                    StudentProfileEntity(
                        profileId = DEFAULT_PROFILE_ID,
                        name = DEFAULT_STUDENT_NAME,
                        avatarPose = "hana_happy_welcome",
                        selectedGrade = 1,
                        selectedTerm = 1
                    )
                )
            }
        }
    }

    fun retryLoadManifest() {
        _manifestState.value = UiState.Loading
        _gradesStructureState.value = UiState.Loading
        viewModelScope.launch {
            runCatching { contentRepo.loadManifest() }
                .onSuccess { _manifestState.value = UiState.Success(it) }
                .onFailure { _manifestState.value = UiState.Error(it.message ?: "خطا در بارگذاری محتوای V3") }
            runCatching { contentRepo.loadGradesStructure() }
                .onSuccess { _gradesStructureState.value = UiState.Success(it) }
                .onFailure { _gradesStructureState.value = UiState.Error(it.message ?: "خطا در بارگذاری ساختار پایه‌ها") }
        }
    }

    fun updateActiveProfileName(newName: String) {
        val clean = newName.trim().ifBlank { DEFAULT_STUDENT_NAME }
        viewModelScope.launch {
            val cur = activeProfile.value
            dao.upsertProfile(cur.copy(name = clean))
        }
    }

    fun createAndSwitchProfile(name: String, avatarPose: String = "hana_happy_welcome") {
        val clean = name.trim().ifBlank { DEFAULT_STUDENT_NAME }
        viewModelScope.launch {
            val pid = "profile_${UUID.randomUUID().toString().take(8)}"
            dao.upsertProfile(
                StudentProfileEntity(
                    profileId = pid,
                    name = clean,
                    avatarPose = avatarPose,
                    selectedGrade = 1,
                    selectedTerm = 1,
                    createdAtEpochMs = System.currentTimeMillis()
                )
            )
            prefsRepo.setActiveProfileId(pid)
        }
    }

    fun switchProfile(profileId: String) {
        viewModelScope.launch {
            if (dao.getProfile(profileId) != null) {
                prefsRepo.setActiveProfileId(profileId)
            }
        }
    }

    fun savePlacementOutcome(recommendation: PlacementRecommendation) {
        viewModelScope.launch {
            val cur = activeProfile.value
            dao.upsertProfile(
                cur.copy(
                    selectedTerm = recommendation.recommendedTerm,
                    placementRecommendedLessonId = recommendation.recommendedLessonId
                )
            )
        }
    }

    suspend fun loadLessonState(lessonId: String): UiState<LessonContentV2> =
        runCatching { UiState.Success(contentRepo.loadLesson(lessonId)) }
            .getOrElse { UiState.Error(it.message ?: "خطا در بارگذاری درس $lessonId") }

    suspend fun loadRemedialState(lesson: LessonContentV2): UiState<RemedialBank> =
        runCatching { UiState.Success(contentRepo.loadRemedial(lesson)) }
            .getOrElse { UiState.Error(it.message ?: "خطا در بارگذاری تمرین جبرانی") }

    suspend fun loadAssessmentState(lesson: LessonContentV2): UiState<AssessmentBank> =
        runCatching { UiState.Success(contentRepo.loadAssessment(lesson)) }
            .getOrElse { UiState.Error(it.message ?: "خطا در بارگذاری سنجش پایانی") }

    suspend fun getOrInitLessonProgress(lessonId: String, totalQuestions: Int): LessonProgressEntity {
        val pid = activeProfileId.value
        val existing = dao.getLessonProgress(pid, lessonId)
        if (existing != null) return existing
        val initial = LessonProgressEntity(
            profileId = pid,
            lessonId = lessonId,
            totalQuestionsCount = totalQuestions
        )
        dao.upsertLessonProgress(initial)
        return initial
    }

    fun markExamplesViewed(lessonId: String, totalQuestions: Int) {
        viewModelScope.launch {
            val cur = getOrInitLessonProgress(lessonId, totalQuestions)
            dao.upsertLessonProgress(cur.copy(examplesViewed = true, lastVisitedEpochMs = System.currentTimeMillis()))
        }
    }

    fun markGuidedActivityCompleted(lessonId: String, totalQuestions: Int) {
        viewModelScope.launch {
            val cur = getOrInitLessonProgress(lessonId, totalQuestions)
            dao.upsertLessonProgress(cur.copy(guidedCompleted = true, lastVisitedEpochMs = System.currentTimeMillis()))
        }
    }

    fun submitAnswer(
        lessonId: String,
        skillCode: String,
        questionId: String,
        interactionType: String,
        isCorrect: Boolean,
        misconceptionCode: String?,
        hintsUsed: Int,
        questionIndex: Int = 0,
        totalQuestions: Int = 0,
        isIndependentPractice: Boolean = true
    ) {
        viewModelScope.launch {
            val pid = activeProfileId.value
            val resolvedSkillId = if (skillCode.isNotBlank()) {
                "${skillCode}_${interactionType}"
            } else {
                "SKILL_${lessonId}_$interactionType"
            }
            _lastDecision.value = adaptiveEngine.recordAttempt(
                profileId = pid,
                lessonId = lessonId,
                skillId = resolvedSkillId,
                questionId = questionId,
                interactionType = interactionType,
                isCorrect = isCorrect,
                misconceptionCode = misconceptionCode,
                hintsUsed = hintsUsed
            )
            if (isIndependentPractice && totalQuestions > 0) {
                val cur = getOrInitLessonProgress(lessonId, totalQuestions)
                val p = PracticeProgressRules.afterAnswer(
                    currentIndex = cur.currentQuestionIndex,
                    answered = cur.practiceAnsweredCount,
                    correct = cur.practiceCorrectCount,
                    questionIndex = questionIndex,
                    totalQuestions = totalQuestions,
                    isCorrect = isCorrect
                )
                val nextIndex = p.nextIndex
                val newAnswered = p.answered
                val newCorrect = p.correct
                dao.upsertLessonProgress(
                    cur.copy(
                        currentQuestionIndex = nextIndex,
                        totalQuestionsCount = totalQuestions,
                        practiceAnsweredCount = newAnswered,
                        practiceCorrectCount = newCorrect,
                        lastVisitedEpochMs = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun recordAssessmentAndEvaluateCompletion(
        lessonId: String,
        totalPracticeQuestions: Int,
        assessmentCorrectCount: Int,
        assessmentTotalCount: Int,
        passingThresholdPercent: Int = 80
    ) {
        viewModelScope.launch {
            val pid = activeProfileId.value
            val existing = getOrInitLessonProgress(lessonId, totalPracticeQuestions)
            val scorePct = if (assessmentTotalCount > 0) {
                ((assessmentCorrectCount * 100f) / assessmentTotalCount.toFloat()).toInt()
            } else 0
            val updated = AdaptiveLearningEngine.evaluateLessonCompletion(
                existing = existing,
                profileId = pid,
                lessonId = lessonId,
                totalPracticeQuestions = totalPracticeQuestions,
                practiceAnsweredCount = existing.practiceAnsweredCount,
                practiceCorrectCount = existing.practiceCorrectCount,
                examplesViewed = existing.examplesViewed,
                guidedCompleted = existing.guidedCompleted,
                assessmentScorePercent = scorePct,
                passingThresholdPercent = passingThresholdPercent
            )
            dao.upsertLessonProgress(updated)
            if (updated.completed) {
                dao.insertAchievement(
                    AchievementEntity(
                        profileId = pid,
                        achievementId = "lesson_done_$lessonId",
                        titleFa = "درس ${lessonId.removePrefix("G1-L").toIntOrNull()?.toFa() ?: lessonId} تمام شد با ${updated.starsEarned.toFa()} ستاره (آزمون: ${scorePct.toFa()}٪)",
                        unlockedAtEpochMs = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun updateSettings(newSettings: AppSettings) {
        viewModelScope.launch { prefsRepo.update(newSettings) }
    }

    fun resetAllChildProgress() {
        viewModelScope.launch { dao.resetProfileData(activeProfileId.value) }
    }
}

class RiaziViewModelFactory(
    private val contentRepo: ContentRepository,
    private val adaptiveEngine: AdaptiveLearningEngine,
    private val dao: RiaziDao,
    private val prefsRepo: UserPreferencesRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        RiaziViewModel(contentRepo, adaptiveEngine, dao, prefsRepo) as T
}

/**
 * Practice progress now that the child may jump to any question with the step navigator:
 * «answered» only grows along the unbroken run of questions solved from the start, so jumping ahead and
 * solving question 20 does not pretend that questions 1–19 were done (completion and stars stay honest).
 */
object PracticeProgressRules {
    data class Result(val nextIndex: Int, val answered: Int, val correct: Int)

    fun afterAnswer(
        currentIndex: Int,
        answered: Int,
        correct: Int,
        questionIndex: Int,
        totalQuestions: Int,
        isCorrect: Boolean
    ): Result {
        if (!isCorrect || totalQuestions <= 0) return Result(currentIndex, answered, correct)
        val inRun = questionIndex <= answered
        val newAnswered = if (inRun) maxOf(answered, questionIndex + 1).coerceAtMost(totalQuestions) else answered
        val newCorrect = if (inRun) maxOf(correct, questionIndex + 1).coerceAtMost(totalQuestions) else correct
        val next = (questionIndex + 1).coerceAtMost(totalQuestions - 1)
        return Result(next, newAnswered, newCorrect)
    }
}
