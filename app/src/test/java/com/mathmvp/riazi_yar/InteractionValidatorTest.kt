package com.mathmvp.riazi_yar

import com.mathmvp.riazi_yar.adaptive.*
import com.mathmvp.riazi_yar.audio.*
import com.mathmvp.riazi_yar.content.*
import com.mathmvp.riazi_yar.core.PersianMathFormatter
import com.mathmvp.riazi_yar.core.PersianUtils
import com.mathmvp.riazi_yar.data.*
import com.mathmvp.riazi_yar.ui.interactions.InteractionValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import java.io.File

private class FakeTtsBackend(
    override var isPersianSupported: Boolean = true,
    override var engineStatus: TtsEngineStatus = TtsEngineStatus.READY_FA
) : TtsBackend {
    var rate: Float = 0.9f
    var stopCalls: Int = 0
    val spokenHistory = mutableListOf<List<String>>()
    var lastStartCallback: ((Int) -> Unit)? = null
    var lastDoneCallback: (() -> Unit)? = null

    override fun setSpeechRate(rate: Float) { this.rate = rate }

    override fun speakQueue(
        chunks: List<String>,
        startIndex: Int,
        onChunkStarted: (Int) -> Unit,
        onAllCompleted: () -> Unit,
        onError: (String) -> Unit
    ): Boolean {
        if (!isPersianSupported) return false
        spokenHistory.add(chunks.subList(startIndex, chunks.size))
        lastStartCallback = onChunkStarted
        lastDoneCallback = onAllCompleted
        onChunkStarted(startIndex)
        return true
    }

    override fun stopNow() { stopCalls++ }
    override fun shutdown() {}
}

private class InMemoryProfileScopedDao : RiaziDao {
    private val profilesFlow = MutableStateFlow<List<StudentProfileEntity>>(emptyList())
    private val masteryFlow = MutableStateFlow<List<SkillMasteryEntity>>(emptyList())
    private val progressFlow = MutableStateFlow<List<LessonProgressEntity>>(emptyList())
    private val reviewFlow = MutableStateFlow<List<ReviewQueueEntity>>(emptyList())
    private val achFlow = MutableStateFlow<List<AchievementEntity>>(emptyList())
    val logs = mutableListOf<AttemptLogEntity>()

    override fun observeProfiles(): Flow<List<StudentProfileEntity>> = profilesFlow
    override suspend fun getAllProfiles(): List<StudentProfileEntity> = profilesFlow.value
    override suspend fun getProfile(profileId: String): StudentProfileEntity? =
        profilesFlow.value.find { it.profileId == profileId }

    override suspend fun upsertProfile(profile: StudentProfileEntity) {
        profilesFlow.value = profilesFlow.value.filterNot { it.profileId == profile.profileId } + profile
    }

    override fun observeAllMastery(profileId: String): Flow<List<SkillMasteryEntity>> =
        masteryFlow.map { list -> list.filter { it.profileId == profileId } }

    override suspend fun getSkillMastery(profileId: String, skillId: String): SkillMasteryEntity? =
        masteryFlow.value.find { it.profileId == profileId && it.skillId == skillId }

    override suspend fun upsertSkillMastery(entity: SkillMasteryEntity) {
        masteryFlow.value = masteryFlow.value.filterNot {
            it.profileId == entity.profileId && it.skillId == entity.skillId
        } + entity
    }

    override suspend fun insertAttemptLog(log: AttemptLogEntity) { logs.add(log) }

    override fun observeLessonProgress(profileId: String): Flow<List<LessonProgressEntity>> =
        progressFlow.map { list -> list.filter { it.profileId == profileId } }

    override suspend fun getLessonProgress(profileId: String, lessonId: String): LessonProgressEntity? =
        progressFlow.value.find { it.profileId == profileId && it.lessonId == lessonId }

    override suspend fun upsertLessonProgress(progress: LessonProgressEntity) {
        progressFlow.value = progressFlow.value.filterNot {
            it.profileId == progress.profileId && it.lessonId == progress.lessonId
        } + progress
    }

    override fun observeDueReviews(profileId: String, nowMs: Long): Flow<List<ReviewQueueEntity>> =
        reviewFlow.map { list -> list.filter { it.profileId == profileId && it.dueEpochMs <= nowMs } }

    override suspend fun upsertReviewQueue(item: ReviewQueueEntity) {
        reviewFlow.value = reviewFlow.value.filterNot {
            it.profileId == item.profileId && it.skillId == item.skillId
        } + item
    }

