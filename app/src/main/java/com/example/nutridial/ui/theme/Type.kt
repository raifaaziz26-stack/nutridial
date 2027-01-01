package com.example.nutridial.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.nutridial.R

@OptIn(ExperimentalTextApi::class)
private fun jakarta(weight: FontWeight) = Font(
    R.font.plus_jakarta_sans,
    weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

/** One variable font file, bundled with the app. Its license is in assets/licenses. */
private val PlusJakartaSans = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map(::jakarta)
)

private fun TextStyle.jakarta(weight: FontWeight) =
    copy(fontFamily = PlusJakartaSans, fontWeight = weight)

private val Default = Typography()

/** Body text is larger than the Material 3 default, for easier reading. */
val Typography = Typography(
    displaySmall = Default.displaySmall.jakarta(FontWeight.Bold),
    headlineLarge = Default.headlineLarge.jakarta(FontWeight.Bold),
    headlineMedium = Default.headlineMedium.jakarta(FontWeight.Bold),
    headlineSmall = Default.headlineSmall.jakarta(FontWeight.Bold),
    titleLarge = Default.titleLarge.jakarta(FontWeight.Bold),
    titleMedium = Default.titleMedium.jakarta(FontWeight.SemiBold)
        .copy(fontSize = 18.sp, lineHeight = 26.sp),
    titleSmall = Default.titleSmall.jakarta(FontWeight.SemiBold),
    bodyLarge = Default.bodyLarge.jakarta(FontWeight.Normal)
        .copy(fontSize = 18.sp, lineHeight = 27.sp, letterSpacing = 0.sp),
    bodyMedium = Default.bodyMedium.jakarta(FontWeight.Normal)
        .copy(fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.sp),
    bodySmall = Default.bodySmall.jakarta(FontWeight.Medium).copy(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = Default.labelLarge.jakarta(FontWeight.SemiBold)
        .copy(fontSize = 17.sp, lineHeight = 24.sp),
    labelMedium = Default.labelMedium.jakarta(FontWeight.SemiBold).copy(fontSize = 13.sp),
    labelSmall = Default.labelSmall.jakarta(FontWeight.Medium)
)
