package com.mathmvp.riazi_yar

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import com.mathmvp.riazi_yar.audio.TtsEngineStatus
import org.junit.After
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test

class MainNavigationUiTest {
    @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

    /** Frame stats for the whole UI flow, logged for CI (Firebase Test Lab gives no FPS/jank for instrumentation runs). */
    @After
    fun logFrameStats() {
        try {
            val inst = InstrumentationRegistry.getInstrumentation()
            val pkg = inst.targetContext.packageName
            val pfd = inst.uiAutomation.executeShellCommand("dumpsys gfxinfo $pkg")
            val text = android.os.ParcelFileDescriptor.AutoCloseInputStream(pfd).bufferedReader().use { it.readText() }
            text.lineSequence().filter { it.isNotBlank() }.take(60).forEach { Log.i("RiaziGfx", it.trim()) }
        } catch (e: Exception) {
            Log.w("RiaziGfx", "gfxinfo unavailable: $e")
        }
    }

    /** Screenshot for the CI evidence (pulled from /data/local/tmp by tools/ci/emulator_device_report.sh). */
    private fun shot(name: String) {
        try {
            composeTestRule.waitForIdle()
            Thread.sleep(400)
            val pfd = InstrumentationRegistry.getInstrumentation().uiAutomation
                .executeShellCommand("screencap -p /data/local/tmp/nav_$name.png")
            android.os.ParcelFileDescriptor.AutoCloseInputStream(pfd).use { it.readBytes() }
        } catch (e: Exception) {
            Log.w("RiaziNav", "screenshot $name failed: $e")
        }
    }

