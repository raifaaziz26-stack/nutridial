package com.example.nutridial.presentation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nutridial.R
import com.example.nutridial.ui.theme.NutriDialTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun showApp() = composeRule.setContent { NutriDialTheme { NutriDialApp() } }

    @Test
    fun startsOnHome() {
        assertOnScreen(R.string.nav_home, R.string.home_intro)
    }

    @Test
    fun eachTabOpensItsScreen() {
        openTab(R.string.nav_scan)
        assertOnScreen(R.string.nav_scan, R.string.scan_intro)

        openTab(R.string.nav_history)
        assertOnScreen(R.string.nav_history, R.string.history_intro)

        openTab(R.string.nav_activity)
        assertOnScreen(R.string.nav_activity, R.string.activity_intro)

        openTab(R.string.nav_profile)
        assertOnScreen(R.string.nav_profile, R.string.profile_name)

        openTab(R.string.nav_home)
        assertOnScreen(R.string.nav_home, R.string.home_intro)
    }

    @Test
    fun backFromAnyTabReturnsToHome() {
        openTab(R.string.nav_scan)
        openTab(R.string.nav_profile)
        pressBack()
        assertOnScreen(R.string.nav_home, R.string.home_intro)
    }

    @Test
    fun homeLeadsToTheRecommendationAndBack() {
        fun text(@StringRes id: Int) = composeRule.activity.getString(id)
        composeRule.onNodeWithText(text(R.string.home_recommendations))
            .performScrollTo().performClick()
        assertOnScreen(R.string.nav_activity, R.string.activity_intro)

        composeRule.onNodeWithText(text(R.string.activity_add)).performClick()
        composeRule.onNodeWithText(text(R.string.activity_help)).assertExists()
        pressBack()
        assertOnScreen(R.string.nav_activity, R.string.activity_intro)
        pressBack()
        assertOnScreen(R.string.nav_home, R.string.home_intro)
    }

    private fun tab(@StringRes label: Int) =
        composeRule.onNode(hasText(composeRule.activity.getString(label)) and hasClickAction())

    private fun openTab(@StringRes label: Int) {
        tab(label).performClick()
    }

    private fun assertOnScreen(@StringRes label: Int, @StringRes message: Int) {
        tab(label).assertIsSelected()
        composeRule.onNodeWithText(composeRule.activity.getString(message)).assertIsDisplayed()
    }
}
