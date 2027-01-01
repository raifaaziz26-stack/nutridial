package com.example.nutridial.presentation.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.nutridial.R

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
