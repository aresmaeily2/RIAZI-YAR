package com.mathmvp.riazi_yar.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContentManifest(
    @SerialName("package_name") val packageName: String,
    val version: String,
    @SerialName("total_lessons") val totalLessons: Int,
    @SerialName("total_json_files") val totalJsonFiles: Int,
    val lessons: List<ManifestLessonEntry>
)

@Serializable
data class ManifestLessonEntry(
    @SerialName("lesson_id") val lessonId: String,
    @SerialName("lesson_number") val lessonNumber: Int,
    @SerialName("chapter_number") val chapterNumber: Int,
    @SerialName("term_number") val termNumber: Int = when {
        chapterNumber <= 3 -> 1
        chapterNumber <= 6 -> 2
        else -> 3
    },
    @SerialName("skill_code") val skillCode: String = "",
    @SerialName("visual_model_type") val visualModelType: String = "counting_objects",
    @SerialName("title_fa") val titleFa: String
)

@Serializable
data class TermOverviewEntry(
    val term: Int,
    @SerialName("global_term_index") val globalTermIndex: Int,
    @SerialName("title_fa") val titleFa: String,
    val status: String,
    val chapters: List<Int> = emptyList(),
    @SerialName("lessons_count") val lessonsCount: Int = 0,
    @SerialName("lesson_range") val lessonRange: String = ""
)

@Serializable
data class GradeOverviewEntry(
    val grade: Int,
    @SerialName("title_fa") val titleFa: String,
    @SerialName("content_status") val contentStatus: String,
    @SerialName("is_playable") val isPlayable: Boolean = false,
    @SerialName("total_lessons") val totalLessons: Int = 0,
    @SerialName("honest_status_note_fa") val honestStatusNoteFa: String = "",
    val terms: List<TermOverviewEntry> = emptyList()
)

@Serializable
data class GradesCurriculumStructure(
    @SerialName("schema_version") val schemaVersion: String = "3.0.0",
    @SerialName("total_grades") val totalGrades: Int = 6,
    @SerialName("terms_per_grade") val termsPerGrade: Int = 3,
    @SerialName("total_terms") val totalTerms: Int = 18,
    val grades: List<GradeOverviewEntry> = emptyList()
)

@Serializable
data class LessonStatus(
    @SerialName("technical_validation") val technicalValidation: String,
    @SerialName("pedagogical_review") val pedagogicalReview: String,
    @SerialName("production_readiness") val productionReadiness: String,
    @SerialName("teacher_reviewer_id") val teacherReviewerId: String? = null
)

@Serializable
data class LessonSummary(
    @SerialName("key_concepts") val keyConcepts: List<String>,
    @SerialName("visual_takeaway") val visualTakeaway: String,
    @SerialName("parent_tip") val parentTip: String
)

@Serializable
data class ConceptDiscoverySection(
    @SerialName("discovery_id") val discoveryId: String = "",
    @SerialName("visual_model_type") val visualModelType: String = "counting_objects",
    @SerialName("story_prompt_fa") val storyPromptFa: String = "",
    @SerialName("visual_explanation_fa") val visualExplanationFa: String = "",
    @SerialName("discovery_steps_fa") val discoveryStepsFa: List<String> = emptyList(),
    @SerialName("visual_takeaway_fa") val visualTakeawayFa: String = ""
)

@Serializable
data class WorkedExample(
    @SerialName("example_id") val exampleId: String,
    @SerialName("prompt_fa") val promptFa: String,
    @SerialName("step_by_step_solution_fa") val stepsFa: List<String>,
    @SerialName("final_answer") val finalAnswer: String
)

@Serializable
data class QuestionOption(
    val id: String,
    @SerialName("label_fa") val labelFa: String,
    val value: Int? = null
)

/**
 * Per-question data for an interaction widget.
 *
 * Only target_value, items_count and criteria exist in every content file. The other fields are
 * optional overrides content authors may add; when they are absent the app derives the same
 * information from criteria and the prompt (see PayloadInterpreter).
 */
@Serializable
data class InteractionPayload(
    @SerialName("target_value") val targetValue: Int = 1,
    /** Size of the manipulative: counters in the pool, top of the number line, max weight/cubes/strokes. */
    @SerialName("items_count") val itemsCount: Int = 3,
    val criteria: String = "",
    /** Name of the object being counted/drawn, e.g. «برگ سبز». */
    @SerialName("object_fa") val objectFa: String? = null,
    /** Emoji to draw for the object, e.g. «🍃». */
    @SerialName("object_emoji") val objectEmoji: String? = null,
    /** Colour name of the drawn cells/objects, e.g. «نارنجی» (symmetry board, colour sorting). */
    val color: String? = null,
    /** Number line range. */
    @SerialName("min_value") val minValue: Int? = null,
    @SerialName("max_value") val maxValue: Int? = null,
    /** Tally builder: whether ready-made bundles of five may be used. */
    @SerialName("allow_bundles") val allowBundles: Boolean? = null,
    /** Place value: whether ten loose cubes must be grouped into a bundle to count as correct. */
    @SerialName("require_bundle") val requireBundle: Boolean? = null,
    /** Symmetry board: lit left cells, index = row * 2 + distance from the axis (0 = next to it). */
    @SerialName("left_cells") val leftCells: List<Int>? = null,
    /** Multiple-choice picture: "none" hides it; other values are hints for the renderer. */
    @SerialName("visual_type") val visualType: String? = null
)

