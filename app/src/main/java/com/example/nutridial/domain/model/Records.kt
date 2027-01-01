package com.example.nutridial.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

/** Snapshot of a product and its analysis at the time it was scanned. */
data class ScanHistory(
    val id: String,
    val barcode: String,
    val productName: String?,
    val brand: String?,
    val servingSize: String?,
    val ingredientsText: String?,
    val phosphateKeywords: List<String>,
    val source: String,
    val scannedAt: LocalDateTime,
    val analyses: List<NutrientAnalysis>
)

data class ActivityRecord(
    val id: String,
    val date: LocalDate,
    val activityType: String,
    val durationMinutes: Int,
    val steps: Int? = null,
    val notes: String? = null
)

data class UserProfile(
    val name: String = "",
    val limits: List<UserNutritionLimit> = emptyList()
)
