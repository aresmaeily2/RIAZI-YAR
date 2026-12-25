package com.mathmvp.riazi_yar.data

import com.mathmvp.riazi_yar.core.StudentNames
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

const val DEFAULT_PROFILE_ID = "profile_hana_default"
/** Blank = no name entered yet; the UI then addresses the child as «دوست من» (StudentNames). */
const val DEFAULT_STUDENT_NAME = ""

@Entity(tableName = "student_profiles")
data class StudentProfileEntity(
    @PrimaryKey val profileId: String = DEFAULT_PROFILE_ID,
    val name: String = DEFAULT_STUDENT_NAME,
    val avatarPose: String = "hana_happy_welcome",
    val selectedGrade: Int = 1,
    val selectedTerm: Int = 1,
    val placementRecommendedLessonId: String? = null,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "skill_mastery", primaryKeys = ["profileId", "skillId"])
data class SkillMasteryEntity(
    val profileId: String = DEFAULT_PROFILE_ID,
    val skillId: String,
    val lessonId: String,
    val masteryScore: Float = 0.0f,
    val attemptsCount: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val totalResponseTimeMs: Long = 0L,
    val hintsUsedTotal: Int = 0,
    val consecutiveErrors: Int = 0,
    val repetitionCount: Int = 0,
    val easeFactor: Float = 2.5f,
    val reviewIntervalDays: Int = 1,
    val nextReviewEpochMs: Long = 0L,
    val lastMisconceptionCode: String? = null,
    val difficultyLevel: String = "EASY",
    val remedialRecommended: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "attempt_logs")
data class AttemptLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = DEFAULT_PROFILE_ID,
    val lessonId: String,
    val skillId: String,
    val questionId: String,
    val interactionType: String,
    val isCorrect: Boolean,
    val misconceptionCode: String?,
    val hintsUsed: Int,
    val responseTimeMs: Long,
    val timestampEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "lesson_progress", primaryKeys = ["profileId", "lessonId"])
data class LessonProgressEntity(
    val profileId: String = DEFAULT_PROFILE_ID,
    val lessonId: String,
    val currentQuestionIndex: Int = 0,
    val totalQuestionsCount: Int = 0,
    val practiceAnsweredCount: Int = 0,
    val practiceCorrectCount: Int = 0,
    val examplesViewed: Boolean = false,
    val guidedCompleted: Boolean = false,
    val assessmentScorePercent: Int = 0,
    val assessmentPassed: Boolean = false,
    val completed: Boolean = false,
    val starsEarned: Int = 0,
    val lastVisitedEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "review_queue", primaryKeys = ["profileId", "skillId"])
data class ReviewQueueEntity(
    val profileId: String = DEFAULT_PROFILE_ID,
    val skillId: String,
    val lessonId: String,
    val dueEpochMs: Long,
    val priorityReasonFa: String
)

@Entity(tableName = "achievements", primaryKeys = ["profileId", "achievementId"])
data class AchievementEntity(
    val profileId: String = DEFAULT_PROFILE_ID,
    val achievementId: String,
    val titleFa: String,
    val unlockedAtEpochMs: Long
)

@Entity(tableName = "learning_sessions")
data class LearningSessionEntity(
    @PrimaryKey(autoGenerate = true) val sessionId: Long = 0,
    val profileId: String = DEFAULT_PROFILE_ID,
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long? = null,
    val questionsAnswered: Int = 0
)

@Dao
interface RiaziDao {
    // Profiles
    @Query("SELECT * FROM student_profiles ORDER BY createdAtEpochMs ASC")
    fun observeProfiles(): Flow<List<StudentProfileEntity>>

    @Query("SELECT * FROM student_profiles ORDER BY createdAtEpochMs ASC")
    suspend fun getAllProfiles(): List<StudentProfileEntity>

