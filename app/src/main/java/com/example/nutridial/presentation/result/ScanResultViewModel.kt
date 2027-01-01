package com.example.nutridial.presentation.result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.repository.ScanHistoryRepository
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.common.appContainer
import com.example.nutridial.presentation.common.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

class ScanResultViewModel(
    savedStateHandle: SavedStateHandle,
    repository: ScanHistoryRepository
) : ViewModel() {
    private val scanId: String? = savedStateHandle[SCAN_ID_ARG]

    /** [UiState.Empty] means the scan no longer exists. */
    val scan: StateFlow<UiState<ScanHistory>> = repository.history
        .map { scans ->
            scans.find { it.id == scanId }?.let { UiState.Success(it) } ?: UiState.Empty
        }
        .stateIn(this)

    companion object {
        const val SCAN_ID_ARG = "scanId"

        val Factory = viewModelFactory {
            initializer {
                ScanResultViewModel(createSavedStateHandle(), appContainer.scanHistoryRepository)
            }
        }
    }
}
