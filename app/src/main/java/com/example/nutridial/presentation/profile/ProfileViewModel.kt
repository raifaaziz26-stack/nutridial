package com.example.nutridial.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.ActivityLevel
import com.example.nutridial.domain.model.KidneyStage
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.UserNutritionLimit
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.usecase.ParseNutritionLimit
import com.example.nutridial.domain.usecase.ParsePastDate
import com.example.nutridial.domain.usecase.ParseWeight
import com.example.nutridial.domain.usecase.ParseWholeNumber
import com.example.nutridial.domain.usecase.ParsedInput
import com.example.nutridial.presentation.common.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProfileField { BIRTH_DATE, WEIGHT, HEIGHT }

data class ProfileUiState(
    val isLoading: Boolean = true,
    val name: String = "",
    val values: Map<ProfileField, String> = emptyMap(),
    val kidneyStage: KidneyStage? = null,
    val isOnDialysis: Boolean? = null,
    val activityLevel: ActivityLevel? = null,
    val hasActivityRestriction: Boolean? = null,
    val limits: Map<NutrientType, String> = emptyMap(),
    val guidanceDate: String = "",
    val sourceNote: String = "",
    val invalidLimits: Set<NutrientType> = emptySet(),
    val isDateInvalid: Boolean = false,
    val invalidFields: Set<ProfileField> = emptySet(),
    val isSaved: Boolean = false
) {
    val hasInvalidInput: Boolean
        get() = invalidLimits.isNotEmpty() || isDateInvalid || invalidFields.isNotEmpty()
}

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val parseLimit: ParseNutritionLimit = ParseNutritionLimit(),
    private val parseDate: ParsePastDate = ParsePastDate()
) : ViewModel() {
    private val parseWeight = ParseWeight()
    private val parseHeight = ParseWholeNumber(30..250)

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { _uiState.value = repository.profile.first().toUiState() }
    }

    fun onNameChange(name: String) = _uiState.update { it.copy(name = name, isSaved = false) }

    fun onValueChange(field: ProfileField, text: String) = _uiState.update {
        it.copy(
            values = it.values + (field to text),
            invalidFields = it.invalidFields - field,
            isSaved = false
        )
    }

    fun onKidneyStageChange(stage: KidneyStage?) =
        _uiState.update { it.copy(kidneyStage = stage, isSaved = false) }

    fun onDialysisChange(isOnDialysis: Boolean?) =
        _uiState.update { it.copy(isOnDialysis = isOnDialysis, isSaved = false) }

    fun onActivityLevelChange(level: ActivityLevel?) =
        _uiState.update { it.copy(activityLevel = level, isSaved = false) }

    fun onActivityRestrictionChange(hasRestriction: Boolean?) =
        _uiState.update { it.copy(hasActivityRestriction = hasRestriction, isSaved = false) }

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
        val birthDate = parseDate(form.values[ProfileField.BIRTH_DATE].orEmpty())
        val weight = parseWeight(form.values[ProfileField.WEIGHT].orEmpty())
        val height = parseHeight(form.values[ProfileField.HEIGHT].orEmpty())

        val checked = form.copy(
            invalidLimits = invalidLimits,
            isDateInvalid = date == ParsedInput.Invalid,
            invalidFields = buildSet {
                if (birthDate == ParsedInput.Invalid) add(ProfileField.BIRTH_DATE)
                if (weight == ParsedInput.Invalid) add(ProfileField.WEIGHT)
                if (height == ParsedInput.Invalid) add(ProfileField.HEIGHT)
            }
        )
        if (checked.hasInvalidInput) {
            _uiState.value = checked
            return
        }

        viewModelScope.launch {
            // Starts from the stored profile to keep what this form does not show, like the reminder.
            val profile = repository.profile.first().copy(
                name = form.name.trim(),
                birthDate = birthDate.valueOrNull(),
                weightKg = weight.valueOrNull(),
                heightCm = height.valueOrNull(),
                kidneyStage = form.kidneyStage,
                isOnDialysis = form.isOnDialysis,
                activityLevel = form.activityLevel,
                hasActivityRestriction = form.hasActivityRestriction,
                limits = limits.mapNotNull { (type, input) ->
                    (input as? ParsedInput.Valid)?.let {
                        UserNutritionLimit(
                            type = type,
                            amount = it.value,
                            unit = NutrientUnit.MILLIGRAM,
                            basis = NutrientBasis.PER_SERVING,
                            effectiveDate = date.valueOrNull(),
                            sourceNote = form.sourceNote.trim().ifEmpty { null }
                        )
                    }
                }
            )
            repository.save(profile)
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    private fun <T : Any> ParsedInput<T>.valueOrNull(): T? = (this as? ParsedInput.Valid)?.value

    private fun UserProfile.toUiState() = ProfileUiState(
        isLoading = false,
        name = name,
        values = mapOf(
            ProfileField.BIRTH_DATE to birthDate?.format(ParsePastDate.FORMAT).orEmpty(),
            ProfileField.WEIGHT to
                weightKg?.toString()?.removeSuffix(".0")?.replace('.', ',').orEmpty(),
            ProfileField.HEIGHT to heightCm?.toString().orEmpty()
        ),
        kidneyStage = kidneyStage,
        isOnDialysis = isOnDialysis,
        activityLevel = activityLevel,
        hasActivityRestriction = hasActivityRestriction,
        limits = limits.associate { it.type to it.amount.toInt().toString() },
        guidanceDate = limits.firstOrNull()?.effectiveDate
            ?.format(ParsePastDate.FORMAT).orEmpty(),
        sourceNote = limits.firstOrNull()?.sourceNote.orEmpty()
    )

    companion object {
        val Factory = viewModelFactory {
            initializer { ProfileViewModel(appContainer.profileRepository) }
        }
    }
}
