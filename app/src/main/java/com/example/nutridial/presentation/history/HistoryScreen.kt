package com.example.nutridial.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.presentation.common.ActivityCard
import com.example.nutridial.presentation.common.AddActivityButton
import com.example.nutridial.presentation.common.ConfirmDialog
import com.example.nutridial.presentation.common.HeroHeader
import com.example.nutridial.presentation.common.LimitedFontScale
import com.example.nutridial.presentation.common.ScanCard
import com.example.nutridial.presentation.common.StateContent
import com.example.nutridial.presentation.common.WeeklyActivityCard

private val TabLabels = listOf(R.string.history_tab_scans, R.string.history_tab_activities)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onResultClick: (String) -> Unit,
    onAddActivityClick: () -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory)
) {
    val scans by viewModel.scans.collectAsStateWithLifecycle()
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    var activityToDelete by remember { mutableStateOf<ActivityRecord?>(null) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    activityToDelete?.let { record ->
        ConfirmDialog(
            title = stringResource(R.string.activity_delete, record.activityType),
            message = stringResource(R.string.delete_warning),
            confirmLabel = stringResource(R.string.delete),
            onConfirm = {
                viewModel.deleteActivity(record.id)
                activityToDelete = null
            },
            onDismiss = { activityToDelete = null }
        )
    }
    Column(Modifier.fillMaxSize()) {
        HeroHeader(stringResource(R.string.nav_history))
        SingleChoiceSegmentedButtonRow(
            Modifier.fillMaxWidth().padding(start = 16.dp, top = 16.dp, end = 16.dp)
        ) {
            TabLabels.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    shape = SegmentedButtonDefaults.itemShape(index, TabLabels.size),
                    modifier = Modifier.heightIn(min = 52.dp)
                ) {
                    LimitedFontScale { Text(stringResource(label), maxLines = 1) }
                }
            }
        }
        if (selectedTab == 0) {
            StateContent(scans, R.string.history_scans_empty) { records ->
                RecordList {
                    items(records, key = { it.id }) { scan ->
                        ScanCard(scan, onClick = { onResultClick(scan.id) })
                    }
                }
            }
        } else {
            AddActivityButton(
                onAddActivityClick,
                Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
            )
            StateContent(activities, R.string.history_activities_empty) { history ->
                RecordList {
                    item { WeeklyActivityCard(history.summary) }
                    items(history.records, key = { it.id }) { record ->
                        ActivityCard(record, onDeleteClick = { activityToDelete = record })
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordList(content: LazyListScope.() -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}
