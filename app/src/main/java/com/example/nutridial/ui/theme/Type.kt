package com.example.nutridial.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.unit.sp

private val Default = Typography()

/** Material 3 defaults with larger body text for easier reading. */
val Typography = Typography(
    bodyLarge = Default.bodyLarge.copy(fontSize = 18.sp, lineHeight = 26.sp),
    bodyMedium = Default.bodyMedium.copy(fontSize = 16.sp, lineHeight = 24.sp)
)
