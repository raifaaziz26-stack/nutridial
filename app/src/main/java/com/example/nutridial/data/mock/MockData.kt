package com.example.nutridial.data.mock

import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.NutrientAnalysis
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserNutritionLimit
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * MOCK DATA for UI development. Products, amounts and limits are invented simulations, not
 * clinical recommendations. Statuses are fixed here and a test checks them against the rules.
 */
internal object MockData {
    private const val SOURCE = "Data contoh"

    private fun value(
        type: NutrientType,
        amount: Double?,
        basis: NutrientBasis = NutrientBasis.PER_SERVING
    ) = NutrientValue(type, amount, amount?.let { NutrientUnit.MILLIGRAM }, basis)

    private fun limit(type: NutrientType, amount: Double) =
        UserNutritionLimit(type, amount, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING)

    private val sodiumLimit = limit(NutrientType.SODIUM, 500.0)
    private val potassiumLimit = limit(NutrientType.POTASSIUM, 300.0)

    val scans = listOf(
        ScanHistory(
            id = "contoh-1",
            barcode = "CONTOH-0001",
            productName = "Mi Instan Contoh",
            brand = "Merek Contoh",
            servingSize = "75 g",
            ingredientsText = "Tepung terigu, minyak nabati, garam, disodium phosphate.",
            phosphateKeywords = listOf("disodium phosphate"),
            source = SOURCE,
            scannedAt = LocalDateTime.of(2027, 1, 1, 12, 30),
            analyses = listOf(
                NutrientAnalysis(
                    value(NutrientType.SODIUM, 700.0),
                    sodiumLimit,
                    AnalysisStatus.EXCEEDS_LIMIT,
                    excess = 200.0
                ),
                NutrientAnalysis(
                    value(NutrientType.POTASSIUM, null),
                    potassiumLimit,
                    AnalysisStatus.DATA_UNAVAILABLE
                ),
                NutrientAnalysis(
                    value(NutrientType.PHOSPHORUS, null),
                    null,
                    AnalysisStatus.DATA_UNAVAILABLE
                )
            )
        ),
        ScanHistory(
            id = "contoh-2",
            barcode = "CONTOH-0002",
            productName = "Biskuit Contoh",
            brand = null,
            servingSize = "30 g",
            ingredientsText = "Tepung terigu, gula, minyak nabati, garam.",
            phosphateKeywords = emptyList(),
            source = SOURCE,
            scannedAt = LocalDateTime.of(2026, 12, 31, 9, 15),
            analyses = listOf(
                NutrientAnalysis(
                    value(NutrientType.SODIUM, 120.0),
                    sodiumLimit,
                    AnalysisStatus.WITHIN_LIMIT
                ),
                NutrientAnalysis(
                    value(NutrientType.POTASSIUM, 90.0),
                    potassiumLimit,
                    AnalysisStatus.WITHIN_LIMIT
                ),
                NutrientAnalysis(
                    value(NutrientType.PHOSPHORUS, 60.0),
                    null,
                    AnalysisStatus.LIMIT_NOT_SET
                )
            )
        ),
        ScanHistory(
            id = "contoh-3",
            barcode = "CONTOH-0003",
            productName = null,
            brand = null,
            servingSize = null,
            ingredientsText = null,
            phosphateKeywords = emptyList(),
            source = SOURCE,
            scannedAt = LocalDateTime.of(2026, 12, 30, 16, 5),
            analyses = listOf(
                NutrientAnalysis(
                    value(NutrientType.SODIUM, 40.0, NutrientBasis.PER_100G),
                    sodiumLimit,
                    AnalysisStatus.NOT_COMPARABLE
                ),
                NutrientAnalysis(
                    value(NutrientType.POTASSIUM, null),
                    potassiumLimit,
                    AnalysisStatus.DATA_UNAVAILABLE
                ),
                NutrientAnalysis(
                    value(NutrientType.PHOSPHORUS, null),
                    null,
                    AnalysisStatus.DATA_UNAVAILABLE
                )
            )
        )
    )

    val activities = listOf(
        ActivityRecord("contoh-a", LocalDate.of(2027, 1, 1), "Jalan kaki", 20, steps = 2100),
        ActivityRecord("contoh-b", LocalDate.of(2026, 12, 31), "Peregangan", 10)
    )
}
