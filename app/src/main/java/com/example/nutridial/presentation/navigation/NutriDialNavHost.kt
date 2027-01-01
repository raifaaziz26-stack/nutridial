package com.example.nutridial.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.nutridial.presentation.history.HistoryScreen
import com.example.nutridial.presentation.home.HomeScreen
import com.example.nutridial.presentation.profile.ProfileScreen
import com.example.nutridial.presentation.scan.ScanScreen

@Composable
fun NutriDialNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier
    ) {
        composable(TopLevelDestination.HOME.route) { HomeScreen() }
        composable(TopLevelDestination.SCAN.route) { ScanScreen() }
        composable(TopLevelDestination.HISTORY.route) { HistoryScreen() }
        composable(TopLevelDestination.PROFILE.route) { ProfileScreen() }
    }
}
