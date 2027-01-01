package com.example.nutridial.presentation

import android.graphics.Bitmap
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nutridial.R
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.Product
import com.example.nutridial.domain.model.ProductLookup
import com.example.nutridial.domain.model.UserNutritionLimit
import com.example.nutridial.domain.usecase.AnalyzeNutrition
import com.example.nutridial.presentation.product.ProductContent
import com.example.nutridial.presentation.product.ProductUiState
import com.example.nutridial.presentation.scan.ProductBarcodeOptions
import com.example.nutridial.presentation.scan.ScanContent
import com.example.nutridial.presentation.scan.ScanUiState
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScanFlowTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun text(@StringRes id: Int) = composeRule.activity.getString(id)

    @Test
    fun scannerReadsAnEan13Image() {
        val scanner = BarcodeScanning.getClient(ProductBarcodeOptions)
        val image = InputImage.fromBitmap(ean13Bitmap("3017620422003"), 0)
        assertEquals(listOf("3017620422003"), Tasks.await(scanner.process(image)).map { it.rawValue })
        scanner.close()
    }

    @Test
    fun deniedPermissionOffersSettings() {
        composeRule.setContent {
            ScanContent(
                ScanUiState(message = ScanUiState.Message.PERMISSION_DENIED), {}, {}, camera = {}
            )
        }
        composeRule.onNodeWithText(text(R.string.scan_permission_denied)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.scan_open_settings)).assertIsDisplayed()
    }

    @Test
    fun partialProductShowsWhatIsMissing() {
        val product = Product(
            barcode = "3017620422003",
            name = "Produk Uji",
            brand = null,
            servingSize = null,
            servingGrams = 15.0,
            nutrients = listOf(
                NutrientValue(NutrientType.POTASSIUM, null, null, NutrientBasis.UNKNOWN),
                NutrientValue(NutrientType.PHOSPHORUS, null, null, NutrientBasis.UNKNOWN),
                NutrientValue(
                    NutrientType.SODIUM, 42.8, NutrientUnit.MILLIGRAM, NutrientBasis.PER_100G
                )
            ),
            ingredientsTexts = emptyList(),
            source = "Open Food Facts",
            sourceUrl = "https://world.openfoodfacts.org/product/3017620422003",
            lastUpdated = null
        )
        composeRule.setContent {
            val limit = UserNutritionLimit(
                NutrientType.SODIUM, 5.0, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING
            )
            ProductContent(
                ProductUiState(
                    product.barcode,
                    ProductLookup.Found(product),
                    AnalyzeNutrition()(product.nutrients, product.servingGrams, listOf(limit))
                ),
                {},
                {}
            )
        }
        composeRule.onNodeWithText("42,8 mg per 100 g", substring = true).performScrollTo().assertIsDisplayed()
        assertEquals(
            2,
            composeRule.onAllNodesWithText(text(R.string.explain_unavailable))
                .fetchSemanticsNodes().size
        )
        composeRule.onNodeWithText("6,42 mg per porsi", substring = true).assertExists()
        // Only sodium was compared, so it is the only nutrient with a chart.
        assertEquals(
            1,
            composeRule.onAllNodesWithContentDescription("Grafik", substring = true)
                .fetchSemanticsNodes().size
        )
        composeRule.onNodeWithContentDescription(
            "Grafik: kandungan 6,42 mg per porsi, batas 5 mg per porsi."
        ).assertExists()
        composeRule.onNodeWithText("1,42 mg", substring = true).assertExists()
        composeRule.onNodeWithText(text(R.string.disclaimer)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun connectionFailureCanBeRetried() {
        var retries = 0
        composeRule.setContent {
            ProductContent(
                ProductUiState("3017620422003", ProductLookup.ConnectionFailed), {}, { retries++ }
            )
        }
        composeRule.onNodeWithText(text(R.string.product_offline)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.retry)).performClick()
        assertEquals(1, retries)
    }

    /** Draws the standard EAN-13 bar pattern with quiet zones. */
    private fun ean13Bitmap(code: String): Bitmap {
        val left = listOf(
            "0001101", "0011001", "0010011", "0111101", "0100011",
            "0110001", "0101111", "0111011", "0110111", "0001011"
        )
        val right = left.map { p -> p.map { if (it == '0') '1' else '0' }.joinToString("") }
        val parity = listOf(
            "LLLLLL", "LLGLGG", "LLGGLG", "LLGGGL", "LGLLGG",
            "LGGLLG", "LGGGLL", "LGLGLG", "LGLGGL", "LGGLGL"
        )[code[0] - '0']
        val bars = buildString {
            append("101")
            for (i in 1..6) {
                val digit = code[i] - '0'
                append(if (parity[i - 1] == 'L') left[digit] else right[digit].reversed())
            }
            append("01010")
            for (i in 7..12) append(right[code[i] - '0'])
            append("101")
        }
        val module = 5
        val quiet = 12 * module
        val bitmap = Bitmap.createBitmap(
            bars.length * module + 2 * quiet, 300, Bitmap.Config.ARGB_8888
        )
        bitmap.eraseColor(Color.WHITE)
        bars.forEachIndexed { index, bar ->
            if (bar == '1') {
                for (x in 0 until module) for (y in 40 until 260) {
                    bitmap.setPixel(quiet + index * module + x, y, Color.BLACK)
                }
            }
        }
        return bitmap
    }
}
