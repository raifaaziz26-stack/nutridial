package com.example.nutridial.presentation.activity

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.presentation.common.AppCard
import com.example.nutridial.presentation.common.FormField
import com.example.nutridial.presentation.common.HeroHeader
import com.example.nutridial.presentation.common.ScrollingScreen

private val PlanField.labelRes: Int
    get() = when (this) {
        PlanField.TYPE -> R.string.plan_type_label
        PlanField.DURATION -> R.string.plan_duration_label
        PlanField.TIMES_PER_WEEK -> R.string.plan_times_label
        PlanField.NOTES -> R.string.activity_notes_label
    }

private val PlanField.errorRes: Int?
    get() = when (this) {
        PlanField.TYPE -> R.string.activity_type_error
        PlanField.DURATION -> R.string.plan_duration_error
        PlanField.TIMES_PER_WEEK -> R.string.plan_times_error
        PlanField.NOTES -> null
    }

@Composable
fun PlanEntryScreen(
    /** Called to leave the screen, both on back and once the plan is saved. */
    onDone: () -> Unit,
    viewModel: PlanEntryViewModel = viewModel(factory = PlanEntryViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSaved) { if (state.isSaved) onDone() }

    ScrollingScreen(
        Modifier.imePadding(),
        hero = {
            HeroHeader(stringResource(R.string.plan_add), onBackClick = onDone) {
                Text(
                    stringResource(R.string.plan_help),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    ) {
        AppCard {
            PlanField.entries.forEach { field ->
                FormField(
                    value = state.values[field].orEmpty(),
                    onValueChange = { viewModel.onValueChange(field, it) },
                    label = stringResource(field.labelRes),
                    error = field.errorRes?.takeIf { field in state.invalidFields }
                        ?.let { stringResource(it) },
                    keyboardType = when (field) {
                        PlanField.DURATION, PlanField.TIMES_PER_WEEK -> KeyboardType.Number
                        else -> KeyboardType.Text
                    }
                )
            }
        }
        Button(
            onClick = viewModel::save,
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text(stringResource(R.string.profile_save))
        }
    }
}
