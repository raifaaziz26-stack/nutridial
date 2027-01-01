package com.example.nutridial.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import com.example.nutridial.domain.usecase.ActivitySummary
import com.example.nutridial.domain.usecase.SummarizeActivity
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.common.appContainer
import com.example.nutridial.presentation.common.stateIn
import com.example.nutridial.presentation.common.toUiState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class ActivityHistory(val records: List<ActivityRecord>, val summary: ActivitySummary)

class HistoryViewModel(
    scanHistoryRepository: ScanHistoryRepository,
    private val activityRepository: ActivityRepository,
    summarizeActivity: SummarizeActivity = SummarizeActivity()
) : ViewModel() {
    val scans: StateFlow<UiState<List<ScanHistory>>> =
        scanHistoryRepository.history.map { it.toUiState() }.stateIn(this)

    val activities: StateFlow<UiState<ActivityHistory>> = activityRepository.records
        .map { records ->
            if (records.isEmpty()) {
                UiState.Empty
            } else {
                UiState.Success(ActivityHistory(records, summarizeActivity(records)))
            }
        }
        .stateIn(this)

    fun deleteActivity(id: String) {
        viewModelScope.launch { activityRepository.delete(id) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                HistoryViewModel(
                    appContainer.scanHistoryRepository,
                    appContainer.activityRepository
                )
            }
        }
    }
}
