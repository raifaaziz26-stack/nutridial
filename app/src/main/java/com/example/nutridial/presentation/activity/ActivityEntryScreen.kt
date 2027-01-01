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

private val ActivityField.labelRes: Int
    get() = when (this) {
        ActivityField.TYPE -> R.string.activity_type_label
        ActivityField.DURATION -> R.string.activity_duration_label
        ActivityField.STEPS -> R.string.activity_steps_label
        ActivityField.DATE -> R.string.activity_date_label
        ActivityField.NOTES -> R.string.activity_notes_label
    }

private val ActivityField.errorRes: Int?
    get() = when (this) {
        ActivityField.TYPE -> R.string.activity_type_error
        ActivityField.DURATION -> R.string.activity_duration_error
        ActivityField.STEPS -> R.string.activity_steps_error
        ActivityField.DATE -> R.string.profile_date_error
        ActivityField.NOTES -> null
    }

@Composable
fun ActivityEntryScreen(
    /** Called to leave the screen, both on back and once the activity is saved. */
    onDone: () -> Unit,
    viewModel: ActivityEntryViewModel = viewModel(factory = ActivityEntryViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSaved) { if (state.isSaved) onDone() }

    ScrollingScreen(
        Modifier.imePadding(),
        hero = {
            HeroHeader(stringResource(R.string.activity_add), onBackClick = onDone) {
                Text(
                    stringResource(R.string.activity_help),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    ) {
        AppCard {
            ActivityField.entries.forEach { field ->
                FormField(
                    value = state.values[field].orEmpty(),
                    onValueChange = { viewModel.onValueChange(field, it) },
                    label = stringResource(field.labelRes),
                    error = field.errorRes?.takeIf { field in state.invalidFields }
                        ?.let { stringResource(it) },
                    keyboardType = when (field) {
                        ActivityField.DURATION, ActivityField.STEPS -> KeyboardType.Number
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
