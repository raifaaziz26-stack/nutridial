package com.example.nutridial.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.nutridial.data.mock.InMemoryProfileRepository
import com.example.nutridial.data.mock.MockScanHistoryRepository
import com.example.nutridial.domain.model.AnalysisStatus
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.Product
import com.example.nutridial.domain.model.ProductLookup
import com.example.nutridial.domain.model.UserNutritionLimit
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.domain.repository.ProductRepository
import com.example.nutridial.presentation.product.ProductViewModel
import com.example.nutridial.presentation.scan.ScanUiState
import com.example.nutridial.presentation.scan.ScanViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScanAndProductViewModelTest {
    private val barcode = "3017620422003"

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun scanningStopsAtFirstValidBarcode() {
        val viewModel = ScanViewModel()
        viewModel.onPermissionResult(granted = true)
        viewModel.onBarcodesRead(listOf("3017620422004"))
        assertTrue(viewModel.uiState.value.isScanning)

        viewModel.onBarcodesRead(listOf(barcode))
        assertEquals(ScanUiState(detectedBarcode = barcode), viewModel.uiState.value)

        viewModel.onDetectedBarcodeHandled()
        viewModel.onBarcodesRead(listOf(barcode))
        assertNull(viewModel.uiState.value.detectedBarcode)
    }

    @Test
    fun deniedPermissionAndCameraFailureAreReported() {
        val viewModel = ScanViewModel()
        viewModel.onPermissionResult(granted = false)
        assertEquals(ScanUiState.Message.PERMISSION_DENIED, viewModel.uiState.value.message)
        viewModel.onPermissionResult(granted = true)
        assertNull(viewModel.uiState.value.message)
        viewModel.onCameraFailed()
        assertEquals(ScanUiState.Message.CAMERA_FAILED, viewModel.uiState.value.message)
        assertFalse(viewModel.uiState.value.isScanning)
    }

    @Test
    fun changedLimitsReanalyzeWithoutAnotherRequest() = runTest {
        val product = Product(
            barcode = barcode,
            name = null,
            brand = null,
            servingSize = null,
            servingGrams = null,
            nutrients = listOf(
                NutrientValue(
                    NutrientType.SODIUM, 700.0, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING
                )
            ),
            ingredientsTexts = listOf("Garam, E452"),
            source = "",
            sourceUrl = "",
            lastUpdated = null
        )
        var requests = 0
        val handle = SavedStateHandle(mapOf(ProductViewModel.BARCODE_ARG to barcode))
        val profiles = InMemoryProfileRepository()
        val history = MockScanHistoryRepository(emptyList())
        val viewModel = ProductViewModel(
            handle,
            object : ProductRepository {
                override suspend fun findByBarcode(barcode: String): ProductLookup {
                    requests++
                    return ProductLookup.Found(product)
                }
            },
            profiles,
            history
        )
        fun status() = viewModel.uiState.value.analyses.single().status
        assertEquals(AnalysisStatus.LIMIT_NOT_SET, status())
        assertEquals(listOf("E452"), viewModel.uiState.value.phosphateAdditives)

        val limit = UserNutritionLimit(
            NutrientType.SODIUM, 500.0, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING
        )
        profiles.save(UserProfile(limits = listOf(limit)))
        assertEquals(AnalysisStatus.EXCEEDS_LIMIT, status())
        assertEquals(1, requests)

        // History keeps the result from the time of the scan.
        val saved = history.history.value.single()
        assertEquals(barcode, saved.barcode)
        assertEquals(AnalysisStatus.LIMIT_NOT_SET, saved.analyses.single().status)
        assertEquals(listOf("E452"), saved.phosphateKeywords)

        // Recreating the screen from saved state must not add a second entry.
        ProductViewModel(
            handle,
            object : ProductRepository {
                override suspend fun findByBarcode(barcode: String) = ProductLookup.Found(product)
            },
            profiles,
            history
        )
        assertEquals(1, history.history.value.size)
    }

    @Test
    fun retryLooksTheProductUpAgain() {
        val results = ArrayDeque(listOf(ProductLookup.ConnectionFailed, ProductLookup.NotFound))
        val requested = mutableListOf<String>()
        val history = MockScanHistoryRepository(emptyList())
        val viewModel = ProductViewModel(
            SavedStateHandle(mapOf(ProductViewModel.BARCODE_ARG to barcode)),
            object : ProductRepository {
                override suspend fun findByBarcode(barcode: String): ProductLookup {
                    requested += barcode
                    return results.removeFirst()
                }
            },
            InMemoryProfileRepository(),
            history
        )
        assertEquals(ProductLookup.ConnectionFailed, viewModel.uiState.value.lookup)
        viewModel.retry()
        assertEquals(ProductLookup.NotFound, viewModel.uiState.value.lookup)
        assertEquals(listOf(barcode, barcode), requested)
        assertTrue(history.history.value.isEmpty())
    }
}
