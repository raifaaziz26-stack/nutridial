package com.example.nutridial.presentation.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.presentation.common.DetailHeader
import com.example.nutridial.presentation.common.Disclaimer
import com.example.nutridial.presentation.common.NutrientCard
import com.example.nutridial.presentation.common.PhosphateNote
import com.example.nutridial.presentation.common.ProductSummary
import com.example.nutridial.presentation.common.SampleDataBanner
import com.example.nutridial.presentation.common.ScrollingScreen
import com.example.nutridial.presentation.common.SectionTitle
import com.example.nutridial.presentation.common.StateContent

@Composable
fun ScanResultScreen(
    onBackClick: () -> Unit,
    viewModel: ScanResultViewModel = viewModel(factory = ScanResultViewModel.Factory)
) {
    val state by viewModel.scan.collectAsStateWithLifecycle()

    ScrollingScreen {
        DetailHeader(R.string.result_title, onBackClick)
        StateContent(state, R.string.result_not_found) { scan ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SampleDataBanner()
                ProductSummary(
                    name = scan.productName,
                    brand = scan.brand,
                    servingSize = scan.servingSize,
                    barcode = scan.barcode,
                    source = scan.source
                )
                SectionTitle(R.string.result_analysis_title)
                scan.analyses.forEach { NutrientCard(it) }
                SectionTitle(R.string.result_ingredients_title)
                Ingredients(scan)
                Disclaimer()
            }
        }
    }
}

@Composable
private fun Ingredients(scan: ScanHistory) {
    Text(
        scan.ingredientsText ?: stringResource(R.string.data_unavailable),
        style = MaterialTheme.typography.bodyLarge
    )
    if (scan.ingredientsText != null) PhosphateNote(scan.phosphateKeywords)
}
