package com.example.nutridial.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.nutridial.data.mock.InMemoryProfileRepository
import com.example.nutridial.data.mock.MockActivityRepository
import com.example.nutridial.data.mock.MockScanHistoryRepository
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import com.example.nutridial.presentation.activity.ActivityEntryViewModel
import com.example.nutridial.presentation.activity.ActivityField
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.history.HistoryViewModel
import com.example.nutridial.presentation.home.HomeViewModel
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
    }

    private class FakeActivities(override val records: Flow<List<ActivityRecord>>) :
        ActivityRepository {
        override suspend fun save(record: ActivityRecord) = error("unused")
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun <T> Flow<UiState<T>>.loaded() = first { it != UiState.Loading }

    @Test
    fun homeShowsNewestScanAndActivity() = runTest {
        val viewModel = HomeViewModel(MockScanHistoryRepository(), MockActivityRepository())
        assertEquals("contoh-1", (viewModel.latestScan.loaded() as UiState.Success).data.id)
        assertEquals("contoh-a", (viewModel.latestActivity.loaded() as UiState.Success).data.id)
    }

    @Test
    fun noRecordsIsEmpty() = runTest {
        val viewModel = HistoryViewModel(
            FakeScans(flowOf(emptyList())),
            FakeActivities(flowOf(emptyList()))
        )
        assertEquals(UiState.Empty, viewModel.scans.loaded())
        assertEquals(UiState.Empty, viewModel.activities.loaded())
    }

    @Test
    fun failureInOneSourceOnlyAffectsThatList() = runTest {
        val viewModel = HistoryViewModel(
            FakeScans(flow { throw IOException() }),
            MockActivityRepository()
        )
        assertEquals(UiState.Error, viewModel.scans.loaded())
        assertTrue(viewModel.activities.loaded() is UiState.Success)
    }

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
