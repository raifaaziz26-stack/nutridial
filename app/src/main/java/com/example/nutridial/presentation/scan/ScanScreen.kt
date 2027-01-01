package com.example.nutridial.presentation.scan

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.presentation.common.ScreenTitle
import com.example.nutridial.presentation.common.ScrollingScreen
import com.example.nutridial.presentation.common.SectionTitle

@Composable
fun ScanScreen(onBarcodeDetected: (String) -> Unit, viewModel: ScanViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        viewModel::onPermissionResult
    )

    LaunchedEffect(state.detectedBarcode) {
        state.detectedBarcode?.let {
            viewModel.onDetectedBarcodeHandled()
            onBarcodeDetected(it)
        }
    }

    ScanContent(
        state = state,
        // Reports "granted" straight away when the permission is already held.
        onStartClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
        onStopClick = viewModel::stopScanning,
        camera = {
            val description = stringResource(R.string.scan_camera_description)
            BarcodeCamera(
                onBarcodesRead = viewModel::onBarcodesRead,
                onCameraFailed = viewModel::onCameraFailed,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(MaterialTheme.shapes.medium)
                    .semantics { contentDescription = description }
            )
        }
    )
}

@Composable
fun ScanContent(
    state: ScanUiState,
    onStartClick: () -> Unit,
    onStopClick: () -> Unit,
    camera: @Composable () -> Unit
) {
    ScrollingScreen {
        ScreenTitle(stringResource(R.string.nav_scan))
        if (state.isScanning) {
            camera()
            Text(
                stringResource(R.string.scan_in_progress),
                style = MaterialTheme.typography.bodyLarge
            )
            OutlinedButton(onStopClick, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text(stringResource(R.string.scan_stop))
            }
        } else {
            Text(stringResource(R.string.scan_intro), style = MaterialTheme.typography.bodyLarge)
            Button(onStartClick, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Icon(painterResource(R.drawable.ic_scan), contentDescription = null)
                Text(stringResource(R.string.scan_start), Modifier.padding(start = 8.dp))
            }
            state.message?.let { ScanMessage(it) }
        }
        SectionTitle(R.string.scan_tips_title)
        listOf(R.string.scan_tip_position, R.string.scan_tip_light, R.string.scan_tip_steady)
            .forEach { Text(stringResource(it), style = MaterialTheme.typography.bodyLarge) }
    }
}

@Composable
private fun ScanMessage(message: ScanUiState.Message) {
    val context = LocalContext.current
    val isPermission = message == ScanUiState.Message.PERMISSION_DENIED
    Text(
        stringResource(
            if (isPermission) R.string.scan_permission_denied else R.string.scan_camera_failed
        ),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
    if (isPermission) {
        // Android stops showing its dialog after repeated denials, so offer the settings too.
        OutlinedButton(
            onClick = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text(stringResource(R.string.scan_open_settings))
        }
    }
}