    @Query("SELECT * FROM student_profiles WHERE profileId = :profileId")
    suspend fun getProfile(profileId: String): StudentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: StudentProfileEntity)

    // Mastery scoped by profileId
    @Query("SELECT * FROM skill_mastery WHERE profileId = :profileId ORDER BY lessonId ASC")
    fun observeAllMastery(profileId: String): Flow<List<SkillMasteryEntity>>

    @Query("SELECT * FROM skill_mastery WHERE profileId = :profileId AND skillId = :skillId")
    suspend fun getSkillMastery(profileId: String, skillId: String): SkillMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkillMastery(entity: SkillMasteryEntity)

    @Insert
    suspend fun insertAttemptLog(log: AttemptLogEntity)

    @Query("SELECT * FROM lesson_progress WHERE profileId = :profileId ORDER BY lessonId ASC")
    fun observeLessonProgress(profileId: String): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE profileId = :profileId AND lessonId = :lessonId")
    suspend fun getLessonProgress(profileId: String, lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM review_queue WHERE profileId = :profileId AND dueEpochMs <= :nowMs ORDER BY dueEpochMs ASC")
    fun observeDueReviews(profileId: String, nowMs: Long): Flow<List<ReviewQueueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReviewQueue(item: ReviewQueueEntity)

    @Query("SELECT * FROM achievements WHERE profileId = :profileId ORDER BY unlockedAtEpochMs DESC")
    fun observeAchievements(profileId: String): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: AchievementEntity)

    @Insert
    suspend fun insertSession(session: LearningSessionEntity): Long

    @Transaction
    suspend fun recordAttemptTransaction(
        mastery: SkillMasteryEntity,
        log: AttemptLogEntity,
        reviewItem: ReviewQueueEntity,
        achievement: AchievementEntity?
    ) {
        upsertSkillMastery(mastery)
        insertAttemptLog(log)
        upsertReviewQueue(reviewItem)
        if (achievement != null) {
            insertAchievement(achievement)
        }
    }

    @Query("DELETE FROM skill_mastery WHERE profileId = :profileId")
    suspend fun clearMasteryForProfile(profileId: String)

    @Query("DELETE FROM attempt_logs WHERE profileId = :profileId")
    suspend fun clearAttemptLogsForProfile(profileId: String)

    @Query("DELETE FROM lesson_progress WHERE profileId = :profileId")
    suspend fun clearLessonProgressForProfile(profileId: String)

    @Query("DELETE FROM review_queue WHERE profileId = :profileId")
    suspend fun clearReviewsForProfile(profileId: String)

    @Query("DELETE FROM achievements WHERE profileId = :profileId")
    suspend fun clearAchievementsForProfile(profileId: String)

    @Transaction
    suspend fun resetProfileData(profileId: String) {
        clearMasteryForProfile(profileId)
        clearAttemptLogsForProfile(profileId)
        clearLessonProgressForProfile(profileId)
        clearReviewsForProfile(profileId)
        clearAchievementsForProfile(profileId)
    }
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `review_queue` (`skillId` TEXT NOT NULL, `lessonId` TEXT NOT NULL, `dueEpochMs` INTEGER NOT NULL, `priorityReasonFa` TEXT NOT NULL, PRIMARY KEY(`skillId`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `achievements` (`achievementId` TEXT NOT NULL, `titleFa` TEXT NOT NULL, `unlockedAtEpochMs` INTEGER NOT NULL, PRIMARY KEY(`achievementId`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `learning_sessions` (`sessionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `startedAtEpochMs` INTEGER NOT NULL, `endedAtEpochMs` INTEGER, `questionsAnswered` INTEGER NOT NULL)")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `student_profiles` (`profileId` TEXT NOT NULL, `name` TEXT NOT NULL, `avatarPose` TEXT NOT NULL, `selectedGrade` INTEGER NOT NULL, `selectedTerm` INTEGER NOT NULL, `placementRecommendedLessonId` TEXT, `createdAtEpochMs` INTEGER NOT NULL, PRIMARY KEY(`profileId`))"
        )
        db.execSQL(
            "INSERT OR IGNORE INTO `student_profiles` (`profileId`, `name`, `avatarPose`, `selectedGrade`, `selectedTerm`, `placementRecommendedLessonId`, `createdAtEpochMs`) VALUES ('profile_hana_default', 'هانا', 'hana_happy_welcome', 1, 1, NULL, 1700000000000)"
        )
        // Recreate profile-scoped tables preserving existing default user data
        db.execSQL("CREATE TABLE IF NOT EXISTS `skill_mastery_v3` (`profileId` TEXT NOT NULL, `skillId` TEXT NOT NULL, `lessonId` TEXT NOT NULL, `masteryScore` REAL NOT NULL, `attemptsCount` INTEGER NOT NULL, `correctCount` INTEGER NOT NULL, `wrongCount` INTEGER NOT NULL, `totalResponseTimeMs` INTEGER NOT NULL, `hintsUsedTotal` INTEGER NOT NULL, `consecutiveErrors` INTEGER NOT NULL, `repetitionCount` INTEGER NOT NULL, `easeFactor` REAL NOT NULL, `reviewIntervalDays` INTEGER NOT NULL, `nextReviewEpochMs` INTEGER NOT NULL, `lastMisconceptionCode` TEXT, `difficultyLevel` TEXT NOT NULL, `remedialRecommended` INTEGER NOT NULL, `updatedAtEpochMs` INTEGER NOT NULL, PRIMARY KEY(`profileId`, `skillId`))")
        db.execSQL("INSERT INTO `skill_mastery_v3` SELECT 'profile_hana_default', `skillId`, `lessonId`, `masteryScore`, `attemptsCount`, `correctCount`, `wrongCount`, `totalResponseTimeMs`, `hintsUsedTotal`, `consecutiveErrors`, `repetitionCount`, `easeFactor`, `reviewIntervalDays`, `nextReviewEpochMs`, `lastMisconceptionCode`, `difficultyLevel`, `remedialRecommended`, `updatedAtEpochMs` FROM `skill_mastery`")
        db.execSQL("DROP TABLE `skill_mastery`")
        db.execSQL("ALTER TABLE `skill_mastery_v3` RENAME TO `skill_mastery`")

        db.execSQL("ALTER TABLE `attempt_logs` ADD COLUMN `profileId` TEXT NOT NULL DEFAULT 'profile_hana_default'")

        db.execSQL("CREATE TABLE IF NOT EXISTS `lesson_progress_v3` (`profileId` TEXT NOT NULL, `lessonId` TEXT NOT NULL, `currentQuestionIndex` INTEGER NOT NULL, `totalQuestionsCount` INTEGER NOT NULL, `practiceAnsweredCount` INTEGER NOT NULL, `practiceCorrectCount` INTEGER NOT NULL, `examplesViewed` INTEGER NOT NULL, `guidedCompleted` INTEGER NOT NULL, `assessmentScorePercent` INTEGER NOT NULL, `assessmentPassed` INTEGER NOT NULL, `completed` INTEGER NOT NULL, `starsEarned` INTEGER NOT NULL, `lastVisitedEpochMs` INTEGER NOT NULL, PRIMARY KEY(`profileId`, `lessonId`))")
        db.execSQL("INSERT INTO `lesson_progress_v3` SELECT 'profile_hana_default', `lessonId`, `currentQuestionIndex`, `totalQuestionsCount`, `practiceAnsweredCount`, `practiceCorrectCount`, `examplesViewed`, `guidedCompleted`, `assessmentScorePercent`, `assessmentPassed`, `completed`, `starsEarned`, `lastVisitedEpochMs` FROM `lesson_progress`")
        db.execSQL("DROP TABLE `lesson_progress`")
        db.execSQL("ALTER TABLE `lesson_progress_v3` RENAME TO `lesson_progress`")

        db.execSQL("CREATE TABLE IF NOT EXISTS `review_queue_v3` (`profileId` TEXT NOT NULL, `skillId` TEXT NOT NULL, `lessonId` TEXT NOT NULL, `dueEpochMs` INTEGER NOT NULL, `priorityReasonFa` TEXT NOT NULL, PRIMARY KEY(`profileId`, `skillId`))")
        db.execSQL("INSERT INTO `review_queue_v3` SELECT 'profile_hana_default', `skillId`, `lessonId`, `dueEpochMs`, `priorityReasonFa` FROM `review_queue`")
        db.execSQL("DROP TABLE `review_queue`")
        db.execSQL("ALTER TABLE `review_queue_v3` RENAME TO `review_queue`")

        db.execSQL("CREATE TABLE IF NOT EXISTS `achievements_v3` (`profileId` TEXT NOT NULL, `achievementId` TEXT NOT NULL, `titleFa` TEXT NOT NULL, `unlockedAtEpochMs` INTEGER NOT NULL, PRIMARY KEY(`profileId`, `achievementId`))")
        db.execSQL("INSERT INTO `achievements_v3` SELECT 'profile_hana_default', `achievementId`, `titleFa`, `unlockedAtEpochMs` FROM `achievements`")
        db.execSQL("DROP TABLE `achievements`")
        db.execSQL("ALTER TABLE `achievements_v3` RENAME TO `achievements`")

        db.execSQL("ALTER TABLE `learning_sessions` ADD COLUMN `profileId` TEXT NOT NULL DEFAULT 'profile_hana_default'")
    }
}

@Database(
    entities = [
        StudentProfileEntity::class,
        SkillMasteryEntity::class,
        AttemptLogEntity::class,
        LessonProgressEntity::class,
        ReviewQueueEntity::class,
        AchievementEntity::class,
        LearningSessionEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class RiaziDatabase : RoomDatabase() {
    abstract fun riaziDao(): RiaziDao
}
