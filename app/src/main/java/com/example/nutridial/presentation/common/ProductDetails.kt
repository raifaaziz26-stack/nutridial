package com.example.nutridial.presentation.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.nutridial.R
import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.NutrientAnalysis

@Composable
fun DetailHeader(@StringRes titleRes: Int, onBackClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBackClick) {
            Icon(
                painterResource(R.drawable.ic_back),
                contentDescription = stringResource(R.string.back)
            )
        }
        ScreenTitle(stringResource(titleRes))
    }
}

@Composable
fun ProductSummary(
    name: String?,
    brand: String?,
    servingSize: String?,
    barcode: String,
    source: String
) {
    val unavailable = stringResource(R.string.data_unavailable)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            name ?: stringResource(R.string.product_name_unavailable),
            style = MaterialTheme.typography.titleLarge
        )
        LabeledText(R.string.result_brand, brand ?: unavailable)
        LabeledText(R.string.result_serving_size, servingSize ?: unavailable)
        LabeledText(R.string.result_barcode, barcode)
        LabeledText(R.string.result_source, source)
    }
}

@Composable
fun LabeledText(@StringRes labelRes: Int, value: String) {
    Text("${stringResource(labelRes)}: $value", style = MaterialTheme.typography.bodyLarge)
}

@Composable
fun NutrientCard(analysis: NutrientAnalysis) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(analysis.value.type.labelRes),
                style = MaterialTheme.typography.titleMedium
            )
            LabeledText(R.string.result_product_value, analysis.value.displayText())
            analysis.convertedValue?.let {
                LabeledText(R.string.result_converted_value, it.displayText())
            }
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

/** Ingredient texts with the phosphate note, or "not available" when there are none. */
@Composable
fun Ingredients(texts: List<String>, phosphateMatches: List<String>) {
    SectionTitle(R.string.result_ingredients_title)
    if (texts.isEmpty()) {
        Text(stringResource(R.string.data_unavailable), style = MaterialTheme.typography.bodyLarge)
        return
    }
    Text(
        if (phosphateMatches.isEmpty()) {
            stringResource(R.string.phosphate_not_detected)
        } else {
            stringResource(R.string.phosphate_detected, phosphateMatches.joinToString())
        },
        style = MaterialTheme.typography.bodyMedium
    )
    Text(
        stringResource(R.string.phosphate_unreviewed),
        style = MaterialTheme.typography.bodyMedium
    )
    texts.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
}
