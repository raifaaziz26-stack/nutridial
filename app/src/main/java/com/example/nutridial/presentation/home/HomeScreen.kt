package com.example.nutridial.presentation.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.presentation.common.ActivityCard
import com.example.nutridial.presentation.common.AddActivityButton
import com.example.nutridial.presentation.common.Disclaimer
import com.example.nutridial.presentation.common.HeroButton
import com.example.nutridial.presentation.common.HeroHeader
import com.example.nutridial.presentation.common.ScanCard
import com.example.nutridial.presentation.common.ScrollingScreen
import com.example.nutridial.presentation.common.SectionTitle
import com.example.nutridial.presentation.common.StateContent
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.common.WeeklyActivityCard

@Composable
fun HomeScreen(
    onScanClick: () -> Unit,
    onResultClick: (String) -> Unit,
    onAddActivityClick: () -> Unit,
    onRecommendationsClick: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val latestScan by viewModel.latestScan.collectAsStateWithLifecycle()
    val latestActivity by viewModel.latestActivity.collectAsStateWithLifecycle()

    val week by viewModel.week.collectAsStateWithLifecycle()
    val name by viewModel.name.collectAsStateWithLifecycle()

    ScrollingScreen(
        hero = {
            HeroHeader(
                (name as? UiState.Success)?.let { stringResource(R.string.home_greeting, it.data) }
                    ?: stringResource(R.string.nav_home)
            ) {
                Text(stringResource(R.string.home_intro), style = MaterialTheme.typography.bodyLarge)
                HeroButton(R.drawable.ic_scan, R.string.home_scan_button, onScanClick)
            }
        }
    ) {
        SectionTitle(R.string.home_latest_scan)
        StateContent(latestScan, R.string.history_scans_empty) { scan ->
            ScanCard(scan, onClick = { onResultClick(scan.id) })
        }
        SectionTitle(R.string.home_latest_activity)
        (week as? UiState.Success)?.let { WeeklyActivityCard(it.data) }
        StateContent(latestActivity, R.string.history_activities_empty) { ActivityCard(it) }
        AddActivityButton(onAddActivityClick)
        OutlinedButton(onRecommendationsClick, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.home_recommendations), textAlign = TextAlign.Center)
        }
        Disclaimer()
    }
}
