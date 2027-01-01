package com.example.nutridial.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.presentation.common.ActivityCard
import com.example.nutridial.presentation.common.SampleDataBanner
import com.example.nutridial.presentation.common.ScanCard
import com.example.nutridial.presentation.common.ScreenTitle
import com.example.nutridial.presentation.common.StateContent
import com.example.nutridial.presentation.common.UiState

private val TabLabels = listOf(R.string.history_tab_scans, R.string.history_tab_activities)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onResultClick: (String) -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory)
) {
    val scans by viewModel.scans.collectAsStateWithLifecycle()
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        ScreenTitle(stringResource(R.string.nav_history), Modifier.padding(16.dp))
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            TabLabels.forEachIndexed { index, label ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(stringResource(label)) }
                )
            }
        }
        if (selectedTab == 0) {
            RecordList(scans, R.string.history_scans_empty, key = { it.id }) { scan ->
                ScanCard(scan, onClick = { onResultClick(scan.id) })
            }
        } else {
            RecordList(activities, R.string.history_activities_empty, key = { it.id }) {
                ActivityCard(it)
            }
        }
    }
}

@Composable
private fun <T> RecordList(
    state: UiState<List<T>>,
    emptyRes: Int,
    key: (T) -> Any,
    card: @Composable (T) -> Unit
) {
    StateContent(state, emptyRes) { records ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SampleDataBanner() }
            items(records, key = key) { card(it) }
        }
    }
}
