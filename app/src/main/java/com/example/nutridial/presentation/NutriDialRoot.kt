package com.example.nutridial.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.presentation.auth.AuthScreen
import com.example.nutridial.presentation.common.StateContent
import com.example.nutridial.presentation.common.StatusBarBackground
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.profile.SetupScreen

/** Decides between signing in, the data page for new accounts, and the app itself. */
@Composable
fun NutriDialRoot(viewModel: SessionViewModel = viewModel(factory = SessionViewModel.Factory)) {
    val state by viewModel.account.collectAsStateWithLifecycle()
    val account = (state as? UiState.Success)?.data

    if (account != null && account.hasFinishedSetup) {
        // A new key gives every account its own navigation state and view models.
        key(account.id) { NutriDialApp(onSignOut = viewModel::signOut) }
        return
    }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box {
            Box(Modifier.safeDrawingPadding()) {
                when {
                    account != null -> SetupScreen(account.id, onFinished = viewModel::finishSetup)
                    state == UiState.Empty -> AuthScreen()
                    else -> StateContent(state, R.string.error_loading) {}
                }
            }
            StatusBarBackground()
        }
    }
}
