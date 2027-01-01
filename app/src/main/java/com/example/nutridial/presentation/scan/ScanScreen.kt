package com.example.nutridial.presentation.scan

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.nutridial.R
import com.example.nutridial.presentation.common.PlaceholderScreen

@Composable
fun ScanScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        titleRes = R.string.nav_scan,
        messageRes = R.string.scan_placeholder,
        modifier = modifier
    )
}
