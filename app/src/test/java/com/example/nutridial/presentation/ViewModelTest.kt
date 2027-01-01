package com.example.nutridial.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.nutridial.data.mock.InMemoryActivityPlanRepository
import com.example.nutridial.data.mock.InMemoryProfileRepository
import com.example.nutridial.data.mock.MockActivityRepository
import com.example.nutridial.data.mock.MockScanHistoryRepository
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.KidneyStage
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import com.example.nutridial.presentation.activity.ActivityEntryViewModel
import com.example.nutridial.presentation.activity.ActivityField
import com.example.nutridial.presentation.activity.ActivityViewModel
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.history.HistoryViewModel
import com.example.nutridial.presentation.home.HomeViewModel
import com.example.nutridial.presentation.profile.ProfileField
import com.example.nutridial.presentation.profile.ProfileViewModel
import com.example.nutridial.presentation.result.ScanResultViewModel
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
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
class ViewModelTest {
    private class FakeScans(override val history: Flow<List<ScanHistory>>) : ScanHistoryRepository {
        override suspend fun save(scan: ScanHistory) = error("unused")
        override suspend fun delete(id: String) = error("unused")
    }

    private class FakeActivities(override val records: Flow<List<ActivityRecord>>) :
        ActivityRepository {
        override suspend fun save(record: ActivityRecord) = error("unused")
        override suspend fun delete(id: String) = error("unused")
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun <T> Flow<UiState<T>>.loaded() = first { it != UiState.Loading }

    @Test
    fun homeShowsNewestScanAndActivity() = runTest {
        val viewModel = HomeViewModel(
            MockScanHistoryRepository(), MockActivityRepository(), InMemoryProfileRepository()
        )
        assertEquals("contoh-1", (viewModel.latestScan.loaded() as UiState.Success).data.id)
        assertEquals("contoh-a", (viewModel.latestActivity.loaded() as UiState.Success).data.id)
    }

    @Test
    fun noRecordsIsEmpty() = runTest {
        val history = HistoryViewModel(FakeScans(flowOf(emptyList())))
        val activity = activityViewModel(FakeActivities(flowOf(emptyList())))
        assertEquals(UiState.Empty, history.scans.loaded())
        assertEquals(UiState.Empty, activity.history.loaded())
    }

    @Test
    fun failureInOneSourceOnlyAffectsThatPart() = runTest {
        val viewModel = activityViewModel(FakeActivities(flow { throw IOException() }))
        assertEquals(UiState.Error, viewModel.history.loaded())
        assertTrue(viewModel.recommendation.loaded() is UiState.Success)
    }

    private fun activityViewModel(activities: ActivityRepository) = ActivityViewModel(
        activities, InMemoryActivityPlanRepository(), InMemoryProfileRepository()
    )

    @Test
    fun resultFindsScanByIdOrReportsMissing() = runTest {
        fun viewModel(id: String) = ScanResultViewModel(
            SavedStateHandle(mapOf(ScanResultViewModel.SCAN_ID_ARG to id)),
            MockScanHistoryRepository()
        )
        assertEquals("contoh-2", (viewModel("contoh-2").scan.loaded() as UiState.Success).data.id)
        assertEquals(UiState.Empty, viewModel("unknown").scan.loaded())
    }

    @Test
    fun validActivityIsSaved() {
        val repository = MockActivityRepository(emptyList())
        val viewModel = ActivityEntryViewModel(repository) { LocalDate.of(2027, 1, 2) }
        assertEquals("02/01/2027", viewModel.uiState.value.values[ActivityField.DATE])
        viewModel.onValueChange(ActivityField.TYPE, " Jalan kaki ")
        viewModel.onValueChange(ActivityField.DURATION, "20")
        viewModel.save()
        viewModel.save()

        assertTrue(viewModel.uiState.value.isSaved)
        val expected = ActivityRecord(
            date = LocalDate.of(2027, 1, 2),
            activityType = "Jalan kaki",
            durationMinutes = 20
        )
        assertEquals(listOf(expected), repository.records.value)
    }

    @Test
    fun invalidActivityIsMarkedAndNotSaved() {
        val repository = MockActivityRepository(emptyList())
        val viewModel = ActivityEntryViewModel(repository) { LocalDate.of(2027, 1, 2) }
        viewModel.onValueChange(ActivityField.DURATION, "1441")
        viewModel.onValueChange(ActivityField.STEPS, "1.000")
        viewModel.onValueChange(ActivityField.DATE, "03/01/2027")
        viewModel.save()

        assertEquals(
            setOf(
                ActivityField.TYPE, ActivityField.DURATION, ActivityField.STEPS, ActivityField.DATE
            ),
            viewModel.uiState.value.invalidFields
        )
        assertTrue(repository.records.value.isEmpty())
    }

    @Test
    fun deletingRemovesOnlyThatRecord() = runTest {
        val scans = MockScanHistoryRepository()
        val activities = MockActivityRepository()
        val scanCount = scans.history.value.size
        val activityCount = activities.records.value.size

        activityViewModel(activities).deleteActivity("contoh-a")
        assertEquals(activityCount - 1, activities.records.value.size)
        assertTrue(activities.records.value.none { it.id == "contoh-a" })

        var isDeleted = false
        ScanResultViewModel(
            SavedStateHandle(mapOf(ScanResultViewModel.SCAN_ID_ARG to "contoh-2")), scans
        ).delete { isDeleted = true }
        assertTrue(isDeleted)
        assertEquals(scanCount - 1, scans.history.value.size)
        assertTrue(scans.history.value.none { it.id == "contoh-2" })
    }

    @Test
    fun optionalProfileDataIsSavedAndShownAgain() = runTest {
        val repository = InMemoryProfileRepository()
        ProfileViewModel(repository).run {
            onValueChange(ProfileField.BIRTH_DATE, "17/08/1970")
            onValueChange(ProfileField.WEIGHT, "62,5")
            onValueChange(ProfileField.HEIGHT, "165")
            onKidneyStageChange(KidneyStage.STAGE_3A)
            onDialysisChange(false)
            save()
        }
        val expected = UserProfile(
            birthDate = LocalDate.of(1970, 8, 17),
            weightKg = 62.5,
            heightCm = 165,
            kidneyStage = KidneyStage.STAGE_3A,
            isOnDialysis = false
        )
        assertEquals(expected, repository.profile.value)
        assertEquals("62,5", ProfileViewModel(repository).uiState.value.values[ProfileField.WEIGHT])
    }

    @Test
    fun invalidOptionalProfileDataIsMarked() = runTest {
        val repository = InMemoryProfileRepository()
        val viewModel = ProfileViewModel(repository)
        viewModel.onValueChange(ProfileField.BIRTH_DATE, "17/08/2970")
        viewModel.onValueChange(ProfileField.WEIGHT, "1.500")
        viewModel.onValueChange(ProfileField.HEIGHT, "1,65")
        viewModel.save()
        assertEquals(ProfileField.entries.toSet(), viewModel.uiState.value.invalidFields)
        assertEquals(UserProfile(), repository.profile.value)
    }

    @Test
    fun savingKeepsOnlyFilledLimitsPerServing() = runTest {
        val repository = InMemoryProfileRepository()
        val viewModel = ProfileViewModel(repository)
        viewModel.onLimitChange(NutrientType.SODIUM, "500")
        viewModel.save()

        val limit = repository.profile.value.limits.single()
        assertEquals(NutrientType.SODIUM, limit.type)
        assertEquals(500.0, limit.amount, 0.0)
        assertEquals(NutrientUnit.MILLIGRAM, limit.unit)
        assertEquals(NutrientBasis.PER_SERVING, limit.basis)
        assertTrue(viewModel.uiState.value.isSaved)
    }

    @Test
    fun invalidInputIsMarkedAndNotSaved() = runTest {
        val repository = InMemoryProfileRepository()
        val viewModel = ProfileViewModel(repository)
        viewModel.onLimitChange(NutrientType.SODIUM, "1.500")
        viewModel.onLimitChange(NutrientType.POTASSIUM, "300")
        viewModel.onDateChange("31/02/2026")
        viewModel.save()

        val state = viewModel.uiState.value
        assertEquals(setOf(NutrientType.SODIUM), state.invalidLimits)
        assertTrue(state.isDateInvalid)
        assertFalse(state.isSaved)
        assertEquals(UserProfile(), repository.profile.value)
    }
}
