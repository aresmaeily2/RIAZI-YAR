package com.mathmvp.riazi_yar.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mathmvp.riazi_yar.adaptive.AdaptiveLearningEngine
import com.mathmvp.riazi_yar.audio.AudioEngine
import com.mathmvp.riazi_yar.content.ContentRepository
import com.mathmvp.riazi_yar.data.MIGRATION_1_2
import com.mathmvp.riazi_yar.data.MIGRATION_2_3
import com.mathmvp.riazi_yar.data.RiaziDatabase
import com.mathmvp.riazi_yar.settings.UserPreferencesRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: RiaziDatabase by lazy {
        Room.databaseBuilder(appContext, RiaziDatabase::class.java, "riazi_yar_v2.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    db.execSQL(
                        "INSERT OR IGNORE INTO `student_profiles` (`profileId`, `name`, `avatarPose`, `selectedGrade`, `selectedTerm`, `placementRecommendedLessonId`, `createdAtEpochMs`) VALUES ('profile_hana_default', 'هانا', 'hana_happy_welcome', 1, 1, NULL, ${System.currentTimeMillis()})"
                    )
                }
            })
            .build()
    }

    val contentRepository: ContentRepository by lazy { ContentRepository(appContext) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(appContext) }
    val adaptiveEngine: AdaptiveLearningEngine by lazy { AdaptiveLearningEngine(database.riaziDao()) }
    val audioEngine: AudioEngine by lazy { AudioEngine(appContext) }
}
