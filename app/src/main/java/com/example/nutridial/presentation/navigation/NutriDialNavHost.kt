package com.example.nutridial.presentation.navigation

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.nutridial.presentation.activity.ActivityEntryScreen
import com.example.nutridial.presentation.activity.ActivityEntryViewModel.Companion.MINUTES_ARG
import com.example.nutridial.presentation.activity.ActivityEntryViewModel.Companion.TYPE_ARG
import com.example.nutridial.presentation.activity.ActivityScreen
import com.example.nutridial.presentation.activity.PlanEntryScreen
import com.example.nutridial.presentation.history.HistoryScreen
import com.example.nutridial.presentation.home.HomeScreen
import com.example.nutridial.presentation.product.ProductScreen
import com.example.nutridial.presentation.product.ProductViewModel.Companion.BARCODE_ARG
import com.example.nutridial.presentation.profile.ProfileScreen
import com.example.nutridial.presentation.result.ScanResultScreen
import com.example.nutridial.presentation.result.ScanResultViewModel.Companion.SCAN_ID_ARG
import com.example.nutridial.presentation.scan.ScanScreen

private const val RESULT_ROUTE = "result"
private const val PRODUCT_ROUTE = "product"
private const val ACTIVITY_ENTRY_PATH = "activity/new"
private const val ACTIVITY_ENTRY_ROUTE =
    "$ACTIVITY_ENTRY_PATH?$TYPE_ARG={$TYPE_ARG}&$MINUTES_ARG={$MINUTES_ARG}"
private const val PLAN_ENTRY_ROUTE = "activity/plan/new"

@Composable
fun NutriDialNavHost(
    navController: NavHostController,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val openResult: (String) -> Unit = { id ->
        navController.navigate("$RESULT_ROUTE/$id") { launchSingleTop = true }
    }
    val openActivityEntry: () -> Unit = {
        navController.navigate(ACTIVITY_ENTRY_PATH) { launchSingleTop = true }
    }
    val openPrefilledActivityEntry: (String, Int?) -> Unit = { type, minutes ->
        // Users type the name themselves, so it can contain characters such as / or &.
        val arguments = "$TYPE_ARG=${Uri.encode(type)}" +
            minutes?.let { "&$MINUTES_ARG=$it" }.orEmpty()
        navController.navigate("$ACTIVITY_ENTRY_PATH?$arguments") { launchSingleTop = true }
    }

    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier,
        // Short, and skipped when animations are turned off on the phone.
        enterTransition = { fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 24 } },
        exitTransition = { fadeOut(tween(120)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = {
            fadeOut(tween(160)) + slideOutVertically(tween(160)) { it / 24 }
        }
    ) {
        composable(TopLevelDestination.HOME.route) {
            HomeScreen(
                onScanClick = { navController.navigateToTopLevel(TopLevelDestination.SCAN) },
                onResultClick = openResult,
                onAddActivityClick = openActivityEntry,
                onRecommendationsClick = {
                    navController.navigateToTopLevel(TopLevelDestination.ACTIVITY)
                }
            )
        }
        composable(TopLevelDestination.SCAN.route) {
            ScanScreen(
                onBarcodeDetected = { barcode ->
                    navController.navigate("$PRODUCT_ROUTE/$barcode") { launchSingleTop = true }
                }
            )
        }
        composable(TopLevelDestination.ACTIVITY.route) {
            ActivityScreen(
                onAddActivityClick = openActivityEntry,
                onAddPlanClick = {
                    navController.navigate(PLAN_ENTRY_ROUTE) { launchSingleTop = true }
                },
                onRecordClick = openPrefilledActivityEntry,
                onOpenProfileClick = {
                    navController.navigateToTopLevel(TopLevelDestination.PROFILE)
                }
            )
        }
        composable(TopLevelDestination.HISTORY.route) {
            HistoryScreen(onResultClick = openResult)
        }
        composable(TopLevelDestination.PROFILE.route) { ProfileScreen(onSignOut) }
        composable(PLAN_ENTRY_ROUTE) {
            PlanEntryScreen(
                onDone = { navController.popBackStack(PLAN_ENTRY_ROUTE, inclusive = true) }
            )
        }
        composable(
            ACTIVITY_ENTRY_ROUTE,
            arguments = listOf(TYPE_ARG, MINUTES_ARG).map { name ->
                navArgument(name) { nullable = true }
            }
        ) {
            ActivityEntryScreen(
                onDone = { navController.popBackStack(ACTIVITY_ENTRY_ROUTE, inclusive = true) }
            )
        }
        composable("$PRODUCT_ROUTE/{$BARCODE_ARG}") {
            ProductScreen(onBackClick = { navController.popBackStack() })
        }
        composable("$RESULT_ROUTE/{$SCAN_ID_ARG}") {
            ScanResultScreen(onBackClick = { navController.popBackStack() })
        }
    }
}

/** Switches tabs, keeping each tab's state and a single copy of it on the back stack. */
fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
