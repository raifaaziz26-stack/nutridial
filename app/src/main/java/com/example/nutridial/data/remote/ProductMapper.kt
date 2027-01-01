package com.example.nutridial.data.remote

import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.Product
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.serialization.json.contentOrNull

/** Values the product itself declares. Anything else, notably "estimate", is not label data. */
private val DeclaredSources = setOf("packaging", "manufacturer")

private val NutrientType.apiKey: String
    get() = when (this) {
        NutrientType.POTASSIUM -> "potassium"
        NutrientType.PHOSPHORUS -> "phosphorus"
        NutrientType.SODIUM -> "sodium"
    }

fun ProductDto.toDomain(scannedBarcode: String): Product {
    val barcode = code.orNullIfBlank() ?: scannedBarcode
    return Product(
        barcode = barcode,
        name = nameIndonesian.orNullIfBlank() ?: name.orNullIfBlank(),
        brand = brands.orNullIfBlank(),
        servingSize = servingSize.orNullIfBlank(),
        servingGrams = servingQuantity?.contentOrNull?.toDoubleOrNull()
            ?.takeIf { it > 0 && servingQuantityUnit == "g" },
        nutrients = NutrientType.entries.map { nutrition.declaredValue(it) },
        ingredientsTexts = listOfNotNull(
            ingredientsIndonesian.orNullIfBlank(),
            ingredients.orNullIfBlank()
        ).distinct(),
        source = "Open Food Facts",
        sourceUrl = "${OpenFoodFactsApi.BASE_URL}product/$barcode",
        lastUpdated = lastModifiedEpochSeconds?.let {
            Instant.ofEpochSecond(it).atZone(ZoneOffset.UTC).toLocalDate()
        }
    )
}

/** Prefers a per-serving value, since user limits are per serving. */
private fun NutritionDto?.declaredValue(type: NutrientType): NutrientValue =
    this?.inputSets.orEmpty()
        .filter { it.source in DeclaredSources && it.preparation == "as_sold" }
        .mapNotNull { set ->
            val basis = set.per.toBasis() ?: return@mapNotNull null
            val milligrams = set.nutrients[type.apiKey]?.toMilligrams() ?: return@mapNotNull null
            NutrientValue(type, milligrams, NutrientUnit.MILLIGRAM, basis)
        }
        .minByOrNull { it.basis != NutrientBasis.PER_SERVING }
        ?: NutrientValue(type, amount = null, unit = null, basis = NutrientBasis.UNKNOWN)

private fun String?.toBasis(): NutrientBasis? = when (this) {
    "serving" -> NutrientBasis.PER_SERVING
    "100g" -> NutrientBasis.PER_100G
    "100ml" -> NutrientBasis.PER_100ML
    else -> null
}

/** Null when the amount is missing, only a bound such as "<", or in an unknown unit. */
private fun NutrientDto.toMilligrams(): Double? {
    val amount = value ?: computed ?: return null
    if (amount < 0 || (modifier.orNullIfBlank() ?: "~") != "~") return null
    val factor = when (unit) {
        "g" -> BigDecimal("1000")
        "mg" -> BigDecimal.ONE
        "µg", "μg", "mcg" -> BigDecimal("0.001")
        else -> return null
    }
    return BigDecimal.valueOf(amount).multiply(factor).toDouble()
}

private fun String?.orNullIfBlank(): String? = this?.trim()?.ifEmpty { null }
