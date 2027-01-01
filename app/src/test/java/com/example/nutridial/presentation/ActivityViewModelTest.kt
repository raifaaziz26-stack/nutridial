package com.example.nutridial.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.nutridial.data.mock.InMemoryActivityPlanRepository
import com.example.nutridial.data.mock.InMemoryProfileRepository
import com.example.nutridial.data.mock.MockActivityRepository
import com.example.nutridial.domain.model.ActivityLevel
import com.example.nutridial.domain.model.ActivityPlan
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.presentation.activity.ActivityEntryViewModel
import com.example.nutridial.presentation.activity.ActivityField
import com.example.nutridial.presentation.activity.ActivityViewModel
import com.example.nutridial.presentation.activity.PlanEntryViewModel
import com.example.nutridial.presentation.activity.PlanField
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.profile.ProfileViewModel
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ActivityViewModelTest {
    private val today = LocalDate.of(2027, 1, 2)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun onlyTheActivityTypeIsRequired() {
        val repository = InMemoryActivityPlanRepository()
        val viewModel = PlanEntryViewModel(repository)
        viewModel.save()
        assertEquals(setOf(PlanField.TYPE), viewModel.uiState.value.invalidFields)

        viewModel.onValueChange(PlanField.TYPE, " Jalan kaki ")
        viewModel.save()
        assertTrue(viewModel.uiState.value.isSaved)
        assertEquals(listOf(ActivityPlan(activityType = "Jalan kaki")), repository.plans.value)
    }

    @Test
    fun impossibleNumbersAreMarkedAndNotSaved() {
        val repository = InMemoryActivityPlanRepository()
        val viewModel = PlanEntryViewModel(repository)
        viewModel.onValueChange(PlanField.TYPE, "Jalan kaki")
        viewModel.onValueChange(PlanField.DURATION, "0")
        viewModel.onValueChange(PlanField.TIMES_PER_WEEK, "22")
        viewModel.save()

        assertEquals(
            setOf(PlanField.DURATION, PlanField.TIMES_PER_WEEK),
            viewModel.uiState.value.invalidFields
        )
        assertFalse(viewModel.uiState.value.isSaved)
        assertTrue(repository.plans.value.isEmpty())
    }

    @Test
    fun recordingAPlannedActivityRaisesItsCount() = runTest {
        val activities = MockActivityRepository(emptyList())
        val viewModel = ActivityViewModel(
            activities,
            InMemoryActivityPlanRepository(listOf(ActivityPlan("1", "Jalan kaki", 15, 3))),
            InMemoryProfileRepository()
        ) { today }
        suspend fun awaitCount(count: Int) = viewModel.plans.first { state ->
            (state as? UiState.Success)?.data?.single()?.recordsInLastSevenDays == count
        }
        awaitCount(0)
        activities.save(
            ActivityRecord(date = today, activityType = "Jalan kaki", durationMinutes = 15)
        )
        awaitCount(1)
    }

    @Test
    fun withoutPlansTheStateIsEmptyAgainAfterDeleting() = runTest {
        val viewModel = ActivityViewModel(
            MockActivityRepository(emptyList()),
            InMemoryActivityPlanRepository(listOf(ActivityPlan("1", "Jalan kaki"))),
            InMemoryProfileRepository()
        )
        viewModel.plans.first { it is UiState.Success }
        viewModel.deletePlan("1")
        viewModel.plans.first { it == UiState.Empty }
    }

    @Test
    fun reminderAndProfileFormDoNotOverwriteEachOther() = runTest {
        val profiles = InMemoryProfileRepository()
        val form = ProfileViewModel(profiles)
        ActivityViewModel(
            MockActivityRepository(emptyList()), InMemoryActivityPlanRepository(), profiles
        ).setReminder(LocalTime.of(7, 30))
        form.onNameChange("Ani")
        form.onActivityLevelChange(ActivityLevel.RARELY)
        form.onActivityRestrictionChange(false)
        form.save()

        assertEquals(
            UserProfile(
                name = "Ani",
                activityLevel = ActivityLevel.RARELY,
                hasActivityRestriction = false,
                reminderTime = LocalTime.of(7, 30)
            ),
            profiles.profile.value
        )
    }

    @Test
    fun activityFormStartsWithThePlannedValues() {
        val viewModel = ActivityEntryViewModel(
            MockActivityRepository(emptyList()),
            SavedStateHandle(
                mapOf(
                    ActivityEntryViewModel.TYPE_ARG to "Jalan kaki",
                    ActivityEntryViewModel.MINUTES_ARG to "15"
                )
            )
        ) { today }
        val values = viewModel.uiState.value.values
        assertEquals("Jalan kaki", values[ActivityField.TYPE])
        assertEquals("15", values[ActivityField.DURATION])
        assertEquals("02/01/2027", values[ActivityField.DATE])
    }
}
