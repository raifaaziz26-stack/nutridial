package com.example.nutridial.presentation.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.nutridial.R
import com.example.nutridial.presentation.common.PlaceholderScreen

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        titleRes = R.string.nav_profile,
        messageRes = R.string.profile_placeholder,
        modifier = modifier
    )
}