    override fun observeAchievements(profileId: String): Flow<List<AchievementEntity>> =
        achFlow.map { list -> list.filter { it.profileId == profileId } }

    override suspend fun insertAchievement(achievement: AchievementEntity) {
        if (achFlow.value.none { it.profileId == achievement.profileId && it.achievementId == achievement.achievementId }) {
            achFlow.value = achFlow.value + achievement
        }
    }

    override suspend fun insertSession(session: LearningSessionEntity): Long = 1L

    override suspend fun clearMasteryForProfile(profileId: String) {
        masteryFlow.value = masteryFlow.value.filterNot { it.profileId == profileId }
    }
    override suspend fun clearAttemptLogsForProfile(profileId: String) {
        logs.removeAll { it.profileId == profileId }
    }
    override suspend fun clearLessonProgressForProfile(profileId: String) {
        progressFlow.value = progressFlow.value.filterNot { it.profileId == profileId }
    }
    override suspend fun clearReviewsForProfile(profileId: String) {
        reviewFlow.value = reviewFlow.value.filterNot { it.profileId == profileId }
    }
    override suspend fun clearAchievementsForProfile(profileId: String) {
        achFlow.value = achFlow.value.filterNot { it.profileId == profileId }
    }
}

class InteractionValidatorTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun resolveContentDir(): File {
        val candidates = listOf(
            File("src/main/assets/content_v2"),
            File("app/src/main/assets/content_v2")
        )
        return candidates.first { it.exists() }
    }

    private fun resolveResDir(): File {
        val candidates = listOf(
            File("src/main/res"),
            File("app/src/main/res")
        )
        return candidates.first { it.exists() }
    }

    @Test
    fun allNineInteractiveTools_validateCorrectlyAndDetectMisconceptions() {
        assertTrue(InteractionValidator.validateDragCount(5, 5).isCorrect)
        assertEquals("OVERCOUNT_BY_ONE", InteractionValidator.validateDragCount(6, 5).misconceptionCode)

        assertTrue(InteractionValidator.validateNumberLine(13, 13).isCorrect)
        assertEquals("COUNTING_START_NODE", InteractionValidator.validateNumberLine(12, 13).misconceptionCode)

        assertTrue(InteractionValidator.validateTallyMarks(2, 3, 13).isCorrect)
        assertEquals("UNBUNDLED_FIVE", InteractionValidator.validateTallyMarks(1, 8, 13).misconceptionCode)

        assertTrue(InteractionValidator.validateBalanceScale(10, 10).isCorrect)
        assertEquals("OFF_BY_ONE_BALANCE", InteractionValidator.validateBalanceScale(9, 10).misconceptionCode)

        assertTrue(InteractionValidator.validateGeometryBuilder(3, 3, isSymmetry = false).isCorrect)
        assertEquals("SYMMETRY_REVERSAL", InteractionValidator.validateGeometryBuilder(2, 3, isSymmetry = true).misconceptionCode)

        assertTrue(InteractionValidator.validateAnalogClock(7, 7).isCorrect)
        assertEquals("HAND_ROLE_SWAP", InteractionValidator.validateAnalogClock(12, 7).misconceptionCode)

        assertTrue(InteractionValidator.validatePlaceValueBlocks(1, 4, 14).isCorrect)
        assertEquals("BUNDLE_COUNTED_AS_ONE", InteractionValidator.validatePlaceValueBlocks(1, 13, 14).misconceptionCode)

        assertTrue(InteractionValidator.validateFractionModel(1, 2, 2, 4).isCorrect)
        assertFalse(InteractionValidator.validateFractionModel(1, 3, 1, 2).isCorrect)

        val opt = QuestionOption("opt_2", "۱۳", 13)
        assertTrue(InteractionValidator.validateOptionSelection(opt, CorrectAnswer(13, "opt_2", "opt_2")).isCorrect)
    }

    @Test
    fun persianMathFormatter_enforcesLtrBiDiIsolationAcrossAllOperations() {
        val sub = PersianMathFormatter.formatForUi("حاصل 13 - 6 = 7 است.")
        assertTrue("Must contain LRI..PDI isolated subtraction", sub.contains("\u2066۱۳ − ۶ = ۷\u2069"))

        val add = PersianMathFormatter.formatForUi("جمع: 8 + 5 = 13")
        assertTrue(add.contains("\u2066۸ + ۵ = ۱۳\u2069"))

        val mul = PersianMathFormatter.formatForUi("ضرب: 3 * 4 = 12")
        assertTrue(mul.contains("\u2066۳ × ۴ = ۱۲\u2069"))

        val div = PersianMathFormatter.formatForUi("تقسیم: 12 / 3 = 4")
        assertTrue(div.contains("\u2066۱۲ ÷ ۳ = ۴\u2069"))

        val cmp = PersianMathFormatter.formatForUi("مقایسه: 9 > 4 و 2 < 7")
        assertTrue(cmp.contains("\u2066۹ > ۴\u2069"))
        assertTrue(cmp.contains("\u2066۲ < ۷\u2069"))

        val multiOp = PersianMathFormatter.formatForUi("چندعملگری: 8 + 5 - 3 = 10")
        assertTrue(multiOp.contains("\u2066۸ + ۵ − ۳ = ۱۰\u2069"))

        val spoken = PersianMathFormatter.toSpokenPersian("سلام {{STUDENT_NAME}}! حاصل 13 - 6 = 7 است.", "هانا")
        assertEquals("سلام هانا! حاصل سیزده منهای شش مساوی هفت است.", spoken)
    }

    @Test
    fun audioEngine_supportsPlayPauseResumeStopRepeatAntiOverlapAndFallback() {
        val fake = FakeTtsBackend(isPersianSupported = true, engineStatus = TtsEngineStatus.READY_FA)
        val engine = AudioEngine(fake)

        assertTrue(engine.speak("جمله اول برای {{STUDENT_NAME}}. حاصل 13 - 6 = 7 است.", "هانا"))
        assertEquals(AudioPlaybackState.SPEAKING, engine.playbackState.value)
        assertTrue(engine.lastSpokenPreview.value.contains("سیزده منهای شش مساوی هفت"))

        // Anti-overlap: speaking a second phrase flushes previous immediately
        val prevStops = fake.stopCalls
        assertTrue(engine.speakFeedback(true, "پاسخ درست است. گام بعدی را ببین.", "سارا"))
        assertTrue(fake.stopCalls > prevStops)
        assertTrue(engine.lastSpokenPreview.value.contains("سارا"))

        // Pause and resume
        fake.lastStartCallback?.invoke(1)
        assertTrue(engine.pause())
        assertEquals(AudioPlaybackState.PAUSED, engine.playbackState.value)
        assertTrue(engine.resume())
        assertEquals(AudioPlaybackState.SPEAKING, engine.playbackState.value)

        // Repeat and stop
        assertTrue(engine.repeatLast())
        engine.stop()
        assertEquals(AudioPlaybackState.STOPPED, engine.playbackState.value)

        // Fallback when device lacks Persian TTS
        val noTtsEngine = AudioEngine(FakeTtsBackend(isPersianSupported = false, engineStatus = TtsEngineStatus.FALLBACK_TEXT_ONLY))
        assertFalse(noTtsEngine.speak("تست بدون موتور صوتی", "Ali"))
        assertEquals(TtsEngineStatus.FALLBACK_TEXT_ONLY, noTtsEngine.status.value)
        assertTrue(noTtsEngine.lastSpokenPreview.value.contains("تست بدون موتور صوتی"))
    }

    @Test
    fun multiProfileIsolation_defaultHanaEditablePersianEnglishAndZeroCrossContamination() = runBlocking {
        val dao = InMemoryProfileScopedDao()
        val adaptive = AdaptiveLearningEngine(dao)

        // 1. Default profile has no name yet (the UI then says «دوست من», never the mascot's name)
        val defaultProfile = StudentProfileEntity()
        assertEquals("", defaultProfile.name)
        assertEquals("دوست من", com.mathmvp.riazi_yar.core.StudentNames.display(defaultProfile.name, defaultProfile.profileId))
        dao.upsertProfile(defaultProfile)

        // 2. Edit name (Persian and English)
        dao.upsertProfile(defaultProfile.copy(name = "هانا رضایی"))
        assertEquals("هانا رضایی", dao.getProfile(DEFAULT_PROFILE_ID)?.name)
        dao.upsertProfile(defaultProfile.copy(name = "Hana"))
        assertEquals("Hana", dao.getProfile(DEFAULT_PROFILE_ID)?.name)

        // 3. Create second profile "امیر" and verify isolated progress/mastery
        val secondId = "profile_amir"
        dao.upsertProfile(StudentProfileEntity(profileId = secondId, name = "امیر"))

        adaptive.recordAttempt(
            profileId = DEFAULT_PROFILE_ID,
            lessonId = "G1-L15",
            skillId = "G1_SN15",
            questionId = "G1-L15-IND-01",
            interactionType = "number_line_jump",
            isCorrect = true
        )
        dao.upsertLessonProgress(LessonProgressEntity(profileId = DEFAULT_PROFILE_ID, lessonId = "G1-L15", practiceAnsweredCount = 10, completed = true, starsEarned = 3))

        // Verify Hana has mastery & completed lesson, while Amir has clean slate
        assertNotNull(dao.getSkillMastery(DEFAULT_PROFILE_ID, "G1_SN15"))
        assertNull(dao.getSkillMastery(secondId, "G1_SN15"))
        assertTrue(dao.getLessonProgress(DEFAULT_PROFILE_ID, "G1-L15")?.completed == true)
        assertNull(dao.getLessonProgress(secondId, "G1-L15"))
    }

    @Test
    fun grades1To6StructureAndPlacementEngine_honestStatusAndAccurateRouting() {
        val contentDir = resolveContentDir()
        val structure = json.decodeFromString<GradesCurriculumStructure>(
            File(contentDir, "GRADES_CURRICULUM_STRUCTURE.json").readText()
        )
        assertEquals(6, structure.grades.size)
        assertEquals(18, structure.totalTerms)
        assertEquals(18, structure.grades.sumOf { it.terms.size })

        val grade1 = structure.grades.first { it.grade == 1 }
        assertTrue(grade1.isPlayable)
        assertEquals("COMPLETE_AUDITED", grade1.contentStatus)
        assertEquals(39, grade1.totalLessons)

        // Grades 2..6 must be honestly marked STRUCTURE_READY_CONTENT_PLANNED with 0 fake lessons
        for (g in structure.grades.filter { it.grade > 1 }) {
            assertFalse(g.isPlayable)
            assertEquals("STRUCTURE_READY_CONTENT_PLANNED", g.contentStatus)
            assertEquals(0, g.totalLessons)
        }

        assertEquals("G1-L01", PlacementDiagnosticEngine.evaluatePlacement(listOf(false, false, false, false, false, false)).recommendedLessonId)
        assertEquals("G1-L18", PlacementDiagnosticEngine.evaluatePlacement(listOf(true, true, true, false, false, false)).recommendedLessonId)
        assertEquals("G1-L32", PlacementDiagnosticEngine.evaluatePlacement(listOf(true, true, true, true, true, true)).recommendedLessonId)
    }

    @Test
    fun all39LessonsAnd247JsonFiles_passPedagogicalSemanticUniquenessAndSixTargetLessonAudit() {
        val contentDir = resolveContentDir()
        val manifest = json.decodeFromString<ContentManifest>(File(contentDir, "CONTENT_MANIFEST.json").readText())
        assertEquals(39, manifest.totalLessons)
        assertEquals(39, manifest.lessons.size)

        val actualJsonFiles = contentDir.walkTopDown().filter { it.isFile && it.extension == "json" }.count()
        assertEquals("Manifest total_json_files must match real disk count", actualJsonFiles, manifest.totalJsonFiles)

        val supportedTypes = setOf(
            "drag_and_drop_count", "number_line_jump", "tally_mark_builder",
            "pattern_completer", "balance_scale_equation", "visual_multiple_choice",
            "geometry_shape_builder", "analog_clock_setter", "place_value_blocks"
        )

        val skillCodesSeen = mutableSetOf<String>()
        for (entry in manifest.lessons) {
            val lesson = json.decodeFromString<LessonContentV2>(
                File(contentDir, "lessons/${entry.lessonId}_lesson.json").readText()
            )
            val rem = json.decodeFromString<RemedialBank>(File(contentDir, lesson.remedialQuestionsRef).readText())
            val asm = json.decodeFromString<AssessmentBank>(File(contentDir, lesson.assessmentQuestionsRef).readText())

            assertTrue("Skill code must be unique per lesson: ${lesson.skillCode}", skillCodesSeen.add(lesson.skillCode))
            assertTrue("Visual model must be non-blank", lesson.visualModelType.isNotBlank())
            assertEquals(3, lesson.workedExamples.size)
            assertEquals(3, lesson.guidedActivities.size)
            assertEquals(30, lesson.independentPracticeQuestions.size)
            assertEquals(5, rem.questions.size)
            assertEquals(5, asm.questions.size)

            // Semantic uniqueness: all 46 prompts across the lesson must be 100% distinct with zero [G1-LXX] prefixes
            val allPrompts = lesson.workedExamples.map { it.promptFa } +
                lesson.guidedActivities.map { it.promptFa } +
                lesson.independentPracticeQuestions.map { it.promptFa } +
                rem.questions.map { it.promptFa } +
                asm.questions.map { it.promptFa }
            assertEquals("All 46 items in ${entry.lessonId} must have distinct prompts", 46, allPrompts.toSet().size)
            allPrompts.forEach { p ->
                assertFalse("No synthetic [G1-Lxx] prefix allowed in ${entry.lessonId}", p.contains("[G1-L"))
            }

            // Validate every question's options & interaction type
            val allPractice = lesson.guidedActivities + lesson.independentPracticeQuestions +
                rem.questions.map { it.toPracticeQuestion() } + asm.questions
            for (q in allPractice) {
                assertTrue("Unsupported interactionType ${q.interactionType} in ${q.questionId}", q.interactionType in supportedTypes)
                if (q.interactionType in setOf("visual_multiple_choice", "pattern_completer")) {
                    assertTrue("MC/Pattern must have >= 4 options in ${q.questionId}", q.options.size >= 4)
                    assertEquals("Options must have distinct labels in ${q.questionId}", q.options.size, q.options.map { it.labelFa }.toSet().size)
                    val matchingOpt = q.options.find { it.id == q.correctAnswer.optionId }
                    assertNotNull("Correct optionId must exist in options for ${q.questionId}", matchingOpt)
                }
            }

            // Specific audit checks for the 6 previously flawed lessons
            when (entry.lessonId) {
                "G1-L15" -> {
                    assertTrue(lesson.independentPracticeQuestions.all { it.promptFa.contains("−") })
                    assertEquals("subtraction_crossout", lesson.visualModelType)
                }
                "G1-L20" -> {
                    assertEquals("comparison_bars", lesson.visualModelType)
                    assertTrue(lesson.independentPracticeQuestions.any { it.promptFa.contains("مقایسه") || it.promptFa.contains("بزرگ‌تر") })
                }
                "G1-L23" -> {
                    assertEquals("geometry_shapes", lesson.visualModelType)
                    assertTrue(lesson.independentPracticeQuestions.any { it.interactionType == "geometry_shape_builder" })
                }
                "G1-L27" -> {
                    assertEquals("ten_frame_bundle", lesson.visualModelType)
                    assertTrue(lesson.independentPracticeQuestions.any { it.interactionType == "place_value_blocks" })
                }
                "G1-L32" -> {
                    assertEquals("G1_SN32", lesson.skillCode)
                    assertEquals("make_a_ten_frames", lesson.visualModelType)
                    assertTrue(lesson.independentPracticeQuestions.all { it.promptFa.contains("+") || it.promptFa.contains("ده‌تایی") })
                }
                "G1-L36" -> {
                    assertEquals("analog_clock_face", lesson.visualModelType)
                    assertTrue(lesson.independentPracticeQuestions.any { it.interactionType == "analog_clock_setter" })
                }
            }
        }
    }

    @Test
    fun tenHanaImagesAndPreservedEducationalDrawables_existAndAreValidPngs() {
        val resDir = resolveResDir()
        val expectedPoses = listOf(
            "hana_happy_welcome.png", "hana_thinking.png", "hana_surprised.png",
            "hana_explaining.png", "hana_counting.png", "hana_solving.png",
            "hana_manipulatives.png", "hana_celebrating.png", "hana_guiding_error.png",
            "hana_try_again.png"
        )
        val pngMagic = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        for (name in expectedPoses) {
            val f = File(resDir, "drawable-nodpi/$name")
            assertTrue("Missing Hana character asset: $name", f.exists() && f.length() > 10_000)
            val header = f.inputStream().use { inp -> ByteArray(8).also { inp.read(it) } }
            assertArrayEquals("Invalid PNG magic bytes in $name", pngMagic, header)
        }

        // Verify preserved educational drawables were NEVER deleted
        assertTrue(File(resDir, "drawable/ic_apple_counter.xml").exists())
        assertTrue(File(resDir, "drawable/ic_cube_block.xml").exists())
        assertTrue(File(resDir, "drawable/ic_star_reward.xml").exists())
    }
}
