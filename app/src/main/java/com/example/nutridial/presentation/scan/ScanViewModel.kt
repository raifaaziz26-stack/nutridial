package com.example.nutridial.presentation.scan

import androidx.lifecycle.ViewModel
import com.example.nutridial.domain.usecase.IsValidBarcode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ScanUiState(
    val isScanning: Boolean = false,
    val message: Message? = null,
    /** Set once a barcode is read, until the screen has opened its product. */
    val detectedBarcode: String? = null
) {
    enum class Message { PERMISSION_DENIED, CAMERA_FAILED }
}

class ScanViewModel : ViewModel() {
    private val isValidBarcode = IsValidBarcode()
    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun onPermissionResult(granted: Boolean) {
        _uiState.value = if (granted) {
            ScanUiState(isScanning = true)
        } else {
            ScanUiState(message = ScanUiState.Message.PERMISSION_DENIED)
        }
    }

    /** Stops at the first valid code: frames keep arriving while the product screen opens. */
    fun onBarcodesRead(barcodes: List<String>) = _uiState.update { state ->
        val barcode = barcodes.firstOrNull { isValidBarcode(it) }
        if (!state.isScanning || barcode == null) state else ScanUiState(detectedBarcode = barcode)
    }

    fun onDetectedBarcodeHandled() = _uiState.update { it.copy(detectedBarcode = null) }

    fun onCameraFailed() {
        _uiState.value = ScanUiState(message = ScanUiState.Message.CAMERA_FAILED)
    }

    fun stopScanning() = _uiState.update { it.copy(isScanning = false) }
}
