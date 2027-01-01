package com.example.nutridial.data

import com.example.nutridial.data.remote.OpenFoodFactsApi
import com.example.nutridial.data.remote.OpenFoodFactsRepository
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.Product
import com.example.nutridial.domain.model.ProductLookup
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Response shapes follow real Open Food Facts v3.6 responses. */
class OpenFoodFactsRepositoryTest {
    private val server = MockWebServer()
    private lateinit var repository: OpenFoodFactsRepository

    @Before
    fun setUp() {
        server.start()
        repository = OpenFoodFactsRepository(OpenFoodFactsApi.create(server.url("/"), "Test/1 (x)"))
    }

    @After
    fun tearDown() = server.shutdown()

    private fun find(response: MockResponse): ProductLookup {
        server.enqueue(response)
        return runBlocking { repository.findByBarcode("0089686010947") }
    }

    private fun product(json: String): Product =
        (find(MockResponse().setBody("""{"status":"success","product":$json}"""))
            as ProductLookup.Found).product

    private fun sodium(vararg sets: String): NutrientValue =
        product("""{"nutrition":{"input_sets":[${sets.joinToString()}]}}""")
            .nutrients.single { it.type == NutrientType.SODIUM }

    private fun set(
        nutrient: String,
        per: String = "serving",
        source: String = "packaging",
        preparation: String = "as_sold"
    ) = """{"per":"$per","source":"$source","preparation":"$preparation",
        "nutrients":{"sodium":$nutrient,"salt":null}}"""

    @Test
    fun mapsProductAndIdentifiesTheApp() {
        val product = product(
            """{"code":"0089686010947","product_name":"Noodles","product_name_id":"Mi Goreng",
            "brands":"Merek","serving_size":"1 serving (85 g)","ingredients_text":"Flour",
            "ingredients_text_id":"","last_modified_t":1796039950,"unknown":1,
            "nutrition":{"input_sets":[${set("""{"unit":"g","value":0.86}""")}]}}"""
        )
        assertEquals("Mi Goreng", product.name)
        assertEquals(listOf("Flour"), product.ingredientsTexts)
        assertEquals("1 serving (85 g)", product.servingSize)
        assertEquals(LocalDate.of(2026, 11, 30), product.lastUpdated)
        assertEquals(NutrientType.entries, product.nutrients.map { it.type })

        val request = server.takeRequest()
        assertEquals("Test/1 (x)", request.getHeader("User-Agent"))
        assertTrue(request.path!!.startsWith("/api/v3.6/product/0089686010947.json?fields="))
    }

    @Test
    fun keepsBothIngredientTextsAndOnlyGramServings() {
        val both = product("""{"ingredients_text":"E452","ingredients_text_id":"Fosfat"}""")
        assertEquals(listOf("Fosfat", "E452"), both.ingredientsTexts)

        fun servingGrams(quantity: String, unit: String) = product(
            """{"serving_quantity":$quantity,"serving_quantity_unit":"$unit"}"""
        ).servingGrams
        assertEquals(85.0, servingGrams("85", "g")!!, 0.0)
        assertEquals(85.0, servingGrams("\"85\"", "g")!!, 0.0)
        assertNull(servingGrams("250", "ml"))
        assertNull(servingGrams("0", "g"))
        assertNull(servingGrams("\"\"", "g"))
        assertNull(both.servingGrams)
    }

    @Test
    fun convertsGramsToMilligrams() {
        val expected = NutrientValue(
            NutrientType.SODIUM, 860.0, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING
        )
        assertEquals(expected, sodium(set("""{"unit":"g","value":0.86,"value_computed":0.869}""")))
        assertEquals(expected, sodium(set("""{"unit":"mg","value":860}""")))
    }

    @Test
    fun missingDataStaysUnknownAndRealZeroStaysZero() {
        product("""{"code":"1"}""").nutrients.forEach {
            assertNull(it.amount)
            assertNull(it.unit)
        }
        assertNull(sodium(set("null")).amount)
        assertEquals(0.0, sodium(set("""{"unit":"g","value":0}""")).amount!!, 0.0)
    }

    @Test
    fun estimatesAreNeverUsed() {
        assertNull(sodium(set("""{"unit":"g","value":0.5}""", source = "estimate")).amount)
    }

    @Test
    fun preparedValuesBoundsAndUnknownUnitsAreNotUsed() {
        assertNull(sodium(set("""{"unit":"g","value":0.5}""", preparation = "prepared")).amount)
        assertNull(sodium(set("""{"unit":"g","value":0.5,"modifier":"<"}""")).amount)
        assertNull(sodium(set("""{"unit":"% DV","value":5}""")).amount)
    }

    @Test
    fun prefersServingOverPer100() {
        val per100 = set("""{"unit":"g","value":1.0}""", per = "100g")
        val serving = set("""{"unit":"g","value_computed":0.0064}""", source = "manufacturer")
        assertEquals(6.4, sodium(per100, serving).amount!!, 1e-9)
        assertEquals(NutrientBasis.PER_SERVING, sodium(per100, serving).basis)
        assertEquals(NutrientBasis.PER_100G, sodium(per100).basis)
        assertEquals(
            NutrientBasis.PER_100ML,
            sodium(set("""{"unit":"g","value":1}""", per = "100ml")).basis
        )
    }

    @Test
    fun failuresAreToldApart() {
        assertEquals(
            ProductLookup.NotFound,
            find(MockResponse().setResponseCode(404).setBody("""{"status":"failure"}"""))
        )
        assertEquals(ProductLookup.NotFound, find(MockResponse().setBody("{}")))
        assertEquals(ProductLookup.TooManyRequests, find(MockResponse().setResponseCode(429)))
        assertEquals(ProductLookup.ServiceFailed, find(MockResponse().setResponseCode(503)))
        assertEquals(ProductLookup.ServiceFailed, find(MockResponse().setBody("<html>")))
    }

    @Test
    fun unreachableServerIsAConnectionFailure() {
        server.shutdown()
        val result = runBlocking { repository.findByBarcode("0089686010947") }
        assertEquals(ProductLookup.ConnectionFailed, result)
    }
}
