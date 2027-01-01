package com.example.nutridial.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.UserNutritionLimit
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.usecase.ParseGuidanceDate
import com.example.nutridial.domain.usecase.ParseNutritionLimit
import com.example.nutridial.domain.usecase.ParsedInput
import com.example.nutridial.presentation.common.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = true,
    val name: String = "",
    val limits: Map<NutrientType, String> = emptyMap(),
    val guidanceDate: String = "",
    val sourceNote: String = "",
    val invalidLimits: Set<NutrientType> = emptySet(),
    val isDateInvalid: Boolean = false,
    val isSaved: Boolean = false
)

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val parseLimit: ParseNutritionLimit = ParseNutritionLimit(),
    private val parseDate: ParseGuidanceDate = ParseGuidanceDate()
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { _uiState.value = repository.profile.first().toUiState() }
    }

    fun onNameChange(name: String) = _uiState.update { it.copy(name = name, isSaved = false) }

    fun onLimitChange(type: NutrientType, text: String) = _uiState.update {
        it.copy(
            limits = it.limits + (type to text),
            invalidLimits = it.invalidLimits - type,
            isSaved = false
        )
    }

    fun onDateChange(text: String) =
        _uiState.update { it.copy(guidanceDate = text, isDateInvalid = false, isSaved = false) }

    fun onSourceNoteChange(text: String) =
        _uiState.update { it.copy(sourceNote = text, isSaved = false) }

    fun save() {
        val form = _uiState.value
        val limits = NutrientType.entries.associateWith { parseLimit(form.limits[it].orEmpty()) }
        val date = parseDate(form.guidanceDate)
        val invalidLimits = limits.filterValues { it == ParsedInput.Invalid }.keys
        val isDateInvalid = date == ParsedInput.Invalid

        if (invalidLimits.isNotEmpty() || isDateInvalid) {
            _uiState.update {
                it.copy(invalidLimits = invalidLimits, isDateInvalid = isDateInvalid)
            }
            return
        }

        val profile = UserProfile(
            name = form.name.trim(),
            limits = limits.mapNotNull { (type, input) ->
                (input as? ParsedInput.Valid)?.let {
                    UserNutritionLimit(
                        type = type,
                        amount = it.value,
                        unit = NutrientUnit.MILLIGRAM,
                        basis = NutrientBasis.PER_SERVING,
                        effectiveDate = (date as? ParsedInput.Valid)?.value,
                        sourceNote = form.sourceNote.trim().ifEmpty { null }
                    )
                }
            }
        )
        viewModelScope.launch {
            repository.save(profile)
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    private fun UserProfile.toUiState() = ProfileUiState(
        isLoading = false,
        name = name,
        limits = limits.associate { it.type to it.amount.toInt().toString() },
        guidanceDate = limits.firstOrNull()?.effectiveDate
            ?.format(ParseGuidanceDate.FORMAT).orEmpty(),
        sourceNote = limits.firstOrNull()?.sourceNote.orEmpty()
    )

    companion object {
        val Factory = viewModelFactory {
            initializer { ProfileViewModel(appContainer.profileRepository) }
        }
    }
}
