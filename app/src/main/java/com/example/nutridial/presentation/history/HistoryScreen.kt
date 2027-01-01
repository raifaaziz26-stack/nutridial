package com.example.nutridial.presentation.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.nutridial.R
import com.example.nutridial.presentation.common.PlaceholderScreen

@Composable
fun HistoryScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        titleRes = R.string.nav_history,
        messageRes = R.string.history_placeholder,
        modifier = modifier
    )
}
