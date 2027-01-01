package com.example.nutridial.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

/** The id of a record that has not been stored yet; storage assigns the real one. */
const val UNSAVED_ID = ""

/** Snapshot of a product and its analysis at the time it was scanned. */
data class ScanHistory(
    val id: String = UNSAVED_ID,
    val barcode: String,
    val productName: String?,
    val brand: String?,
    val servingSize: String?,
    val ingredientsTexts: List<String>,
    val phosphateKeywords: List<String>,
    val source: String,
    val scannedAt: LocalDateTime,
    val analyses: List<NutrientAnalysis>
)

data class ActivityRecord(
    val id: String = UNSAVED_ID,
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
