package com.example.nutridial.data.remote

import java.util.concurrent.TimeUnit
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Open Food Facts product reads. The version is pinned because 3.6 reports where each nutrient
 * value comes from, which is how estimates are told apart from label data.
 */
interface OpenFoodFactsApi {
    @GET("api/v3.6/product/{barcode}.json")
    suspend fun getProduct(
        @Path("barcode") barcode: String,
        @Query("fields") fields: String = FIELDS
    ): Response<ProductResponseDto>

    companion object {
        const val BASE_URL = "https://world.openfoodfacts.org/"

        private const val FIELDS = "code,product_name,product_name_id,brands,serving_size," +
            "serving_quantity,serving_quantity_unit,ingredients_text,ingredients_text_id,last_modified_t,nutrition"

        /** The service requires a [userAgent] that identifies the app and a contact. */
        fun create(baseUrl: HttpUrl, userAgent: String): OpenFoodFactsApi {
            val client = OkHttpClient.Builder()
                .callTimeout(20, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    chain.proceed(
                        chain.request().newBuilder().header("User-Agent", userAgent).build()
                    )
                }
                .build()
            val json = Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            }
            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(OpenFoodFactsApi::class.java)
        }
    }
}

@Serializable
data class ProductResponseDto(val product: ProductDto? = null)

@Serializable
data class ProductDto(
    val code: String? = null,
    @SerialName("product_name") val name: String? = null,
    @SerialName("product_name_id") val nameIndonesian: String? = null,
    val brands: String? = null,
    @SerialName("serving_size") val servingSize: String? = null,
    /** Seen as a number, but kept loose so an odd value cannot fail the whole product. */
    @SerialName("serving_quantity") val servingQuantity: JsonPrimitive? = null,
    @SerialName("serving_quantity_unit") val servingQuantityUnit: String? = null,
    @SerialName("ingredients_text") val ingredients: String? = null,
    @SerialName("ingredients_text_id") val ingredientsIndonesian: String? = null,
    @SerialName("last_modified_t") val lastModifiedEpochSeconds: Long? = null,
    val nutrition: NutritionDto? = null
)

@Serializable
data class NutritionDto(
    @SerialName("input_sets") val inputSets: List<NutrientSetDto> = emptyList()
)

@Serializable
data class NutrientSetDto(
    val source: String? = null,
    val preparation: String? = null,
    val per: String? = null,
    val nutrients: Map<String, NutrientDto?> = emptyMap()
)

/** [computed] is derived by the service from the same set, e.g. sodium from declared salt. */
@Serializable
data class NutrientDto(
    val value: Double? = null,
    @SerialName("value_computed") val computed: Double? = null,
    val unit: String? = null,
    val modifier: String? = null
)