@Serializable
data class CorrectAnswer(
    val value: Int? = null,
    @SerialName("option_id") val optionId: String? = null,
    @SerialName("canonical_form") val canonicalForm: String = ""
)

@Serializable
data class FeedbackPolicy(
    val mode: String = "IMMEDIATE",
    @SerialName("show_immediate_feedback") val showImmediateFeedback: Boolean = true,
    @SerialName("max_attempts") val maxAttempts: Int = 3,
    @SerialName("reveal_solution_after_attempt") val revealSolutionAfterAttempt: Int = 3,
    @SerialName("hint_on_first_error_fa") val hintOnFirstErrorFa: String = "",
    @SerialName("scaffolded_hint_fa") val scaffoldedHintFa: String = "",
    @SerialName("success_message_fa") val successMessageFa: String = "آفرین! پاسخ درست است.",
    @SerialName("post_submit_feedback_fa") val postSubmitFeedbackFa: String = ""
)

@Serializable
data class PracticeQuestion(
    @SerialName("question_id") val questionId: String,
    @SerialName("lesson_id") val lessonId: String,
    @SerialName("skill_code") val skillCode: String = "",
    val section: String = "independent_practice",
    val difficulty: String = "easy",
    @SerialName("interaction_type") val interactionType: String,
    @SerialName("prompt_fa") val promptFa: String,
    val options: List<QuestionOption> = emptyList(),
    @SerialName("interaction_payload") val payload: InteractionPayload = InteractionPayload(),
    @SerialName("correct_answer") val correctAnswer: CorrectAnswer,
    @SerialName("feedback_policy") val feedbackPolicy: FeedbackPolicy = FeedbackPolicy()
)

@Serializable
data class RemedialQuestion(
    @SerialName("question_id") val questionId: String,
    @SerialName("lesson_id") val lessonId: String,
    @SerialName("skill_code") val skillCode: String = "",
    @SerialName("target_misconception_code") val targetMisconceptionCode: String,
    @SerialName("interaction_type") val interactionType: String,
    @SerialName("prompt_fa") val promptFa: String,
    val options: List<QuestionOption> = emptyList(),
    @SerialName("interaction_payload") val payload: InteractionPayload = InteractionPayload(),
    @SerialName("correct_answer") val correctAnswer: CorrectAnswer,
    @SerialName("feedback_policy") val feedbackPolicy: FeedbackPolicy
) {
    fun toPracticeQuestion(): PracticeQuestion = PracticeQuestion(
        questionId = questionId,
        lessonId = lessonId,
        skillCode = skillCode,
        section = "remedial_practice",
        difficulty = "easy",
        interactionType = interactionType,
        promptFa = promptFa,
        options = options,
        payload = payload,
        correctAnswer = correctAnswer,
        feedbackPolicy = feedbackPolicy
    )
}

@Serializable
data class RemedialBank(
    @SerialName("lesson_id") val lessonId: String,
    @SerialName("actual_count") val actualCount: Int,
    val questions: List<RemedialQuestion>
)

@Serializable
data class AssessmentBank(
    @SerialName("lesson_id") val lessonId: String,
    @SerialName("actual_count") val actualCount: Int,
    @SerialName("passing_score_percent") val passingScorePercent: Int = 80,
    @SerialName("feedback_display_policy") val feedbackDisplayPolicy: String,
    val questions: List<PracticeQuestion>
)

@Serializable
data class LessonContentV2(
    @SerialName("lesson_id") val lessonId: String,
    @SerialName("lesson_number") val lessonNumber: Int,
    @SerialName("chapter_number") val chapterNumber: Int,
    @SerialName("term_number") val termNumber: Int = when {
        chapterNumber <= 3 -> 1
        chapterNumber <= 6 -> 2
        else -> 3
    },
    @SerialName("title_fa") val titleFa: String,
    @SerialName("skill_code") val skillCode: String = "",
    @SerialName("visual_model_type") val visualModelType: String = "counting_objects",
    @SerialName("hana_pose") val hanaPose: String = "hana_explaining",
    @SerialName("learning_objectives_fa") val learningObjectivesFa: List<String> = emptyList(),
    @SerialName("prerequisites_fa") val prerequisitesFa: List<String> = emptyList(),
    @SerialName("warm_up_story_fa") val warmUpStoryFa: String = "",
    @SerialName("concept_discovery") val conceptDiscovery: ConceptDiscoverySection = ConceptDiscoverySection(),
    val status: LessonStatus,
    @SerialName("lesson_summary") val lessonSummary: LessonSummary,
    @SerialName("worked_examples") val workedExamples: List<WorkedExample>,
    @SerialName("guided_activities") val guidedActivities: List<PracticeQuestion> = emptyList(),
    @SerialName("independent_practice_questions") val independentPracticeQuestions: List<PracticeQuestion>,
    @SerialName("remedial_questions_ref") val remedialQuestionsRef: String,
    @SerialName("assessment_questions_ref") val assessmentQuestionsRef: String
)
