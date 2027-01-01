package com.example.nutridial.presentation.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.NutrientAnalysis
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.presentation.common.Disclaimer
import com.example.nutridial.presentation.common.SampleDataBanner
import com.example.nutridial.presentation.common.ScreenTitle
import com.example.nutridial.presentation.common.ScrollingScreen
import com.example.nutridial.presentation.common.SectionTitle
import com.example.nutridial.presentation.common.StateContent
import com.example.nutridial.presentation.common.StatusLabel
import com.example.nutridial.presentation.common.displayText
import com.example.nutridial.presentation.common.formatNumber
import com.example.nutridial.presentation.common.labelRes
import com.example.nutridial.presentation.common.symbol

@Composable
fun ScanResultScreen(
    onBackClick: () -> Unit,
    viewModel: ScanResultViewModel = viewModel(factory = ScanResultViewModel.Factory)
) {
    val state by viewModel.scan.collectAsStateWithLifecycle()

    ScrollingScreen {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(
                    painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back)
                )
            }
            ScreenTitle(stringResource(R.string.result_title))
        }
        StateContent(state, R.string.result_not_found) { scan ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SampleDataBanner()
                ProductSummary(scan)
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
private fun ProductSummary(scan: ScanHistory) {
    val unavailable = stringResource(R.string.data_unavailable)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            scan.productName ?: stringResource(R.string.product_name_unavailable),
            style = MaterialTheme.typography.titleLarge
        )
        LabeledText(R.string.result_brand, scan.brand ?: unavailable)
        LabeledText(R.string.result_serving_size, scan.servingSize ?: unavailable)
        LabeledText(R.string.result_barcode, scan.barcode)
        LabeledText(R.string.result_source, scan.source)
    }
}

@Composable
private fun LabeledText(labelRes: Int, value: String) {
    Text("${stringResource(labelRes)}: $value", style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun NutrientCard(analysis: NutrientAnalysis) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(analysis.value.type.labelRes),
                style = MaterialTheme.typography.titleMedium
            )
            LabeledText(R.string.result_product_value, analysis.value.displayText())
            LabeledText(R.string.result_limit, analysis.limit.displayText())
            StatusLabel(analysis.status)
            Text(analysis.explanation(), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun NutrientAnalysis.explanation(): String = when (status) {
    AnalysisStatus.EXCEEDS_LIMIT -> {
        val excess = excess
        val limit = limit
        if (excess != null && limit != null) {
            stringResource(
                R.string.explain_exceeds,
                "${formatNumber(excess)} ${limit.unit.symbol()}"
            )
        } else {
            stringResource(R.string.status_exceeds)
        }
    }
    AnalysisStatus.WITHIN_LIMIT -> stringResource(R.string.explain_within)
    AnalysisStatus.DATA_UNAVAILABLE -> stringResource(R.string.explain_unavailable)
    AnalysisStatus.LIMIT_NOT_SET -> stringResource(R.string.explain_limit_not_set)
    AnalysisStatus.NOT_COMPARABLE -> stringResource(R.string.explain_not_comparable)
}

@Composable
private fun Ingredients(scan: ScanHistory) {
    Text(
        scan.ingredientsText ?: stringResource(R.string.data_unavailable),
        style = MaterialTheme.typography.bodyLarge
    )
    if (scan.ingredientsText != null) {
        Text(
            if (scan.phosphateKeywords.isEmpty()) {
                stringResource(R.string.phosphate_not_detected)
            } else {
                stringResource(
                    R.string.phosphate_detected,
                    scan.phosphateKeywords.joinToString()
                )
            },
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
