package com.example.nutridial.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.nutridial.domain.model.ProductLookup
import com.example.nutridial.domain.repository.ProductRepository
import com.example.nutridial.presentation.product.ProductViewModel
import com.example.nutridial.presentation.scan.ScanUiState
import com.example.nutridial.presentation.scan.ScanViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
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
    fun retryLooksTheProductUpAgain() {
        val results = ArrayDeque(listOf(ProductLookup.ConnectionFailed, ProductLookup.NotFound))
        val requested = mutableListOf<String>()
        val viewModel = ProductViewModel(
            SavedStateHandle(mapOf(ProductViewModel.BARCODE_ARG to barcode)),
            object : ProductRepository {
                override suspend fun findByBarcode(barcode: String): ProductLookup {
                    requested += barcode
                    return results.removeFirst()
                }
            }
        )
        assertEquals(ProductLookup.ConnectionFailed, viewModel.uiState.value.lookup)
        viewModel.retry()
        assertEquals(ProductLookup.NotFound, viewModel.uiState.value.lookup)
        assertEquals(listOf(barcode, barcode), requested)
    }
}
