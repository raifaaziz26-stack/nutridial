package com.example.nutridial.domain.model

import java.time.LocalDate

/** [nutrients] always has one entry per [NutrientType]; missing data has a null amount. */
data class Product(
    val barcode: String,
    val name: String?,
    val brand: String?,
    val servingSize: String?,
    val nutrients: List<NutrientValue>,
    val ingredientsText: String?,
    val source: String,
    val sourceUrl: String,
    val lastUpdated: LocalDate?
)

sealed interface ProductLookup {
    data class Found(val product: Product) : ProductLookup
    data object NotFound : ProductLookup
    data object ConnectionFailed : ProductLookup
    data object TooManyRequests : ProductLookup
    data object ServiceFailed : ProductLookup
}
