package com.example.nutridial.presentation.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.nutridial.R
import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.NutrientAnalysis
import com.example.nutridial.domain.usecase.DailyMinutes

/** Lengths as a fraction of the chart's width. */
data class BarLengths(val value: Float, val limit: Float)

/** Null unless the value really was compared with a limit, so missing data is never drawn as zero. */
fun NutrientAnalysis.barLengths(): BarLengths? {
    if (status != AnalysisStatus.EXCEEDS_LIMIT && status != AnalysisStatus.WITHIN_LIMIT) return null
    val compared = convertedValue ?: value
    val amount = compared.amount ?: return null
    val limit = limit ?: return null
    if (compared.unit != limit.unit || limit.amount <= 0) return null
    // Leaves some room to the right of whichever is larger.
    val scale = maxOf(amount, limit.amount) * 1.15
    return BarLengths((amount / scale).toFloat(), (limit.amount / scale).toFloat())
}

/** Grows from 0 to 1 once. Jumps straight to 1 when animations are turned off on the phone. */
@Composable
private fun growth(): Float {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(durationMillis = 600)) }
    return progress.value
}

/** Draws nothing when there is no comparison to show. */
@Composable
fun NutrientBar(analysis: NutrientAnalysis) {
    val lengths = analysis.barLengths() ?: return
    val colors = MaterialTheme.colorScheme
    val barColor =
        if (analysis.status == AnalysisStatus.EXCEEDS_LIMIT) colors.error else colors.primary
    val limitText = analysis.limit.displayText()
    val description = stringResource(
        R.string.chart_nutrient,
        (analysis.convertedValue ?: analysis.value).displayText(),
        limitText
    )
    val growth = growth()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(28.dp)
                .semantics { contentDescription = description }
        ) {
            val barHeight = 16.dp.toPx()
            val top = (size.height - barHeight) / 2
            val corner = CornerRadius(barHeight / 2)
            drawRoundRect(
                colors.surfaceVariant, Offset(0f, top), Size(size.width, barHeight), corner
            )
            drawRoundRect(
                barColor,
                Offset(0f, top),
                Size(size.width * lengths.value * growth, barHeight),
                corner
            )
            val limitX = size.width * lengths.limit
            // The gap keeps the line visible on top of the bar.
            drawLine(
                colors.surfaceContainerLow,
                Offset(limitX, 0f), Offset(limitX, size.height), strokeWidth = 8.dp.toPx()
            )
            drawLine(
                colors.onSurface,
                Offset(limitX, 0f), Offset(limitX, size.height), strokeWidth = 3.dp.toPx()
            )
        }
        Text(
            stringResource(R.string.chart_limit_legend, limitText),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant
        )
    }
}

/** Minutes per day. Days without a record show a dash instead of a bar, and there is no target. */
@Composable
fun WeeklyActivityChart(days: List<DailyMinutes>) {
    val colors = MaterialTheme.colorScheme
    val largest = days.mapNotNull { it.minutes }.maxOrNull() ?: return
    val growth = growth()
    val description = days.map { day ->
        val name = DayNameFormat.format(day.date)
        day.minutes?.let { stringResource(R.string.chart_day, name, formatNumber(it)) }
            ?: stringResource(R.string.chart_day_missing, name)
    }.joinToString()

    // Seven columns have no room for very large labels; the totals are also written out as text.
    LimitedFontScale {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clearAndSetSemantics { contentDescription = description },
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            days.forEach { day ->
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val minutes = day.minutes
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            minutes?.let { formatNumber(it) } ?: "–",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (minutes != null) {
                            val height = 84.dp * (minutes.toFloat() / largest) * growth
                            Box(
                                Modifier
                                    .width(22.dp)
                                    .height(height.coerceAtLeast(4.dp))
                                    .background(colors.primary, RoundedCornerShape(8.dp))
                            )
                        }
                    }
                    Text(
                        DayNameFormat.format(day.date),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
