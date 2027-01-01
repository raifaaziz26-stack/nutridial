package com.example.nutridial.presentation.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.nutridial.R
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.ScanHistory

@Composable
fun ScrollingScreen(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
fun SectionTitle(@StringRes textRes: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
private fun Banner(@DrawableRes iconRes: Int, text: String, container: Color, content: Color) {
    Surface(
        color = container,
        contentColor = content,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(iconRes), contentDescription = null)
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun Disclaimer() {
    Text(
        text = stringResource(R.string.disclaimer),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun StatusLabel(status: AnalysisStatus) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (status) {
        AnalysisStatus.EXCEEDS_LIMIT -> colors.errorContainer to colors.onErrorContainer
        AnalysisStatus.WITHIN_LIMIT -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.surfaceVariant to colors.onSurfaceVariant
    }
    Banner(status.iconRes, stringResource(status.labelRes), container, content)
}

@Composable
fun LoadingIndicator() {
    val loading = stringResource(R.string.loading)
    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = loading })
    }
}

/** Shows the state's message, or [content] once there is data. */
@Composable
fun <T> StateContent(
    state: UiState<T>,
    @StringRes emptyRes: Int,
    content: @Composable (T) -> Unit
) {
    when (state) {
        UiState.Loading -> LoadingIndicator()
        UiState.Empty -> Message(emptyRes)
        UiState.Error -> Message(R.string.error_loading)
        is UiState.Success -> content(state.data)
    }
}

@Composable
private fun Message(@StringRes textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(24.dp)
    )
}

@Composable
fun ScanCard(scan: ScanHistory, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                scan.productName ?: stringResource(R.string.product_name_unavailable),
                style = MaterialTheme.typography.titleMedium
            )
            Text(DateTimeFormat.format(scan.scannedAt), style = MaterialTheme.typography.bodyMedium)
            scan.analyses.forEach { analysis ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painterResource(analysis.status.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        stringResource(
                            R.string.nutrient_status,
                            stringResource(analysis.value.type.labelRes),
                            stringResource(analysis.status.labelRes)
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun ActivityCard(
    record: ActivityRecord,
    modifier: Modifier = Modifier,
    onDeleteClick: (() -> Unit)? = null
) {
    OutlinedCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(record.activityType, style = MaterialTheme.typography.titleMedium)
            Text(DateFormat.format(record.date), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.activity_duration, record.durationMinutes),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                record.steps?.let { stringResource(R.string.activity_steps, formatNumber(it)) }
                    ?: stringResource(R.string.activity_steps_missing),
                style = MaterialTheme.typography.bodyLarge
            )
            record.notes?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            if (onDeleteClick != null) {
                // Screen readers need to know which of the cards the button belongs to.
                val description = stringResource(R.string.activity_delete, record.activityType)
                TextButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .align(Alignment.End)
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = description }
                ) {
                    Text(stringResource(R.string.delete))
                }
            }
        }
    }
}

@Composable
fun AddActivityButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick, modifier.fillMaxWidth().heightIn(min = 56.dp)) {
        Text(stringResource(R.string.activity_add))
    }
}

/** Asks before doing something that cannot be undone easily. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = { TextButton(onConfirm) { Text(confirmLabel) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

@Composable
fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean = true,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        enabled = enabled,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
