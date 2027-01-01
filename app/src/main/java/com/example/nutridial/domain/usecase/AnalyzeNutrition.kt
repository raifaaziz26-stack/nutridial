package com.example.nutridial.domain.usecase

import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.NutrientAnalysis
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.UserNutritionLimit
import java.math.BigDecimal
import java.math.MathContext

/**
 * Rule-based comparison (SPK) of each nutrient with the user's own limit. Nutrients are judged
 * separately: there is no combined score, and no result means a food is safe.
 */
class AnalyzeNutrition {
    /** [servingGrams] is the serving size when it is known in grams, otherwise null. */
    operator fun invoke(
        nutrients: List<NutrientValue>,
        servingGrams: Double?,
        limits: List<UserNutritionLimit>
    ): List<NutrientAnalysis> = nutrients.map { value ->
        analyze(value, servingGrams, limits.find { it.type == value.type })
    }

    private fun analyze(
        value: NutrientValue,
        servingGrams: Double?,
        limit: UserNutritionLimit?
    ): NutrientAnalysis {
        if (value.amount == null || value.unit == null) {
            return NutrientAnalysis(value, limit, AnalysisStatus.DATA_UNAVAILABLE)
        }
        if (limit == null) return NutrientAnalysis(value, null, AnalysisStatus.LIMIT_NOT_SET)

        val amount = comparableAmount(value.amount, value.unit, value.basis, servingGrams, limit)
            ?: return NutrientAnalysis(value, limit, AnalysisStatus.NOT_COMPARABLE)
        val excess = amount - limit.amount.toBigDecimal()
        val isOver = excess.signum() > 0
        return NutrientAnalysis(
            value = value,
            limit = limit,
            status = if (isOver) AnalysisStatus.EXCEEDS_LIMIT else AnalysisStatus.WITHIN_LIMIT,
            excess = if (isOver) excess.toDouble() else null,
            convertedValue = if (value.basis == limit.basis) {
                null
            } else {
                NutrientValue(value.type, amount.toDouble(), limit.unit, limit.basis)
            }
        )
    }

    /** The product's amount in the limit's unit and basis, or null if that is not possible. */
    private fun comparableAmount(
        amount: Double,
        unit: NutrientUnit,
        basis: NutrientBasis,
        servingGrams: Double?,
        limit: UserNutritionLimit
    ): BigDecimal? {
        val inLimitUnit = amount.toBigDecimal() * unit.milligrams / limit.unit.milligrams
        return when {
            basis == NutrientBasis.UNKNOWN -> null
            basis == limit.basis -> inLimitUnit
            basis == NutrientBasis.PER_100G && limit.basis == NutrientBasis.PER_SERVING ->
                servingGrams?.takeIf { it > 0 }
                    ?.let { inLimitUnit * it.toBigDecimal() / HUNDRED }
            else -> null
        }
    }

    private operator fun BigDecimal.div(other: BigDecimal): BigDecimal =
        divide(other, MathContext.DECIMAL64)

    private val NutrientUnit.milligrams: BigDecimal
        get() = when (this) {
            NutrientUnit.MILLIGRAM -> BigDecimal.ONE
            NutrientUnit.GRAM -> BigDecimal("1000")
        }

    private companion object {
        val HUNDRED = BigDecimal("100")
    }
}
