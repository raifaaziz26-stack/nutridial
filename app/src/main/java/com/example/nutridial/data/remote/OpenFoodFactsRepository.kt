package com.example.nutridial.data.remote

import com.example.nutridial.domain.model.ProductLookup
import com.example.nutridial.domain.repository.ProductRepository
import java.io.IOException
import kotlinx.serialization.SerializationException

class OpenFoodFactsRepository(private val api: OpenFoodFactsApi) : ProductRepository {
    override suspend fun findByBarcode(barcode: String): ProductLookup = try {
        val response = api.getProduct(barcode)
        val product = response.body()?.product
        when {
            response.code() == 404 -> ProductLookup.NotFound
            response.code() == 429 -> ProductLookup.TooManyRequests
            !response.isSuccessful -> ProductLookup.ServiceFailed
            product == null -> ProductLookup.NotFound
            else -> ProductLookup.Found(product.toDomain(barcode))
        }
    } catch (_: IOException) {
        ProductLookup.ConnectionFailed
    } catch (_: SerializationException) {
        ProductLookup.ServiceFailed
    }
}
