package com.example.nutridial.presentation

import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.UserNutritionLimit
import com.example.nutridial.domain.usecase.AnalyzeNutrition
import com.example.nutridial.presentation.common.barLengths
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BarLengthsTest {
    private val limit = UserNutritionLimit(
        NutrientType.SODIUM, 500.0, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING
    )

    private fun bar(
        amount: Double?,
        basis: NutrientBasis = NutrientBasis.PER_SERVING,
        servingGrams: Double? = null,
        limits: List<UserNutritionLimit> = listOf(limit)
    ) = AnalyzeNutrition()(
        listOf(NutrientValue(NutrientType.SODIUM, amount, NutrientUnit.MILLIGRAM, basis)),
        servingGrams,
        limits
    ).first { it.value.type == NutrientType.SODIUM }.barLengths()

    @Test
    fun onlyRealComparisonsAreDrawn() {
        assertNull(bar(null))
        assertNull(bar(100.0, limits = emptyList()))
        assertNull(bar(100.0, NutrientBasis.PER_100G))
    }

    @Test
    fun valueAndLimitShareOneScale() {
        val above = bar(1000.0)!!
        assertEquals(2f, above.value / above.limit, 0.001f)
        assertTrue(above.value < 1f)
        assertEquals(0f, bar(0.0)!!.value, 0f)
    }

    @Test
    fun convertedValueIsTheOneDrawn() {
        // 1000 mg per 100 g is 250 mg in a 25 g serving: half the limit.
        val bar = bar(1000.0, NutrientBasis.PER_100G, servingGrams = 25.0)!!
        assertEquals(0.5f, bar.value / bar.limit, 0.001f)
    }
}
