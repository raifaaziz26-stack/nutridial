package com.example.nutridial.domain

import com.example.nutridial.data.mock.MockScanHistoryRepository
import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.NutrientAnalysis
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.UserNutritionLimit
import com.example.nutridial.domain.usecase.AnalyzeNutrition
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AnalyzeNutritionTest {
    private val analyze = AnalyzeNutrition()

    private fun sodium(
        amount: Double?,
        basis: NutrientBasis = NutrientBasis.PER_SERVING,
        unit: NutrientUnit? = NutrientUnit.MILLIGRAM
    ) = NutrientValue(NutrientType.SODIUM, amount, unit, basis)

    private fun limit(amount: Double = 500.0, type: NutrientType = NutrientType.SODIUM) =
        UserNutritionLimit(type, amount, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING)

    private fun result(
        value: NutrientValue,
        limit: UserNutritionLimit? = limit(),
        servingGrams: Double? = null
    ): NutrientAnalysis = analyze(listOf(value), servingGrams, listOfNotNull(limit)).single()

    @Test
    fun aboveLimitReportsTheDifference() {
        // Acceptance example from the SRS: 700 mg against 500 mg.
        val analysis = result(sodium(700.0))
        assertEquals(AnalysisStatus.EXCEEDS_LIMIT, analysis.status)
        assertEquals(200.0, analysis.excess!!, 0.0)
        assertNull(analysis.convertedValue)
    }

    @Test
    fun equalOrBelowLimitIsNotOver() {
        listOf(500.0, 499.9, 0.0).forEach {
            val analysis = result(sodium(it))
            assertEquals(AnalysisStatus.WITHIN_LIMIT, analysis.status)
            assertNull(analysis.excess)
        }
    }

    @Test
    fun missingDataIsNeverComparedAsZero() {
        assertEquals(AnalysisStatus.DATA_UNAVAILABLE, result(sodium(null)).status)
        assertEquals(AnalysisStatus.DATA_UNAVAILABLE, result(sodium(5.0, unit = null)).status)
        assertEquals(AnalysisStatus.DATA_UNAVAILABLE, result(sodium(null), limit = null).status)
    }

    @Test
    fun limitMustExistForThatNutrient() {
        assertEquals(AnalysisStatus.LIMIT_NOT_SET, result(sodium(5.0), limit = null).status)
        assertEquals(
            AnalysisStatus.LIMIT_NOT_SET,
            result(sodium(5.0), limit(type = NutrientType.POTASSIUM)).status
        )
    }

    @Test
    fun gramsAreConvertedBeforeComparing() {
        val analysis = result(sodium(0.7, unit = NutrientUnit.GRAM))
        assertEquals(AnalysisStatus.EXCEEDS_LIMIT, analysis.status)
        assertEquals(200.0, analysis.excess!!, 0.0)
    }

    @Test
    fun per100GramsUsesServingSizeInGrams() {
        val analysis = result(sodium(1000.0, NutrientBasis.PER_100G), servingGrams = 85.0)
        assertEquals(AnalysisStatus.EXCEEDS_LIMIT, analysis.status)
        assertEquals(sodium(850.0), analysis.convertedValue)
        assertEquals(350.0, analysis.excess!!, 0.0)
        // 1000 mg per 100 g is over the limit, but a 50 g serving is exactly at it.
        assertEquals(
            AnalysisStatus.WITHIN_LIMIT,
            result(sodium(1000.0, NutrientBasis.PER_100G), servingGrams = 50.0).status
        )
    }

    @Test
    fun mismatchedBasisIsNotCompared() {
        val notComparable = listOf(
            result(sodium(1000.0, NutrientBasis.PER_100G)),
            result(sodium(1000.0, NutrientBasis.PER_100G), servingGrams = 0.0),
            result(sodium(1000.0, NutrientBasis.PER_100ML), servingGrams = 85.0),
            result(sodium(1000.0, NutrientBasis.UNKNOWN), servingGrams = 85.0)
        )
        notComparable.forEach {
            assertEquals(AnalysisStatus.NOT_COMPARABLE, it.status)
            assertNull(it.excess)
        }
    }

    @Test
    fun sampleDataFollowsTheRules() = runBlocking {
        MockScanHistoryRepository().history.first().forEach { scan ->
            val expected = analyze(
                scan.analyses.map { it.value }, null, scan.analyses.mapNotNull { it.limit }
            )
            assertEquals(scan.id, expected, scan.analyses)
        }
    }
}
