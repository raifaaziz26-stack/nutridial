package com.example.nutridial.domain.model

import java.time.LocalDate

enum class NutrientType { POTASSIUM, PHOSPHORUS, SODIUM }

enum class NutrientUnit { MILLIGRAM, GRAM }

enum class NutrientBasis { PER_SERVING, PER_100G, PER_100ML, UNKNOWN }

/** A null [amount] means the source has no value. It must never be treated as zero. */
data class NutrientValue(
    val type: NutrientType,
    val amount: Double?,
    val unit: NutrientUnit?,
    val basis: NutrientBasis
)

data class UserNutritionLimit(
    val type: NutrientType,
    val amount: Double,
    val unit: NutrientUnit,
    val basis: NutrientBasis,
    val effectiveDate: LocalDate? = null,
    val sourceNote: String? = null
)

enum class AnalysisStatus {
    EXCEEDS_LIMIT,
    WITHIN_LIMIT,
    DATA_UNAVAILABLE,
    LIMIT_NOT_SET,
    NOT_COMPARABLE
}

/**
 * [excess] is how far the product is over the limit, in the limit's unit. [convertedValue] is set
 * when the product's value had to be converted to the limit's basis.
 */
data class NutrientAnalysis(
    val value: NutrientValue,
    val limit: UserNutritionLimit?,
    val status: AnalysisStatus,
    val excess: Double? = null,
    val convertedValue: NutrientValue? = null
)
