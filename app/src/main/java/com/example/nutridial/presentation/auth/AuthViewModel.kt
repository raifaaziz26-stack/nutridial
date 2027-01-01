package com.example.nutridial.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.repository.AccountRepository
import com.example.nutridial.domain.usecase.IsValidPassword
import com.example.nutridial.domain.usecase.NormalizeUsername
import com.example.nutridial.presentation.common.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthField { NAME, USERNAME, PASSWORD, CONFIRMATION }

enum class AuthFailure { USERNAME_TAKEN, WRONG_CREDENTIALS }

data class AuthUiState(
    val isRegistering: Boolean = false,
    val values: Map<AuthField, String> = emptyMap(),
    val invalidFields: Set<AuthField> = emptySet(),
    val failure: AuthFailure? = null,
    val isWorking: Boolean = false
)

class AuthViewModel(private val repository: AccountRepository) : ViewModel() {
    private val normalizeUsername = NormalizeUsername()
    private val isValidPassword = IsValidPassword()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onValueChange(field: AuthField, value: String) = _uiState.update {
        it.copy(
            values = it.values + (field to value),
            invalidFields = it.invalidFields - field,
            failure = null
        )
    }

    /** Switches between the login and register pages and clears the form. */
    fun showRegister(isRegistering: Boolean) {
        if (!_uiState.value.isWorking) _uiState.value = AuthUiState(isRegistering)
    }

    fun submit() {
        val form = _uiState.value
        if (form.isWorking) return

        val name = form.values[AuthField.NAME].orEmpty().trim()
        val username = normalizeUsername(form.values[AuthField.USERNAME].orEmpty())
        val password = form.values[AuthField.PASSWORD].orEmpty()

        if (form.isRegistering) {
            val invalidFields = buildSet {
                if (name.isEmpty()) add(AuthField.NAME)
                if (username == null) add(AuthField.USERNAME)
                if (!isValidPassword(password)) add(AuthField.PASSWORD)
                if (form.values[AuthField.CONFIRMATION].orEmpty() != password) {
                    add(AuthField.CONFIRMATION)
                }
            }
            if (username == null || invalidFields.isNotEmpty()) {
                _uiState.update { it.copy(invalidFields = invalidFields) }
                return
            }
            run(AuthFailure.USERNAME_TAKEN) { repository.register(name, username, password) }
        } else {
            // Which of the two is wrong is not revealed.
            run(AuthFailure.WRONG_CREDENTIALS) {
                username != null && repository.signIn(username, password)
            }
        }
    }

    private fun run(failure: AuthFailure, action: suspend () -> Boolean) {
        _uiState.update { it.copy(isWorking = true, failure = null) }
        viewModelScope.launch {
            val isSuccessful = action()
            _uiState.update {
                // On success the passwords must not stay in memory.
                if (isSuccessful) AuthUiState() else it.copy(isWorking = false, failure = failure)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { AuthViewModel(appContainer.accountRepository) }
        }
    }
}
