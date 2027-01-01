package com.example.nutridial.presentation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nutridial.R
import com.example.nutridial.data.local.NutriDialDatabase
import com.example.nutridial.data.local.RoomAccountRepository
import com.example.nutridial.data.local.RoomActivityRepository
import com.example.nutridial.data.local.RoomScanHistoryRepository
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.NutrientAnalysis
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserNutritionLimit
import com.example.nutridial.presentation.activity.ActivityEntryScreen
import com.example.nutridial.presentation.activity.ActivityEntryViewModel
import com.example.nutridial.presentation.auth.AuthScreen
import com.example.nutridial.presentation.auth.AuthViewModel
import com.example.nutridial.presentation.history.HistoryScreen
import com.example.nutridial.presentation.history.HistoryViewModel
import com.example.nutridial.presentation.result.ScanResultScreen
import com.example.nutridial.presentation.result.ScanResultViewModel
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Screens on top of an in-memory database, so the app's own data is never touched. */
@RunWith(AndroidJUnit4::class)
class RecordsTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var database: NutriDialDatabase
    private lateinit var scans: RoomScanHistoryRepository
    private lateinit var activities: RoomActivityRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            composeRule.activity, NutriDialDatabase::class.java
        ).build()
        scans = RoomScanHistoryRepository(database.scanDao(), flowOf(1L))
        activities = RoomActivityRepository(database.activityDao(), flowOf(1L))
    }

    @After
    fun tearDown() = database.close()

    private fun text(@StringRes id: Int, vararg args: Any) =
        composeRule.activity.getString(id, *args)

    private fun waitFor(text: String) = composeRule.waitUntil(5_000) {
        composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun savedScanShowsItsSnapshot() {
        val perServing = NutrientBasis.PER_SERVING
        val mg = NutrientUnit.MILLIGRAM
        val scan = ScanHistory(
            barcode = "3017620422003",
            productName = "Produk Uji",
            brand = null,
            servingSize = null,
            ingredientsTexts = listOf("Garam, E452"),
            phosphateKeywords = listOf("E452"),
            source = "Open Food Facts",
            scannedAt = LocalDateTime.of(2027, 1, 2, 9, 30),
            analyses = listOf(
                NutrientAnalysis(
                    NutrientValue(NutrientType.SODIUM, 700.0, mg, perServing),
                    UserNutritionLimit(NutrientType.SODIUM, 500.0, mg, perServing),
                    AnalysisStatus.EXCEEDS_LIMIT,
                    excess = 200.0
                )
            )
        )
        val id = runBlocking {
            scans.save(scan)
            scans.history.first().single().id
        }
        val viewModel = ScanResultViewModel(
            SavedStateHandle(mapOf(ScanResultViewModel.SCAN_ID_ARG to id)), scans
        )
        composeRule.setContent { ScanResultScreen(onBackClick = {}, viewModel = viewModel) }
        waitFor("Produk Uji")
        composeRule.onNodeWithText(text(R.string.result_snapshot_note, "2 Jan 2027, 09.30"))
            .assertExists()
        composeRule.onNodeWithText(text(R.string.explain_exceeds, "200 mg"))
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.phosphate_detected, "E452"))
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.disclaimer)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun enteredActivityIsStored() {
        var isDone = false
        val viewModel = ActivityEntryViewModel(activities)
        composeRule.setContent { ActivityEntryScreen({ isDone = true }, viewModel) }

        composeRule.onNodeWithText(text(R.string.profile_save)).performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.activity_type_error)).assertExists()

        fun enter(@StringRes label: Int, value: String) =
            composeRule.onNode(hasText(text(label)) and hasSetTextAction())
                .performScrollTo().performTextInput(value)
        enter(R.string.activity_type_label, "Bersepeda")
        enter(R.string.activity_duration_label, "25")
        closeSoftKeyboard()
        composeRule.onNodeWithText(text(R.string.profile_save)).performScrollTo().performClick()
        composeRule.waitUntil(5_000) { isDone }

        val record = runBlocking { activities.records.first().single() }
        assertEquals("Bersepeda", record.activityType)
        assertEquals(25, record.durationMinutes)
        assertEquals(null, record.steps)
    }

    @Test
    fun emptyHistoryStillOffersAddingAnActivity() {
        var isAddClicked = false
        val viewModel = HistoryViewModel(scans, activities)
        composeRule.setContent { HistoryScreen({}, { isAddClicked = true }, viewModel) }
        waitFor(text(R.string.history_scans_empty))

        composeRule.onNodeWithText(text(R.string.history_tab_activities)).performClick()
        waitFor(text(R.string.history_activities_empty))
        composeRule.onNodeWithText(text(R.string.activity_add)).performClick()
        assertTrue(isAddClicked)
    }

    @Test
    fun activityIsDeletedOnlyAfterConfirmation() {
        runBlocking {
            activities.save(
                ActivityRecord(
                    date = LocalDate.of(2027, 1, 2), activityType = "Senam", durationMinutes = 10
                )
            )
        }
        val viewModel = HistoryViewModel(scans, activities)
        composeRule.setContent { HistoryScreen({}, {}, viewModel) }
        composeRule.onNodeWithText(text(R.string.history_tab_activities)).performClick()
        waitFor("Senam")

        val deleteButton = text(R.string.activity_delete, "Senam")
        composeRule.onNodeWithContentDescription(deleteButton).performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.cancel)).performClick()
        composeRule.onNodeWithText("Senam").assertExists()

        composeRule.onNodeWithContentDescription(deleteButton).performScrollTo().performClick()
        composeRule.onNode(
            hasText(text(R.string.delete)) and hasAnyAncestor(isDialog())
        ).performClick()
        waitFor(text(R.string.history_activities_empty))
        assertTrue(runBlocking { activities.records.first() }.isEmpty())
    }

    @Test
    fun registeringCreatesASignedInAccount() {
        val accounts = RoomAccountRepository(database.accountDao())
        val viewModel = AuthViewModel(accounts)
        composeRule.setContent { AuthScreen(viewModel) }
        composeRule.onNodeWithText(text(R.string.auth_go_to_register)).performScrollTo().performClick()

        fun enter(@StringRes label: Int, value: String) =
            composeRule.onNode(hasText(text(label)) and hasSetTextAction())
                .performScrollTo().performTextInput(value)
        enter(R.string.profile_name, "Ani")
        enter(R.string.auth_username, "ani")
        enter(R.string.auth_password, "rahasia 1")
        enter(R.string.auth_confirmation, "rahasia 1")
        closeSoftKeyboard()
        composeRule.onNodeWithText(text(R.string.auth_register_button))
            .performScrollTo().performClick()
        composeRule.waitUntil(20_000) { runBlocking { accounts.current.first() } != null }
    }
}
