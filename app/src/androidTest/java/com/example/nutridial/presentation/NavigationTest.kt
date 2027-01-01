package com.example.nutridial.presentation

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nutridial.MainActivity
import com.example.nutridial.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun startsOnHome() {
        assertOnScreen(R.string.nav_home, R.string.home_placeholder)
    }

    @Test
    fun eachTabOpensItsScreen() {
        openTab(R.string.nav_scan)
        assertOnScreen(R.string.nav_scan, R.string.scan_placeholder)

        openTab(R.string.nav_history)
        assertOnScreen(R.string.nav_history, R.string.history_placeholder)

        openTab(R.string.nav_profile)
        assertOnScreen(R.string.nav_profile, R.string.profile_placeholder)

        openTab(R.string.nav_home)
        assertOnScreen(R.string.nav_home, R.string.home_placeholder)
    }

    @Test
    fun backFromAnyTabReturnsToHome() {
        openTab(R.string.nav_scan)
        openTab(R.string.nav_profile)
        pressBack()
        assertOnScreen(R.string.nav_home, R.string.home_placeholder)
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
