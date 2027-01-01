package com.example.nutridial.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.repository.ScanHistoryRepository
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.common.appContainer
import com.example.nutridial.presentation.common.stateIn
import com.example.nutridial.presentation.common.toUiState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

class HistoryViewModel(scanHistoryRepository: ScanHistoryRepository) : ViewModel() {
    val scans: StateFlow<UiState<List<ScanHistory>>> =
        scanHistoryRepository.history.map { it.toUiState() }.stateIn(this)

    companion object {
        val Factory = viewModelFactory {
            initializer { HistoryViewModel(appContainer.scanHistoryRepository) }
        }
    }
}
