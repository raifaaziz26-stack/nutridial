package com.example.nutridial.presentation

import androidx.annotation.StringRes
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nutridial.MainActivity
import com.example.nutridial.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScreensTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun text(@StringRes id: Int, vararg args: Any) =
        composeRule.activity.getString(id, *args)

    private fun openTab(@StringRes label: Int) {
        composeRule.onNode(hasText(text(label)) and hasClickAction()).performClick()
    }

    @Test
    fun resultShowsSampleLabelStatusAndMissingData() {
        openTab(R.string.nav_history)
        composeRule.onNodeWithText("Mi Instan Contoh").performClick()

        composeRule.onNodeWithText(text(R.string.sample_data_notice)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.explain_exceeds, "200 mg"))
            .performScrollTo().assertIsDisplayed()
        // Potassium and phosphorus have no value and must say so.
        assertEquals(
            2,
            composeRule.onAllNodesWithText(text(R.string.explain_unavailable))
                .fetchSemanticsNodes().size
        )
        composeRule.onNodeWithText(text(R.string.disclaimer)).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithContentDescription(text(R.string.back)).performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.history_tab_scans)).assertIsDisplayed()
    }

    @Test
    fun activityTabShowsRecords() {
        openTab(R.string.nav_history)
        composeRule.onNodeWithText(text(R.string.history_tab_activities)).performClick()
        composeRule.onNodeWithText("Jalan kaki").assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.activity_steps_missing)).assertIsDisplayed()
    }

    @Test
    fun profileRejectsAmbiguousLimitAndKeepsFormAcrossTabs() {
        openTab(R.string.nav_profile)
        val label = text(R.string.profile_limit_label, text(R.string.nutrient_sodium))
        val field = composeRule.onNode(hasText(label) and hasSetTextAction())
        field.performScrollTo().performTextInput("1.500")
        field.assert(hasText("1.500"))
        // The keyboard resizes the form, which could move the button away from the tap.
        closeSoftKeyboard()
        composeRule.onNodeWithText(text(R.string.profile_save)).performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.profile_limit_error))
            .performScrollTo().assertIsDisplayed()

        openTab(R.string.nav_home)
        openTab(R.string.nav_profile)
        composeRule.onNodeWithText(text(R.string.profile_limit_error))
            .performScrollTo().assertIsDisplayed()
    }
}
