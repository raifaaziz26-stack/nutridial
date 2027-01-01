package com.example.nutridial.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.Account
import com.example.nutridial.domain.repository.AccountRepository
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.common.appContainer
import com.example.nutridial.presentation.common.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SessionViewModel(private val repository: AccountRepository) : ViewModel() {
    /** [UiState.Empty] means nobody is signed in. */
    val account: StateFlow<UiState<Account>> = repository.current
        .map { if (it == null) UiState.Empty else UiState.Success(it) }
        .stateIn(this)

    fun finishSetup() {
        viewModelScope.launch { repository.finishSetup() }
    }

    fun signOut() {
        viewModelScope.launch { repository.signOut() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { SessionViewModel(appContainer.accountRepository) }
        }
    }
}
