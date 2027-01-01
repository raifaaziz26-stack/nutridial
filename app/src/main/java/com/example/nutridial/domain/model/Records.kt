package com.example.nutridial.domain.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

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

/**
 * An activity that the user's clinician advised, entered by the user. The app never fills in or
 * suggests these values; null means the user left it empty.
 */
data class ActivityPlan(
    val id: String = UNSAVED_ID,
    val activityType: String,
    val durationMinutes: Int? = null,
    val timesPerWeek: Int? = null,
    val notes: String? = null
)

/** CKD stage as told by the user's doctor. No limit or activity advice depends on the value. */
enum class KidneyStage { STAGE_1, STAGE_2, STAGE_3A, STAGE_3B, STAGE_4, STAGE_5 }

/** How used to physical activity the user says they are. */
enum class ActivityLevel { RARELY, SOMETIMES, REGULARLY }

/** Null means the user has not filled it in. */
data class UserProfile(
    val name: String = "",
    val birthDate: LocalDate? = null,
    val weightKg: Double? = null,
    val heightCm: Int? = null,
    val kidneyStage: KidneyStage? = null,
    val isOnDialysis: Boolean? = null,
    val activityLevel: ActivityLevel? = null,
    /** Whether a doctor ever forbade or restricted physical activity. */
    val hasActivityRestriction: Boolean? = null,
    /** Null when the daily reminder is off. */
    val reminderTime: LocalTime? = null,
    val limits: List<UserNutritionLimit> = emptyList()
)
