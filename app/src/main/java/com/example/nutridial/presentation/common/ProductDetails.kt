package com.example.nutridial.presentation.common

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.nutridial.R
import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.NutrientAnalysis

@Composable
fun ProductHero(name: String?, brand: String?, onBackClick: () -> Unit) {
    HeroHeader(
        title = name ?: stringResource(R.string.product_name_unavailable),
        overline = stringResource(R.string.result_title),
        onBackClick = onBackClick
    ) {
        brand?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
    }
}

@Composable
fun ProductSummary(brand: String?, servingSize: String?, barcode: String, source: String) {
    val unavailable = stringResource(R.string.data_unavailable)
    AppCard {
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
    val converted = analysis.convertedValue
    val shown = converted ?: analysis.value
    AppCard {
        Text(
            stringResource(analysis.value.type.labelRes),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() }
        )
        // When there is no amount, the status below already says so.
        if (shown.amount != null) {
            Text(shown.displayText(), style = MaterialTheme.typography.headlineMedium)
        }
        if (converted != null) {
            Text(
                stringResource(R.string.result_converted_from, analysis.value.displayText()),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        // The chart's legend already gives the limit.
        if (analysis.barLengths() == null) {
            LabeledText(R.string.result_limit, analysis.limit.displayText())
        } else {
            NutrientBar(analysis)
        }
        StatusLabel(analysis.status)
        Text(analysis.explanation(), style = MaterialTheme.typography.bodyMedium)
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
    AppCard {
        if (texts.isEmpty()) {
            Text(stringResource(R.string.data_unavailable), style = MaterialTheme.typography.bodyLarge)
            return@AppCard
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
}
