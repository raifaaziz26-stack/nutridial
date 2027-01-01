package com.example.nutridial.presentation.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.domain.model.Product
import com.example.nutridial.domain.model.ProductLookup
import com.example.nutridial.presentation.common.DateFormat
import com.example.nutridial.presentation.common.DetailHeader
import com.example.nutridial.presentation.common.Disclaimer
import com.example.nutridial.presentation.common.LabeledText
import com.example.nutridial.presentation.common.LoadingIndicator
import com.example.nutridial.presentation.common.ProductSummary
import com.example.nutridial.presentation.common.ScrollingScreen
import com.example.nutridial.presentation.common.SectionTitle
import com.example.nutridial.presentation.common.displayText
import com.example.nutridial.presentation.common.labelRes

@Composable
fun ProductScreen(
    onBackClick: () -> Unit,
    viewModel: ProductViewModel = viewModel(factory = ProductViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProductContent(state, onBackClick, onRetryClick = viewModel::retry)
}

@Composable
fun ProductContent(state: ProductUiState, onBackClick: () -> Unit, onRetryClick: () -> Unit) {
    ScrollingScreen {
        DetailHeader(R.string.result_title, onBackClick)
        when (val lookup = state.lookup) {
            null -> LoadingIndicator()
            is ProductLookup.Found -> ProductDetails(lookup.product)
            ProductLookup.NotFound -> {
                Failure(R.string.product_not_found, state.barcode)
                OutlinedButton(onBackClick, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                    Text(stringResource(R.string.product_scan_another))
                }
            }
            ProductLookup.ConnectionFailed ->
                RetryableFailure(R.string.product_offline, state.barcode, onRetryClick)
            ProductLookup.TooManyRequests ->
                RetryableFailure(R.string.product_rate_limited, state.barcode, onRetryClick)
            ProductLookup.ServiceFailed ->
                RetryableFailure(R.string.product_service_failed, state.barcode, onRetryClick)
        }
    }
}

@Composable
private fun Failure(messageRes: Int, barcode: String) {
    Text(
        stringResource(messageRes),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
    LabeledText(R.string.result_barcode, barcode)
}

@Composable
private fun RetryableFailure(messageRes: Int, barcode: String, onRetryClick: () -> Unit) {
    Failure(messageRes, barcode)
    Button(onRetryClick, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
        Text(stringResource(R.string.retry))
    }
}

@Composable
private fun ProductDetails(product: Product) {
    ProductSummary(
        name = product.name,
        brand = product.brand,
        servingSize = product.servingSize,
        barcode = product.barcode,
        source = product.source
    )
    SectionTitle(R.string.product_nutrients_title)
    product.nutrients.forEach { nutrient ->
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(nutrient.type.labelRes),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(nutrient.displayText(), style = MaterialTheme.typography.bodyLarge)
                if (nutrient.amount == null) {
                    Text(
                        stringResource(R.string.explain_unavailable),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
    Text(
        stringResource(R.string.product_comparison_pending),
        style = MaterialTheme.typography.bodyMedium
    )
    SectionTitle(R.string.result_ingredients_title)
    Text(
        product.ingredientsText ?: stringResource(R.string.data_unavailable),
        style = MaterialTheme.typography.bodyLarge
    )
    SourceNote(product)
    Disclaimer()
}

@Composable
private fun SourceNote(product: Product) {
    val intro = stringResource(R.string.product_source_note)
    val link = stringResource(R.string.product_source_link)
    val linkColor = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            buildAnnotatedString {
                append(intro)
                append(' ')
                val style = SpanStyle(linkColor, textDecoration = TextDecoration.Underline)
                withLink(LinkAnnotation.Url(product.sourceUrl, TextLinkStyles(style))) {
                    append(link)
                }
            },
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            stringResource(
                R.string.product_last_updated,
                product.lastUpdated?.let(DateFormat::format)
                    ?: stringResource(R.string.data_unavailable)
            ),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
