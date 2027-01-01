package com.example.nutridial.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.nutridial.R

enum class TopLevelDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int
) {
    HOME("home", R.string.nav_home, R.drawable.ic_home),
    SCAN("scan", R.string.nav_scan, R.drawable.ic_scan),
    ACTIVITY("activity", R.string.nav_activity, R.drawable.ic_activity),
    HISTORY("history", R.string.nav_history, R.drawable.ic_history),
    PROFILE("profile", R.string.nav_profile, R.drawable.ic_profile)
}
