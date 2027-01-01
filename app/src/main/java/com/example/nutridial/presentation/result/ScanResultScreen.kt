package com.example.nutridial.presentation.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.presentation.common.ConfirmDialog
import com.example.nutridial.presentation.common.DateTimeFormat
import com.example.nutridial.presentation.common.Disclaimer
import com.example.nutridial.presentation.common.HeroHeader
import com.example.nutridial.presentation.common.Ingredients
import com.example.nutridial.presentation.common.NutrientCard
import com.example.nutridial.presentation.common.ProductHero
import com.example.nutridial.presentation.common.ProductSummary
import com.example.nutridial.presentation.common.ScrollingScreen
import com.example.nutridial.presentation.common.SectionTitle
import com.example.nutridial.presentation.common.StateContent
import com.example.nutridial.presentation.common.UiState

@Composable
fun ScanResultScreen(
    onBackClick: () -> Unit,
    viewModel: ScanResultViewModel = viewModel(factory = ScanResultViewModel.Factory)
) {
    val state by viewModel.scan.collectAsStateWithLifecycle()

    var isConfirmingDelete by remember { mutableStateOf(false) }
    if (isConfirmingDelete) {
        ConfirmDialog(
            title = stringResource(R.string.result_delete),
            message = stringResource(R.string.delete_warning),
            confirmLabel = stringResource(R.string.delete),
            onConfirm = {
                isConfirmingDelete = false
                viewModel.delete(onDeleted = onBackClick)
            },
            onDismiss = { isConfirmingDelete = false }
        )
    }

    val loaded = (state as? UiState.Success)?.data
    ScrollingScreen(
        hero = {
            if (loaded == null) {
                HeroHeader(stringResource(R.string.result_title), onBackClick = onBackClick)
            } else {
                ProductHero(loaded.productName, loaded.brand, onBackClick)
            }
        }
    ) {
        StateContent(state, R.string.result_not_found) { scan ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ProductSummary(
                    brand = scan.brand,
                    servingSize = scan.servingSize,
                    barcode = scan.barcode,
                    source = scan.source
                )
                Text(
                    stringResource(
                        R.string.result_snapshot_note,
                        DateTimeFormat.format(scan.scannedAt)
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                SectionTitle(R.string.result_analysis_title)
                scan.analyses.forEach { NutrientCard(it) }
                Ingredients(scan.ingredientsTexts, scan.phosphateKeywords)
                Disclaimer()
                OutlinedButton(
                    onClick = { isConfirmingDelete = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                ) {
                    Text(stringResource(R.string.result_delete))
                }
            }
        }
    }
}
