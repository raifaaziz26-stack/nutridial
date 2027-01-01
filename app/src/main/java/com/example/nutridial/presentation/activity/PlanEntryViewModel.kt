package com.example.nutridial.presentation.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.ActivityPlan
import com.example.nutridial.domain.repository.ActivityPlanRepository
import com.example.nutridial.domain.usecase.ParseWholeNumber
import com.example.nutridial.domain.usecase.ParsedInput
import com.example.nutridial.presentation.activity.ActivityEntryViewModel.Companion.MINUTES_PER_DAY
import com.example.nutridial.presentation.common.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PlanField { TYPE, DURATION, TIMES_PER_WEEK, NOTES }

data class PlanEntryUiState(
    val values: Map<PlanField, String> = emptyMap(),
    val invalidFields: Set<PlanField> = emptySet(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)

class PlanEntryViewModel(private val repository: ActivityPlanRepository) : ViewModel() {
    private val parseDuration = ParseWholeNumber(1..MINUTES_PER_DAY)
    private val parseTimesPerWeek = ParseWholeNumber(1..MAX_TIMES_PER_WEEK)

    private val _uiState = MutableStateFlow(PlanEntryUiState())
    val uiState: StateFlow<PlanEntryUiState> = _uiState.asStateFlow()

    fun onValueChange(field: PlanField, value: String) = _uiState.update {
        it.copy(values = it.values + (field to value), invalidFields = it.invalidFields - field)
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isSaved) return

        fun text(field: PlanField) = state.values[field].orEmpty().trim()
        val type = text(PlanField.TYPE)
        val duration = parseDuration(text(PlanField.DURATION))
        val timesPerWeek = parseTimesPerWeek(text(PlanField.TIMES_PER_WEEK))

        val invalidFields = buildSet {
            if (type.isEmpty()) add(PlanField.TYPE)
            if (duration == ParsedInput.Invalid) add(PlanField.DURATION)
            if (timesPerWeek == ParsedInput.Invalid) add(PlanField.TIMES_PER_WEEK)
        }
        if (invalidFields.isNotEmpty()) {
            _uiState.update { it.copy(invalidFields = invalidFields) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.save(
                ActivityPlan(
                    activityType = type,
                    durationMinutes = (duration as? ParsedInput.Valid)?.value,
                    timesPerWeek = (timesPerWeek as? ParsedInput.Valid)?.value,
                    notes = text(PlanField.NOTES).ifEmpty { null }
                )
            )
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    companion object {
        /** Only catches typing mistakes; it is not a recommended maximum. */
        private const val MAX_TIMES_PER_WEEK = 21

        val Factory = viewModelFactory {
            initializer { PlanEntryViewModel(appContainer.activityPlanRepository) }
        }
    }
}
