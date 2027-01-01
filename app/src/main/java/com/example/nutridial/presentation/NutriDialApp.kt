package com.example.nutridial.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nutridial.presentation.common.LimitedFontScale
import com.example.nutridial.presentation.common.StatusBarBackground
import com.example.nutridial.presentation.navigation.NutriDialNavHost
import com.example.nutridial.presentation.navigation.TopLevelDestination
import com.example.nutridial.presentation.navigation.navigateToTopLevel

@Composable
fun NutriDialApp(
    navController: NavHostController = rememberNavController(),
    onSignOut: () -> Unit = {}
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (TopLevelDestination.entries.any { it.route == currentRoute }) {
                NutriDialNavigationBar(
                    currentRoute = currentRoute,
                    onDestinationClick = navController::navigateToTopLevel
                )
            }
        }
    ) { innerPadding ->
        Box {
            NutriDialNavHost(
                navController = navController,
                onSignOut = onSignOut,
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            )
            StatusBarBackground()
        }
    }
}

@Composable
private fun NutriDialNavigationBar(
    currentRoute: String?,
    onDestinationClick: (TopLevelDestination) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    NavigationBar(containerColor = colors.surfaceContainerLow) {
        TopLevelDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onDestinationClick(destination) },
                icon = {
                    Icon(
                        painter = painterResource(destination.iconRes),
                        // The visible label already names the item.
                        contentDescription = null
                    )
                },
                label = {
                    // The longest of the five labels is cut off on a phone when it gets larger.
                    LimitedFontScale(max = 1.15f) {
                        Text(
                            stringResource(destination.labelRes),
                            letterSpacing = 0.sp,
                            maxLines = 1
                        )
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onPrimary,
                    selectedTextColor = colors.primary,
                    indicatorColor = colors.primary
                )
            )
        }
    }
}
