package com.example.nutridial.presentation.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.presentation.common.Disclaimer
import com.example.nutridial.presentation.common.ScreenTitle
import com.example.nutridial.presentation.common.ScrollingScreen
import com.example.nutridial.presentation.common.SectionTitle
import com.example.nutridial.presentation.common.labelRes

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ScrollingScreen(Modifier.imePadding()) {
        ScreenTitle(stringResource(R.string.nav_profile))
        FormField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = stringResource(R.string.profile_name),
            enabled = !state.isLoading
        )
        SectionTitle(R.string.profile_limits_title)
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
        Text(
            stringResource(R.string.profile_temporary_notice),
            style = MaterialTheme.typography.bodyMedium
        )
        Button(
            onClick = viewModel::save,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text(stringResource(R.string.profile_save))
        }
        val feedback = when {
            state.isSaved -> R.string.profile_saved
            state.invalidLimits.isNotEmpty() || state.isDateInvalid -> R.string.profile_not_saved
            else -> null
        }
        if (feedback != null) {
            Text(
                stringResource(feedback),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        Disclaimer()
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        enabled = enabled,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
