package com.example.nutridial.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import com.example.nutridial.domain.usecase.ActivitySummary
import com.example.nutridial.domain.usecase.SummarizeActivity
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.common.appContainer
import com.example.nutridial.presentation.common.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

class HomeViewModel(
    scanHistoryRepository: ScanHistoryRepository,
    activityRepository: ActivityRepository,
    profileRepository: ProfileRepository,
    summarizeActivity: SummarizeActivity = SummarizeActivity()
) : ViewModel() {
    val latestScan: StateFlow<UiState<ScanHistory>> =
        scanHistoryRepository.history.map { it.firstOrNull().toUiState() }.stateIn(this)

    val latestActivity: StateFlow<UiState<ActivityRecord>> =
        activityRepository.records.map { it.firstOrNull().toUiState() }.stateIn(this)

    /** Empty when there is nothing in the last seven days to draw. */
    val week: StateFlow<UiState<ActivitySummary>> = activityRepository.records
        .map { records ->
            summarizeActivity(records)
                .takeIf { summary -> summary.minutesPerDay.any { it.minutes != null } }
                .toUiState()
        }
        .stateIn(this)

    val name: StateFlow<UiState<String>> = profileRepository.profile
        .map { it.name.ifEmpty { null }.toUiState() }
        .stateIn(this)

    private fun <T : Any> T?.toUiState(): UiState<T> =
        if (this == null) UiState.Empty else UiState.Success(this)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    appContainer.scanHistoryRepository,
                    appContainer.activityRepository,
                    appContainer.profileRepository
                )
            }
        }
    }
}
