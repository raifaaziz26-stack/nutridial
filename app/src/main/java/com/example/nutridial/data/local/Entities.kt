package com.example.nutridial.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.nutridial.domain.model.ActivityLevel
import com.example.nutridial.domain.model.ActivityPlan
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.KidneyStage
import com.example.nutridial.domain.model.NutrientAnalysis
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserNutritionLimit
import com.example.nutridial.domain.model.UserProfile
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Entity(tableName = "scans")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(defaultValue = "1") val accountId: Long,
    val barcode: String,
    val productName: String?,
    val brand: String?,
    val servingSize: String?,
    val ingredientsTexts: List<String>,
    val phosphateKeywords: List<String>,
    val source: String,
    val scannedAt: LocalDateTime
)

/** An amount with its unit and basis, stored together so none can go missing on its own. */
data class StoredAmount(val amount: Double, val unit: NutrientUnit, val basis: NutrientBasis)

@Entity(
    tableName = "scan_nutrients",
    primaryKeys = ["scanId", "type"],
    foreignKeys = [
        ForeignKey(
            entity = ScanEntity::class,
            parentColumns = ["id"],
            childColumns = ["scanId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ScanNutrientEntity(
    val scanId: Long,
    val type: NutrientType,
    /** Null when the source had no value. Never stored as zero. */
    @Embedded(prefix = "value_") val value: StoredAmount?,
    @Embedded(prefix = "limit_") val limit: StoredAmount?,
    val limitDate: LocalDate?,
    val limitSource: String?,
    val status: AnalysisStatus,
    val excess: Double?,
    @Embedded(prefix = "converted_") val converted: StoredAmount?
)

data class ScanWithNutrients(
    @Embedded val scan: ScanEntity,
    @Relation(parentColumn = "id", entityColumn = "scanId")
    val nutrients: List<ScanNutrientEntity>
)

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(defaultValue = "1") val accountId: Long,
    val date: LocalDate,
    val activityType: String,
    val durationMinutes: Int,
    val steps: Int?,
    val notes: String?
)

@Entity(tableName = "activity_plans")
data class ActivityPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val activityType: String,
    val durationMinutes: Int?,
    val timesPerWeek: Int?,
    val notes: String?
)

/** The id is the id of the account that the profile belongs to. */
@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val birthDate: LocalDate? = null,
    val weightKg: Double? = null,
    val heightCm: Int? = null,
    val kidneyStage: KidneyStage? = null,
    val isOnDialysis: Boolean? = null,
    val activityLevel: ActivityLevel? = null,
    val hasActivityRestriction: Boolean? = null,
    val reminderTime: LocalTime? = null
)

@Entity(
    tableName = "profile_limits",
    primaryKeys = ["profileId", "type"],
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ProfileLimitEntity(
    val profileId: Long,
    val type: NutrientType,
    val amount: Double,
    val unit: NutrientUnit,
    val basis: NutrientBasis,
    val effectiveDate: LocalDate?,
    val sourceNote: String?
)

data class ProfileWithLimits(
    @Embedded val profile: ProfileEntity,
    @Relation(parentColumn = "id", entityColumn = "profileId")
    val limits: List<ProfileLimitEntity>
)

fun ScanHistory.toEntity(accountId: Long) = ScanEntity(
    accountId = accountId,
    barcode = barcode,
    productName = productName,
    brand = brand,
    servingSize = servingSize,
    ingredientsTexts = ingredientsTexts,
    phosphateKeywords = phosphateKeywords,
    source = source,
    scannedAt = scannedAt
)

fun NutrientAnalysis.toEntity(scanId: Long) = ScanNutrientEntity(
    scanId = scanId,
    type = value.type,
    value = value.toStored(),
    limit = limit?.let { StoredAmount(it.amount, it.unit, it.basis) },
    limitDate = limit?.effectiveDate,
    limitSource = limit?.sourceNote,
    status = status,
    excess = excess,
    converted = convertedValue?.toStored()
)

fun ScanWithNutrients.toDomain() = ScanHistory(
    id = scan.id.toString(),
    barcode = scan.barcode,
    productName = scan.productName,
    brand = scan.brand,
    servingSize = scan.servingSize,
    ingredientsTexts = scan.ingredientsTexts,
    phosphateKeywords = scan.phosphateKeywords,
    source = scan.source,
    scannedAt = scan.scannedAt,
    analyses = nutrients.sortedBy { it.type }.map { it.toDomain() }
)

private fun ScanNutrientEntity.toDomain() = NutrientAnalysis(
    value = value?.toDomain(type)
        ?: NutrientValue(type, amount = null, unit = null, basis = NutrientBasis.UNKNOWN),
    limit = limit?.let {
        UserNutritionLimit(type, it.amount, it.unit, it.basis, limitDate, limitSource)
    },
    status = status,
    excess = excess,
    convertedValue = converted?.toDomain(type)
)

private fun NutrientValue.toStored(): StoredAmount? =
    if (amount == null || unit == null) null else StoredAmount(amount, unit, basis)

private fun StoredAmount.toDomain(type: NutrientType) = NutrientValue(type, amount, unit, basis)

fun ActivityRecord.toEntity(accountId: Long) = ActivityEntity(
    accountId = accountId,
    date = date,
    activityType = activityType,
    durationMinutes = durationMinutes,
    steps = steps,
    notes = notes
)

fun ActivityEntity.toDomain() =
    ActivityRecord(id.toString(), date, activityType, durationMinutes, steps, notes)

fun ActivityPlan.toEntity(accountId: Long) = ActivityPlanEntity(
    accountId = accountId,
    activityType = activityType,
    durationMinutes = durationMinutes,
    timesPerWeek = timesPerWeek,
    notes = notes
)

fun ActivityPlanEntity.toDomain() =
    ActivityPlan(id.toString(), activityType, durationMinutes, timesPerWeek, notes)

fun UserProfile.toEntity(accountId: Long) = ProfileEntity(
    id = accountId,
    name = name,
    birthDate = birthDate,
    weightKg = weightKg,
    heightCm = heightCm,
    kidneyStage = kidneyStage,
    isOnDialysis = isOnDialysis,
    activityLevel = activityLevel,
    hasActivityRestriction = hasActivityRestriction,
    reminderTime = reminderTime
)

fun UserNutritionLimit.toEntity(accountId: Long) = ProfileLimitEntity(
    profileId = accountId,
    type = type,
    amount = amount,
    unit = unit,
    basis = basis,
    effectiveDate = effectiveDate,
    sourceNote = sourceNote
)

fun ProfileWithLimits.toDomain() = UserProfile(
    name = profile.name,
    birthDate = profile.birthDate,
    weightKg = profile.weightKg,
    heightCm = profile.heightCm,
    kidneyStage = profile.kidneyStage,
    isOnDialysis = profile.isOnDialysis,
    activityLevel = profile.activityLevel,
    hasActivityRestriction = profile.hasActivityRestriction,
    reminderTime = profile.reminderTime,
    limits = limits.sortedBy { it.type }.map {
        UserNutritionLimit(it.type, it.amount, it.unit, it.basis, it.effectiveDate, it.sourceNote)
    }
)
