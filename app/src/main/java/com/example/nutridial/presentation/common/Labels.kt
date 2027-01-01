package com.example.nutridial.presentation.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.nutridial.R
import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.UserNutritionLimit
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Indonesian: Locale = Locale.forLanguageTag("id-ID")

val DateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM uuuu", Indonesian)
val DateTimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM uuuu, HH.mm", Indonesian)

val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH.mm", Indonesian)

val DayNameFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE", Indonesian)

fun formatNumber(value: Number): String = NumberFormat.getInstance(Indonesian).format(value)

@get:StringRes
val NutrientType.labelRes: Int
    get() = when (this) {
        NutrientType.POTASSIUM -> R.string.nutrient_potassium
        NutrientType.PHOSPHORUS -> R.string.nutrient_phosphorus
        NutrientType.SODIUM -> R.string.nutrient_sodium
    }

@get:StringRes
val AnalysisStatus.labelRes: Int
    get() = when (this) {
        AnalysisStatus.EXCEEDS_LIMIT -> R.string.status_exceeds
        AnalysisStatus.WITHIN_LIMIT -> R.string.status_within
        AnalysisStatus.DATA_UNAVAILABLE -> R.string.data_unavailable
        AnalysisStatus.LIMIT_NOT_SET -> R.string.status_limit_not_set
        AnalysisStatus.NOT_COMPARABLE -> R.string.status_not_comparable
    }

@get:DrawableRes
val AnalysisStatus.iconRes: Int
    get() = when (this) {
        AnalysisStatus.EXCEEDS_LIMIT -> R.drawable.ic_warning
        AnalysisStatus.WITHIN_LIMIT -> R.drawable.ic_arrow_down
        else -> R.drawable.ic_info
    }

@Composable
fun NutrientUnit.symbol(): String = stringResource(
    when (this) {
        NutrientUnit.MILLIGRAM -> R.string.unit_mg
        NutrientUnit.GRAM -> R.string.unit_g
    }
)

@Composable
private fun NutrientBasis.label(): String = stringResource(
    when (this) {
        NutrientBasis.PER_SERVING -> R.string.basis_per_serving
        NutrientBasis.PER_100G -> R.string.basis_per_100g
        NutrientBasis.PER_100ML -> R.string.basis_per_100ml
        NutrientBasis.UNKNOWN -> R.string.basis_unknown
    }
)

/** A value without an amount or a unit is shown as unavailable, never as zero. */
@Composable
fun NutrientValue.displayText(): String {
    val amount = amount
    val unit = unit
    if (amount == null || unit == null) return stringResource(R.string.data_unavailable)
    return "${formatNumber(amount)} ${unit.symbol()} ${basis.label()}"
}

@Composable
fun UserNutritionLimit?.displayText(): String =
    if (this == null) {
        stringResource(R.string.limit_missing)
    } else {
        "${formatNumber(amount)} ${unit.symbol()} ${basis.label()}"
    }
