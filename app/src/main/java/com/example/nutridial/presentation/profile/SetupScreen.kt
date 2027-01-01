package com.example.nutridial.presentation.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.presentation.common.Disclaimer
import com.example.nutridial.presentation.common.HeroHeader
import com.example.nutridial.presentation.common.ScrollingScreen

/** Shown once after registering. Everything on it is optional and can be changed in Profil. */
@Composable
fun SetupScreen(
    accountId: Long,
    onFinished: () -> Unit,
    viewModel: ProfileViewModel = viewModel(
        key = "setup-$accountId",
        factory = ProfileViewModel.Factory
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isSaved) { if (state.isSaved) onFinished() }

    ScrollingScreen(
        hero = {
            HeroHeader(stringResource(R.string.setup_title), showLogo = true) {
                Text(stringResource(R.string.setup_help), style = MaterialTheme.typography.bodyLarge)
            }
        }
    ) {
        OutlinedButton(onFinished, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.setup_skip))
        }
        ProfileFields(state, viewModel)
        Button(
            onClick = viewModel::save,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text(stringResource(R.string.setup_save))
        }
        SaveFeedback(state)
        Disclaimer()
    }
}
