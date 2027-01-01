package com.example.nutridial.presentation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nutridial.R
import com.example.nutridial.ui.theme.NutriDialTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScreensTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun showApp() = composeRule.setContent { NutriDialTheme { NutriDialApp() } }

    private fun text(@StringRes id: Int, vararg args: Any) =
        composeRule.activity.getString(id, *args)

    private fun openTab(@StringRes label: Int) {
        composeRule.onNode(hasText(text(label)) and hasClickAction()).performClick()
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
