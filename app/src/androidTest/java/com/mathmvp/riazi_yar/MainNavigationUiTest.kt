package com.mathmvp.riazi_yar

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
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

    @Test
    fun homeWelcomeHanaProfileEditLessonVisualAndInteractiveToolsFlow() {
        // 1. Verify Welcome screen with Hana mascot; no name yet -> neutral «دوست من» (not the mascot name)
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithTag("hana_mascot_hana_happy_welcome").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("hana_mascot_hana_happy_welcome").assertIsDisplayed()
        composeTestRule.onNodeWithText("سلام دوست من! خوش آمدی 🌸", substring = true).assertIsDisplayed()

        // 2. Open Profiles screen, rename default profile and create a second student profile
        composeTestRule.onNodeWithTag("btn_manage_profiles").performClick()
        composeTestRule.onNodeWithTag("input_new_profile_name").performTextInput("سارا")
        composeTestRule.onNodeWithTag("btn_create_profile").performClick()
        // The back button is the last LazyColumn item: on small real phones (Galaxy S9, Pixel 5) it is
        // below the fold and not composed until the list is scrolled to it.
        composeTestRule.onNodeWithTag("profiles_list").performScrollToNode(hasTestTag("btn_back_home"))
        composeTestRule.onNodeWithTag("btn_back_home").assertIsDisplayed().performClick()

        // Verify switched profile "سارا" is shown dynamically on Home
        composeTestRule.waitUntil(timeoutMillis = 8_000) {
            composeTestRule.onAllNodesWithText("سلام سارا عزیز!", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("سلام سارا عزیز!", substring = true).assertIsDisplayed()

        // 3. Navigate to Chapters -> Chapter 3 -> G1-L15 (Subtraction) and verify live visual model & audio bar
        composeTestRule.onNodeWithTag("home_list").performScrollToNode(hasTestTag("btn_start_learning"))
        composeTestRule.onNodeWithTag("btn_start_learning").performClick()
        composeTestRule.waitUntil(timeoutMillis = 8_000) {
            composeTestRule.onAllNodesWithText("انتخاب فصل").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("انتخاب فصل").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chapters_list").performScrollToNode(hasTestTag("chapter_card_3"))
        composeTestRule.onNodeWithTag("chapter_card_3").performClick()
        composeTestRule.waitUntil(timeoutMillis = 8_000) {
            composeTestRule.onAllNodesWithTag("lessons_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("lessons_list").performScrollToNode(hasTestTag("lesson_card_G1-L15"))
        composeTestRule.onNodeWithTag("lesson_card_G1-L15").performClick()

        composeTestRule.waitUntil(timeoutMillis = 8_000) {
            composeTestRule.onAllNodesWithTag("lesson_intro_list").fetchSemanticsNodes().isNotEmpty()
        }
        // The film card sits above the visual model, so the model can be below the fold.
        composeTestRule.onNodeWithTag("lesson_intro_list").performScrollToNode(hasTestTag("lesson_visual_model_subtraction_crossout"))
        composeTestRule.onNodeWithTag("lesson_visual_model_subtraction_crossout").assertIsDisplayed()
        // Smaller/slower screens (API 29 emulator) can leave the audio bar below the fold.
        composeTestRule.onNodeWithTag("lesson_intro_list").performScrollToNode(hasTestTag("audio_btn_play"))
        composeTestRule.onNodeWithTag("audio_btn_play").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("audio_btn_stop").assertIsDisplayed().performClick()

        // 4. Enter Independent Practice and interact with tool + step hint
        // Lesson intro and practice screens use LazyColumn: scroll the list until the target item is composed.
        composeTestRule.onNodeWithTag("lesson_intro_list").performScrollToNode(hasTestTag("btn_enter_practice"))
        composeTestRule.onNodeWithTag("btn_enter_practice").assertIsDisplayed().performClick()
        composeTestRule.waitUntil(timeoutMillis = 8_000) {
            composeTestRule.onAllNodesWithTag("independent_practice_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("independent_practice_list").performScrollToNode(hasTestTag("btn_step_hint"))
        composeTestRule.onNodeWithTag("btn_step_hint").assertIsDisplayed().performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("راهنمای سطح ۱", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
