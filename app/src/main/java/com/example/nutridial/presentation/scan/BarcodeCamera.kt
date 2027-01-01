package com.example.nutridial.presentation.scan

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import java.util.concurrent.ExecutionException

/** Retail product formats only. */
val ProductBarcodeOptions: BarcodeScannerOptions = BarcodeScannerOptions.Builder()
    .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A)
    .build()

/** Camera preview that reports barcodes. Images are analyzed on the device and never stored. */
@Composable
fun BarcodeCamera(
    onBarcodesRead: (List<String>) -> Unit,
    onCameraFailed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnBarcodesRead by rememberUpdatedState(onBarcodesRead)
    val currentOnCameraFailed by rememberUpdatedState(onCameraFailed)
    val controller = remember(context) { LifecycleCameraController(context) }

    DisposableEffect(controller, lifecycleOwner) {
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val scanner = BarcodeScanning.getClient(ProductBarcodeOptions)
        var isActive = true

        controller.setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
        controller.setImageAnalysisAnalyzer(
            mainExecutor,
            MlKitAnalyzer(
                listOf(scanner),
                ImageAnalysis.COORDINATE_SYSTEM_ORIGINAL,
                mainExecutor
            ) { result ->
                val barcodes = result.getValue(scanner).orEmpty().mapNotNull { it.rawValue }
                if (isActive && barcodes.isNotEmpty()) currentOnBarcodesRead(barcodes)
            }
        )
        controller.initializationFuture.addListener(
            {
                if (isActive) {
                    val isUsable = try {
                        controller.initializationFuture.get()
                        controller.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                    } catch (_: ExecutionException) {
                        false
                    }
                    if (isUsable) {
                        controller.bindToLifecycle(lifecycleOwner)
                    } else {
                        currentOnCameraFailed()
                    }
                }
            },
            mainExecutor
        )

        onDispose {
            isActive = false
            controller.clearImageAnalysisAnalyzer()
            controller.unbind()
            scanner.close()
        }
    }

    AndroidView(
        factory = {
            PreviewView(it).apply {
                // A TextureView respects Compose clipping and scrolling.
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                this.controller = controller
            }
        },
        modifier = modifier
    )
}