    private fun waitTag(tag: String, ms: Long = 10_000) {
        composeTestRule.waitUntil(timeoutMillis = ms) {
            composeTestRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitText(text: String, ms: Long = 8_000) {
        composeTestRule.waitUntil(timeoutMillis = ms) {
            composeTestRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun systemBack() {
        composeTestRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeTestRule.waitForIdle()
    }

    private fun assertTitleContains(text: String) {
        composeTestRule.waitUntil(timeoutMillis = 8_000) {
            composeTestRule.onAllNodes(hasTestTag("nav_title") and hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun assertPartSelected(part: String) {
        waitTag("part_chip_$part")
        composeTestRule.onNodeWithTag("part_chip_$part").assertIsSelected()
    }

    @Test
    fun homeWelcomeHanaProfileEditLessonVisualAndInteractiveToolsFlow() {
        // 1. Welcome screen with Hana; no name yet -> neutral «دوست من» (not the mascot name)
        waitTag("hana_mascot_hana_happy_welcome")
        composeTestRule.onNodeWithTag("hana_mascot_hana_happy_welcome").assertIsDisplayed()
        composeTestRule.onNodeWithText("سلام دوست من! خوش آمدی 🌸", substring = true).assertIsDisplayed()
        shot("01_home")

        // 2. Profiles: create a second student; top-bar Home button returns
        composeTestRule.onNodeWithTag("btn_manage_profiles").performClick()
        waitTag("input_new_profile_name")
        composeTestRule.onNodeWithTag("nav_back").assertIsDisplayed()
        composeTestRule.onNodeWithTag("input_new_profile_name").performTextInput("سارا")
        composeTestRule.onNodeWithTag("btn_create_profile").performClick()
        composeTestRule.onNodeWithTag("profiles_list").performScrollToNode(hasTestTag("btn_back_home"))
        composeTestRule.onNodeWithTag("btn_back_home").assertIsDisplayed().performClick()
        waitText("سلام سارا عزیز!")
        composeTestRule.onNodeWithText("سلام سارا عزیز!", substring = true).assertIsDisplayed()

        // 3. Lesson grid: all 39 lessons; chapter filter 3 -> G1-L15
        composeTestRule.onNodeWithTag("btn_start_learning").performClick()
        waitTag("lessons_list")
        assertTitleContains("درس‌ها")
        shot("02_lessons_grid")
        composeTestRule.onNodeWithTag("chapter_chip_3").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("lessons_list").performScrollToNode(hasTestTag("lesson_card_G1-L15"))
        composeTestRule.onNodeWithTag("lesson_card_G1-L15").performClick()

        // 4. Lesson intro: part chips + bottom bar on screen, visual model and audio bar work
        waitTag("lesson_intro_list")
        assertPartSelected("INTRO")
        composeTestRule.onNodeWithTag("lesson_bottom_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_home").assertIsDisplayed()
        assertTitleContains("۱۵")
        shot("03_lesson_intro")
        composeTestRule.onNodeWithTag("lesson_intro_list").performScrollToNode(hasTestTag("lesson_visual_model_subtraction_crossout"))
        composeTestRule.onNodeWithTag("lesson_visual_model_subtraction_crossout").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lesson_intro_list").performScrollToNode(hasTestTag("audio_btn_play"))
        composeTestRule.onNodeWithTag("audio_btn_play").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("audio_btn_stop").assertIsDisplayed().performClick()

        // 5. Next part / previous part buttons
        composeTestRule.onNodeWithTag("nav_next_part").performClick()
        waitTag("discovery_list")
        assertPartSelected("DISCOVERY")
        composeTestRule.onNodeWithTag("nav_prev_part").performClick()
        waitTag("lesson_intro_list")
        assertPartSelected("INTRO")

        // 6. Jump straight to a part with its chip, then Android system back goes one level up (to the lesson)
        composeTestRule.onNodeWithTag("part_chip_EXAMPLES").performScrollTo().performClick()
        waitTag("examples_list")
        assertPartSelected("EXAMPLES")
        systemBack()
        waitTag("lesson_intro_list")
        assertPartSelected("INTRO")

        // 7. Practice: step pager (next / previous / jump), hint
        composeTestRule.onNodeWithTag("lesson_intro_list").performScrollToNode(hasTestTag("btn_enter_practice"))
        composeTestRule.onNodeWithTag("btn_enter_practice").assertIsDisplayed().performClick()
        waitTag("independent_practice_list")
        assertPartSelected("PRACTICE")
        composeTestRule.onNodeWithTag("step_label").assertTextContains("تمرین ۱ از", substring = true)
        shot("04_practice_step")
        composeTestRule.onNodeWithTag("step_next").performClick()
        composeTestRule.onNodeWithTag("step_label").assertTextContains("تمرین ۲ از", substring = true)
        composeTestRule.onNodeWithTag("step_prev").performClick()
        composeTestRule.onNodeWithTag("step_label").assertTextContains("تمرین ۱ از", substring = true)
        composeTestRule.onNodeWithTag("step_dot_2").performClick()
        composeTestRule.onNodeWithTag("step_label").assertTextContains("تمرین ۳ از", substring = true)
        composeTestRule.onNodeWithTag("independent_practice_list").performScrollToNode(hasTestTag("btn_step_hint"))
        composeTestRule.onNodeWithTag("btn_step_hint").assertIsDisplayed().performClick()
        waitText("راهنمای سطح ۱", 5_000)

        // 8. Next / previous lesson
        composeTestRule.onNodeWithTag("nav_next_lesson").performClick()
        waitTag("lesson_intro_list")
        assertTitleContains("۱۶")
        composeTestRule.onNodeWithTag("nav_prev_lesson").performClick()
        waitTag("lesson_intro_list")
        assertTitleContains("۱۵")

        // 9. System back from the lesson -> lesson grid; top-bar back -> Home
        systemBack()
        waitTag("lessons_list")
        composeTestRule.onNodeWithTag("nav_back").performClick()
        waitTag("home_list")
        composeTestRule.onNodeWithTag("btn_start_learning").assertIsDisplayed()

        // 10. Home button from deep inside a lesson part
        composeTestRule.onNodeWithTag("btn_start_learning").performClick()
        waitTag("lessons_list")
        composeTestRule.onNodeWithTag("lessons_list").performScrollToNode(hasTestTag("lesson_card_G1-L01"))
        composeTestRule.onNodeWithTag("lesson_card_G1-L01").performClick()
        waitTag("lesson_intro_list")
        composeTestRule.onNodeWithTag("nav_prev_lesson").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("part_chip_ASSESSMENT").performScrollTo().performClick()
        waitTag("assessment_list")
        composeTestRule.onNodeWithTag("nav_home").performClick()
        waitTag("home_list")
        // Home is the root: no back button there
        composeTestRule.onAllNodesWithTag("nav_back").assertCountEquals(0)
    }

    @Test
    fun audioEngineReachesAFinalStateAndSoundScreenShowsDiagnostics() {
        waitTag("home_list")
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as RiaziYarApplication
        val engine = app.container.audioEngine
        // The engine must leave INITIALIZING (ready with Persian, or a clear text-only fallback) — never hang.
        composeTestRule.waitUntil(timeoutMillis = 20_000) { engine.status.value != TtsEngineStatus.INITIALIZING }
        val d = engine.diagnostics.value
        Log.i("RiaziAudio", "TEST status=${engine.status.value} engines=${d.engines} selected=${d.selectedEngine} voice=${d.persianVoice} clips=${d.bundledClips} err=${d.lastError}")
        assertNotEquals(TtsEngineStatus.INITIALIZING, engine.status.value)

        composeTestRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("btn_audio_settings"))
        composeTestRule.onNodeWithTag("btn_audio_settings").performClick()
        waitTag("audio_settings_list")
        composeTestRule.onNodeWithTag("btn_audio_test").performClick()
        composeTestRule.onNodeWithTag("audio_settings_list").performScrollToNode(hasTestTag("audio_diagnostics"))
        composeTestRule.onNodeWithTag("audio_diagnostics").assertIsDisplayed()
        shot("05_audio_diagnostics")
        systemBack()
        waitTag("home_list")
    }
}
