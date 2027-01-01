package com.example.nutridial.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.presentation.common.HeroHeader
import com.example.nutridial.presentation.common.ScanCard
import com.example.nutridial.presentation.common.StateContent

@Composable
fun HistoryScreen(
    onResultClick: (String) -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory)
) {
    val scans by viewModel.scans.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        HeroHeader(stringResource(R.string.nav_history)) {
            Text(stringResource(R.string.history_intro), style = MaterialTheme.typography.bodyLarge)
        }
        StateContent(scans, R.string.history_scans_empty) { records ->
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(records, key = { it.id }) { scan ->
                    ScanCard(scan, onClick = { onResultClick(scan.id) })
                }
            }
        }
    }
}
