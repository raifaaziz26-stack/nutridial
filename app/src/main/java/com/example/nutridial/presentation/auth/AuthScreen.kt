package com.example.nutridial.presentation.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.presentation.common.AppCard
import com.example.nutridial.presentation.common.Disclaimer
import com.example.nutridial.presentation.common.FormField
import com.example.nutridial.presentation.common.HeroHeader
import com.example.nutridial.presentation.common.LoadingIndicator
import com.example.nutridial.presentation.common.ScrollingScreen

private val AuthField.labelRes: Int
    get() = when (this) {
        AuthField.NAME -> R.string.profile_name
        AuthField.USERNAME -> R.string.auth_username
        AuthField.PASSWORD -> R.string.auth_password
        AuthField.CONFIRMATION -> R.string.auth_confirmation
    }

private val AuthField.errorRes: Int
    get() = when (this) {
        AuthField.NAME -> R.string.auth_name_error
        AuthField.USERNAME -> R.string.auth_username_error
        AuthField.PASSWORD -> R.string.auth_password_error
        AuthField.CONFIRMATION -> R.string.auth_confirmation_error
    }

private val AuthFailure.messageRes: Int
    get() = when (this) {
        AuthFailure.USERNAME_TAKEN -> R.string.auth_username_taken
        AuthFailure.WRONG_CREDENTIALS -> R.string.auth_wrong_credentials
    }

/** The login page, or the register page when the state says so. */
@Composable
fun AuthScreen(viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var isPasswordVisible by remember { mutableStateOf(false) }
    val isRegistering = state.isRegistering
    BackHandler(enabled = isRegistering) { viewModel.showRegister(false) }

    ScrollingScreen(
        hero = {
            HeroHeader(
                stringResource(
                    if (isRegistering) R.string.auth_register else R.string.auth_login_title
                ),
                showLogo = true
            ) {
                Text(
                    stringResource(
                        if (isRegistering) R.string.auth_register_help else R.string.home_intro
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    ) {
        AppCard {
            val fields = if (isRegistering) {
                AuthField.entries
            } else {
                listOf(AuthField.USERNAME, AuthField.PASSWORD)
            }
            fields.forEach { field ->
                val isPassword = field == AuthField.PASSWORD || field == AuthField.CONFIRMATION
                FormField(
                    value = state.values[field].orEmpty(),
                    onValueChange = { viewModel.onValueChange(field, it) },
                    label = stringResource(field.labelRes),
                    enabled = !state.isWorking,
                    error = if (field in state.invalidFields) stringResource(field.errorRes) else null,
                    keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text,
                    visualTransformation = if (isPassword && !isPasswordVisible) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    }
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(isPasswordVisible, role = Role.Checkbox) { isPasswordVisible = it },
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = isPasswordVisible, onCheckedChange = null)
                Text(
                    stringResource(R.string.auth_show_password),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            if (isRegistering) {
                Text(
                    stringResource(R.string.auth_no_recovery),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            state.failure?.let {
                Text(
                    stringResource(it.messageRes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
            Button(
                onClick = viewModel::submit,
                enabled = !state.isWorking,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            ) {
                Text(
                    stringResource(
                        if (isRegistering) R.string.auth_register_button else R.string.auth_login
                    )
                )
            }
            if (state.isWorking) LoadingIndicator()
        }
        TextButton(
            onClick = { viewModel.showRegister(!isRegistering) },
            enabled = !state.isWorking,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Text(
                stringResource(
                    if (isRegistering) R.string.auth_go_to_login else R.string.auth_go_to_register
                )
            )
        }
        Disclaimer()
    }
}
