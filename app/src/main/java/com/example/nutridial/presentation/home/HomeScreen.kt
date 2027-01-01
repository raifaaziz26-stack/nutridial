package com.example.nutridial.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.nutridial.R
import com.example.nutridial.presentation.common.PlaceholderScreen

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        titleRes = R.string.nav_home,
        messageRes = R.string.home_placeholder,
        modifier = modifier
    )
}
