package com.example.nutridial.presentation.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.nutridial.AppContainer
import com.example.nutridial.NutriDialApplication
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data object Error : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
}

fun <T> List<T>.toUiState(): UiState<List<T>> =
    if (isEmpty()) UiState.Empty else UiState.Success(this)

fun <T> Flow<UiState<T>>.stateIn(viewModel: ViewModel): StateFlow<UiState<T>> =
    catch { emit(UiState.Error) }
        .stateIn(viewModel.viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

val CreationExtras.appContainer: AppContainer
    get() = (this[APPLICATION_KEY] as NutriDialApplication).container
