package com.example.nutridial.presentation.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.domain.model.ActivityLevel
import com.example.nutridial.domain.model.KidneyStage
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.presentation.common.AppCard
import com.example.nutridial.presentation.common.ConfirmDialog
import com.example.nutridial.presentation.common.Disclaimer
import com.example.nutridial.presentation.common.FormField
import com.example.nutridial.presentation.common.HeroHeader
import com.example.nutridial.presentation.common.ScrollingScreen
import com.example.nutridial.presentation.common.SectionTitle
import com.example.nutridial.presentation.common.labelRes

@Composable
fun ProfileScreen(
    onSignOut: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var isConfirmingSignOut by remember { mutableStateOf(false) }
    if (isConfirmingSignOut) {
        ConfirmDialog(
            title = stringResource(R.string.auth_sign_out_title),
            message = stringResource(R.string.auth_sign_out_warning),
            confirmLabel = stringResource(R.string.auth_sign_out),
            onConfirm = {
                isConfirmingSignOut = false
                onSignOut()
            },
            onDismiss = { isConfirmingSignOut = false }
        )
    }

    ScrollingScreen(
        Modifier.imePadding(),
        hero = {
            HeroHeader(stringResource(R.string.nav_profile)) {
                if (state.name.isNotBlank()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Initial(state.name)
                        Text(state.name.trim(), style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    ) {
        AppCard {
            FormField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = stringResource(R.string.profile_name),
                enabled = !state.isLoading
            )
        }
        ProfileFields(state, viewModel)
        Text(
            stringResource(R.string.profile_storage_notice),
            style = MaterialTheme.typography.bodyMedium
        )
        Button(
            onClick = viewModel::save,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text(stringResource(R.string.profile_save))
        }
        SaveFeedback(state)
        OutlinedButton(
            onClick = { isConfirmingSignOut = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text(stringResource(R.string.auth_sign_out))
        }
        Disclaimer()
    }
}

private val ProfileField.labelRes: Int
    get() = when (this) {
        ProfileField.BIRTH_DATE -> R.string.profile_birth_date
        ProfileField.WEIGHT -> R.string.profile_weight
        ProfileField.HEIGHT -> R.string.profile_height
    }

private val ProfileField.errorRes: Int
    get() = when (this) {
        ProfileField.BIRTH_DATE -> R.string.profile_date_error
        ProfileField.WEIGHT -> R.string.profile_weight_error
        ProfileField.HEIGHT -> R.string.profile_height_error
    }

private val KidneyStage.labelRes: Int
    get() = when (this) {
        KidneyStage.STAGE_1 -> R.string.kidney_stage_1
        KidneyStage.STAGE_2 -> R.string.kidney_stage_2
        KidneyStage.STAGE_3A -> R.string.kidney_stage_3a
        KidneyStage.STAGE_3B -> R.string.kidney_stage_3b
        KidneyStage.STAGE_4 -> R.string.kidney_stage_4
        KidneyStage.STAGE_5 -> R.string.kidney_stage_5
    }

private val ActivityLevel.labelRes: Int
    get() = when (this) {
        ActivityLevel.RARELY -> R.string.activity_level_rarely
        ActivityLevel.SOMETIMES -> R.string.activity_level_sometimes
        ActivityLevel.REGULARLY -> R.string.activity_level_regularly
    }

/** Everything in the profile except the name. All of it is optional. */
@Composable
fun ProfileFields(state: ProfileUiState, viewModel: ProfileViewModel) {
    SectionTitle(R.string.profile_personal_title)
    AppCard {
        Text(stringResource(R.string.profile_personal_help), style = MaterialTheme.typography.bodyLarge)
        ProfileField.entries.forEach { field ->
            FormField(
                value = state.values[field].orEmpty(),
                onValueChange = { viewModel.onValueChange(field, it) },
                label = stringResource(field.labelRes),
                enabled = !state.isLoading,
                error = if (field in state.invalidFields) stringResource(field.errorRes) else null,
                keyboardType = when (field) {
                    ProfileField.BIRTH_DATE -> KeyboardType.Text
                    ProfileField.WEIGHT -> KeyboardType.Decimal
                    ProfileField.HEIGHT -> KeyboardType.Number
                }
            )
        }
    }
    SectionTitle(R.string.profile_kidney_title)
    AppCard {
        Text(stringResource(R.string.profile_kidney_help), style = MaterialTheme.typography.bodyLarge)
        Choice(
            labelRes = R.string.profile_kidney_stage,
            options = KidneyStage.entries.map { it to it.labelRes },
            selected = state.kidneyStage,
            enabled = !state.isLoading,
            onSelect = viewModel::onKidneyStageChange
        )
        Choice(
            labelRes = R.string.profile_dialysis,
            options = listOf(true to R.string.yes, false to R.string.no),
            selected = state.isOnDialysis,
            enabled = !state.isLoading,
            onSelect = viewModel::onDialysisChange
        )
    }
    SectionTitle(R.string.profile_activity_title)
    AppCard {
        Text(stringResource(R.string.profile_activity_help), style = MaterialTheme.typography.bodyLarge)
        Choice(
            labelRes = R.string.profile_activity_level,
            options = ActivityLevel.entries.map { it to it.labelRes },
            selected = state.activityLevel,
            enabled = !state.isLoading,
            onSelect = viewModel::onActivityLevelChange
        )
        Choice(
            labelRes = R.string.profile_activity_restriction,
            options = listOf(true to R.string.yes, false to R.string.no),
            selected = state.hasActivityRestriction,
            enabled = !state.isLoading,
            onSelect = viewModel::onActivityRestrictionChange
        )
    }
    SectionTitle(R.string.profile_limits_title)
    AppCard {
        Text(stringResource(R.string.profile_limits_help), style = MaterialTheme.typography.bodyLarge)
        NutrientType.entries.forEach { type ->
            FormField(
                value = state.limits[type].orEmpty(),
                onValueChange = { viewModel.onLimitChange(type, it) },
                label = stringResource(
                    R.string.profile_limit_label,
                    stringResource(type.labelRes)
                ),
                enabled = !state.isLoading,
                error = if (type in state.invalidLimits) {
                    stringResource(R.string.profile_limit_error)
                } else {
                    null
                },
                keyboardType = KeyboardType.Number
            )
        }
        FormField(
            value = state.guidanceDate,
            onValueChange = viewModel::onDateChange,
            label = stringResource(R.string.profile_date),
            enabled = !state.isLoading,
            error = if (state.isDateInvalid) stringResource(R.string.profile_date_error) else null
        )
        FormField(
            value = state.sourceNote,
            onValueChange = viewModel::onSourceNoteChange,
            label = stringResource(R.string.profile_source_note),
            enabled = !state.isLoading
        )
    }
}

@Composable
private fun Initial(name: String) {
    Box(
        Modifier.size(56.dp).background(Color.White.copy(alpha = 0.2f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // The full name is right next to it.
        Text(
            name.trim().take(1).uppercase(),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }
}

/** Tapping the selected option again clears the answer. */
@Composable
private fun <T : Any> Choice(
    @StringRes labelRes: Int,
    options: List<Pair<T, Int>>,
    selected: T?,
    enabled: Boolean,
    onSelect: (T?) -> Unit
) {
    Column {
        Text(stringResource(labelRes), style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (option, optionLabelRes) ->
                val isSelected = option == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(if (isSelected) null else option) },
                    enabled = enabled,
                    label = {
                        Text(
                            stringResource(optionLabelRes),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    leadingIcon = if (isSelected) {
                        { Icon(painterResource(R.drawable.ic_check), contentDescription = null) }
                    } else {
                        null
                    }
                )
            }
        }
    }
}

@Composable
fun SaveFeedback(state: ProfileUiState) {
    val feedback = when {
        state.isSaved -> R.string.profile_saved
        state.hasInvalidInput -> R.string.profile_not_saved
        else -> return
    }
    Text(
        stringResource(feedback),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}
