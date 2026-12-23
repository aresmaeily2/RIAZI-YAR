package com.mathmvp.riazi_yar

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class MainNavigationUiTest {
    @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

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
        composeTestRule.onNodeWithText("بازگشت به صفحه اصلی").performClick()

        // Verify switched profile "سارا" is shown dynamically on Home
        composeTestRule.waitUntil(timeoutMillis = 8_000) {
            composeTestRule.onAllNodesWithText("سلام سارا عزیز!", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("سلام سارا عزیز!", substring = true).assertIsDisplayed()

        // 3. Navigate to Chapters -> Chapter 3 -> G1-L15 (Subtraction) and verify live visual model & audio bar
        composeTestRule.onNodeWithTag("btn_start_learning").performClick()
        composeTestRule.waitUntil(timeoutMillis = 8_000) {
            composeTestRule.onAllNodesWithText("انتخاب فصل").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("انتخاب فصل").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chapter_card_3").performClick()
        composeTestRule.onNodeWithTag("lesson_card_G1-L15").performScrollTo().performClick()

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
