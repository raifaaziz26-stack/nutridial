package com.example.nutridial.presentation.activity

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.usecase.ParsePastDate
import com.example.nutridial.domain.usecase.ParseWholeNumber
import com.example.nutridial.domain.usecase.ParsedInput
import com.example.nutridial.presentation.common.appContainer
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ActivityField { TYPE, DURATION, STEPS, DATE, NOTES }

data class ActivityEntryUiState(
    val values: Map<ActivityField, String> = emptyMap(),
    val invalidFields: Set<ActivityField> = emptySet(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)

class ActivityEntryViewModel(
    private val repository: ActivityRepository,
    savedStateHandle: SavedStateHandle = SavedStateHandle(),
    today: () -> LocalDate = LocalDate::now
) : ViewModel() {
    private val parseDuration = ParseWholeNumber(1..MINUTES_PER_DAY)
    private val parseSteps = ParseWholeNumber(0..MAX_STEPS)
    private val parseDate = ParsePastDate(today)

    private val _uiState = MutableStateFlow(
        ActivityEntryUiState(
            values = mapOf(
                ActivityField.TYPE to savedStateHandle.get<String>(TYPE_ARG).orEmpty(),
                ActivityField.DURATION to savedStateHandle.get<String>(MINUTES_ARG).orEmpty(),
                ActivityField.DATE to today().format(ParsePastDate.FORMAT)
            )
        )
    )
    val uiState: StateFlow<ActivityEntryUiState> = _uiState.asStateFlow()

    fun onValueChange(field: ActivityField, value: String) = _uiState.update {
        it.copy(values = it.values + (field to value), invalidFields = it.invalidFields - field)
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isSaved) return

        fun text(field: ActivityField) = state.values[field].orEmpty().trim()
        val type = text(ActivityField.TYPE)
        val duration = parseDuration(text(ActivityField.DURATION))
        val steps = parseSteps(text(ActivityField.STEPS))
        val date = parseDate(text(ActivityField.DATE))

        val invalidFields = buildSet {
            if (type.isEmpty()) add(ActivityField.TYPE)
            if (duration !is ParsedInput.Valid) add(ActivityField.DURATION)
            if (steps == ParsedInput.Invalid) add(ActivityField.STEPS)
            if (date !is ParsedInput.Valid) add(ActivityField.DATE)
        }
        if (duration !is ParsedInput.Valid || date !is ParsedInput.Valid ||
            invalidFields.isNotEmpty()
        ) {
            _uiState.update { it.copy(invalidFields = invalidFields) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.save(
                ActivityRecord(
                    date = date.value,
                    activityType = type,
                    durationMinutes = duration.value,
                    steps = (steps as? ParsedInput.Valid)?.value,
                    notes = text(ActivityField.NOTES).ifEmpty { null }
                )
            )
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    companion object {
        const val TYPE_ARG = "type"
        const val MINUTES_ARG = "minutes"
        const val MINUTES_PER_DAY = 24 * 60
        private const val MAX_STEPS = 200_000

        val Factory = viewModelFactory {
            initializer {
                ActivityEntryViewModel(appContainer.activityRepository, createSavedStateHandle())
            }
        }
    }
}
