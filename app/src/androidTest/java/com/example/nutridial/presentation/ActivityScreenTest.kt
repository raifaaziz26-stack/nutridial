package com.example.nutridial.presentation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nutridial.R
import com.example.nutridial.data.local.NutriDialDatabase
import com.example.nutridial.data.local.RoomActivityPlanRepository
import com.example.nutridial.data.local.RoomActivityRepository
import com.example.nutridial.data.local.RoomProfileRepository
import com.example.nutridial.domain.model.ActivityLevel
import com.example.nutridial.domain.model.ActivityPlan
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.KidneyStage
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.UserNutritionLimit
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.presentation.activity.ActivityEntryScreen
import com.example.nutridial.presentation.activity.ActivityEntryViewModel
import com.example.nutridial.presentation.activity.ActivityScreen
import com.example.nutridial.presentation.activity.ActivityViewModel
import com.example.nutridial.presentation.activity.PlanEntryScreen
import com.example.nutridial.presentation.activity.PlanEntryViewModel
import java.time.LocalDate
import java.time.LocalTime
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
class ActivityScreenTest {
    private enum class Screen { LIST, PLAN_ENTRY, ACTIVITY_ENTRY }

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var database: NutriDialDatabase
    private lateinit var plans: RoomActivityPlanRepository
    private lateinit var activities: RoomActivityRepository
    private lateinit var profiles: RoomProfileRepository
    private var isProfileOpened = false
    private var screen by mutableStateOf(Screen.LIST)
    private var recorded: Pair<String, Int?>? = null

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            composeRule.activity, NutriDialDatabase::class.java
        ).build()
        plans = RoomActivityPlanRepository(database.activityPlanDao(), flowOf(1L))
        activities = RoomActivityRepository(database.activityDao(), flowOf(1L))
        profiles = RoomProfileRepository(database.profileDao(), flowOf(1L))
    }

    @After
    fun tearDown() = database.close()

    private fun text(@StringRes id: Int, vararg args: Any) =
        composeRule.activity.getString(id, *args)

    private fun waitFor(text: String) = composeRule.waitUntil(5_000) {
        composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun scrollTo(matcher: SemanticsMatcher): SemanticsNodeInteraction {
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(matcher)
        return composeRule.onNode(matcher)
    }

    private fun tap(@StringRes label: Int) = scrollTo(hasText(text(label))).performClick()

    /** The forms are not lazy lists, so they scroll in a different way. */
    private fun save() =
        composeRule.onNodeWithText(text(R.string.profile_save)).performScrollTo().performClick()

    private fun enter(@StringRes label: Int, value: String) =
        composeRule.onNode(hasText(text(label)) and hasSetTextAction())
            .performScrollTo().performTextInput(value)

    private fun showScreens() {
        val listViewModel = ActivityViewModel(activities, plans, profiles)
        val planViewModel = PlanEntryViewModel(plans)
        val activityViewModel by lazy {
            val (type, minutes) = checkNotNull(recorded)
            ActivityEntryViewModel(
                activities,
                SavedStateHandle(
                    mapOf(
                        ActivityEntryViewModel.TYPE_ARG to type,
                        ActivityEntryViewModel.MINUTES_ARG to minutes?.toString()
                    )
                )
            )
        }
        composeRule.setContent {
            when (screen) {
                Screen.LIST -> ActivityScreen(
                    onAddActivityClick = {},
                    onAddPlanClick = { screen = Screen.PLAN_ENTRY },
                    onRecordClick = { type, minutes ->
                        recorded = type to minutes
                        screen = Screen.ACTIVITY_ENTRY
                    },
                    onOpenProfileClick = { isProfileOpened = true },
                    viewModel = listViewModel
                )
                Screen.PLAN_ENTRY -> PlanEntryScreen({ screen = Screen.LIST }, planViewModel)
                Screen.ACTIVITY_ENTRY ->
                    ActivityEntryScreen({ screen = Screen.LIST }, activityViewModel)
            }
        }
    }

    private val complete = UserProfile(
        name = "Ani",
        birthDate = LocalDate.now().minusYears(70),
        kidneyStage = KidneyStage.STAGE_5,
        isOnDialysis = true,
        activityLevel = ActivityLevel.RARELY,
        hasActivityRestriction = false,
        limits = NutrientType.entries.map {
            UserNutritionLimit(it, 500.0, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING)
        }
    )

    @Test
    fun missingDataIsListedAndLeadsToTheProfile() {
        runBlocking { profiles.save(complete.copy(isOnDialysis = null)) }
        showScreens()
        waitFor(text(R.string.recommendation_missing))
        scrollTo(hasText(text(R.string.required_dialysis), substring = true)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.required_limits), substring = true)
            .assertDoesNotExist()
        scrollTo(hasText(text(R.string.stop_signs))).assertIsDisplayed()
        tap(R.string.recommendation_open_profile)
        composeRule.runOnIdle { assertTrue(isProfileOpened) }
    }

    @Test
    fun completeProfileShowsAdviceWithItsNoticeBelowTheDoctorsPlan() {
        runBlocking {
            profiles.save(complete)
            plans.save(ActivityPlan(activityType = "Senam"))
        }
        showScreens()
        waitFor("Senam")
        fun top(text: String) = scrollTo(hasText(text)).fetchSemanticsNode().positionInRoot.y
        scrollTo(hasText(text(R.string.recommendation_section)))
        assertTrue(top("Senam") < top(text(R.string.recommendation_section)))

        listOf(
            R.string.recommendation_notice, R.string.advice_rarely, R.string.suggested_balance,
            R.string.dialysis_timing, R.string.fall_advice, R.string.recommendation_basis
        ).forEach { scrollTo(hasText(text(it))).assertExists() }

        val walking = text(R.string.suggested_walking)
        scrollTo(hasContentDescription(text(R.string.record_activity, walking))).performClick()
        composeRule.runOnIdle { assertEquals(walking to null, recorded) }
    }

    @Test
    fun restrictionHidesAllSuggestions() {
        runBlocking { profiles.save(complete.copy(hasActivityRestriction = true)) }
        showScreens()
        waitFor(text(R.string.recommendation_restricted))
        composeRule.onNodeWithText(text(R.string.suggested_walking)).assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.recommendation_notice)).assertDoesNotExist()
    }

    @Test
    fun addedPlanCanBeRecordedAndIsCounted() {
        showScreens()
        waitFor(text(R.string.recommendation_missing))
        tap(R.string.plan_add)
        enter(R.string.plan_type_label, "Jalan kaki")
        enter(R.string.plan_duration_label, "15")
        closeSoftKeyboard()
        save()

        waitFor("Jalan kaki")
        scrollTo(hasText(text(R.string.plan_no_records))).assertExists()
        scrollTo(hasContentDescription(text(R.string.record_activity, "Jalan kaki"))).performClick()
        waitFor("15")
        save()

        waitFor(text(R.string.plan_records, 1))
        val record = runBlocking { activities.records.first().single() }
        assertEquals("Jalan kaki" to 15, record.activityType to record.durationMinutes)
    }

    private fun confirmDelete(description: String) {
        scrollTo(hasContentDescription(description)).performClick()
        composeRule.onNode(
            hasText(text(R.string.delete)) and hasAnyAncestor(isDialog())
        ).performClick()
    }

    @Test
    fun plansAndActivitiesAreDeletedOnlyAfterConfirmation() {
        runBlocking {
            plans.save(ActivityPlan(activityType = "Senam"))
            activities.save(
                ActivityRecord(
                    date = LocalDate.now(), activityType = "Bersepeda", durationMinutes = 10
                )
            )
        }
        showScreens()
        waitFor("Senam")
        val deletePlan = text(R.string.plan_delete, "Senam")
        scrollTo(hasContentDescription(deletePlan)).performClick()
        composeRule.onNodeWithText(text(R.string.cancel)).performClick()
        assertEquals(1, runBlocking { plans.plans.first() }.size)

        confirmDelete(deletePlan)
        composeRule.waitUntil(5_000) { runBlocking { plans.plans.first() }.isEmpty() }
        confirmDelete(text(R.string.activity_delete, "Bersepeda"))
        composeRule.waitUntil(5_000) { runBlocking { activities.records.first() }.isEmpty() }
        scrollTo(hasText(text(R.string.history_activities_empty))).assertExists()
    }

    @Test
    fun reminderCanBeTurnedOff() {
        runBlocking { profiles.save(complete.copy(reminderTime = LocalTime.of(7, 30))) }
        showScreens()
        waitFor(text(R.string.recommendation_notice))
        scrollTo(hasText(text(R.string.reminder_time, "07.30"))).assertExists()
        scrollTo(hasText(text(R.string.reminder_switch))).performClick()
        composeRule.waitUntil(5_000) {
            runBlocking { profiles.profile.first() }.reminderTime == null
        }
    }
}
