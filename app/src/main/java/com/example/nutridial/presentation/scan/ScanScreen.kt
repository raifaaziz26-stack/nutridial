package com.example.nutridial.presentation.scan

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.nutridial.presentation.common.AppCard
import com.example.nutridial.presentation.common.HeroHeader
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
                    .clip(MaterialTheme.shapes.large)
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
    ScrollingScreen(
        hero = {
            HeroHeader(stringResource(R.string.nav_scan)) {
                Text(stringResource(R.string.scan_intro), style = MaterialTheme.typography.bodyLarge)
            }
        }
    ) {
        if (state.isScanning) {
            Box {
                camera()
                ScanFrame(Modifier.matchParentSize())
            }
            Text(
                stringResource(R.string.scan_in_progress),
                style = MaterialTheme.typography.bodyLarge
            )
            OutlinedButton(onStopClick, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text(stringResource(R.string.scan_stop))
            }
        } else {
            Button(onStartClick, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Icon(painterResource(R.drawable.ic_scan), contentDescription = null)
                Text(stringResource(R.string.scan_start), Modifier.padding(start = 8.dp))
            }
            state.message?.let { ScanMessage(it) }
        }
        SectionTitle(R.string.scan_tips_title)
        AppCard {
            listOf(R.string.scan_tip_position, R.string.scan_tip_light, R.string.scan_tip_steady)
                .forEachIndexed { index, tip -> Tip(index + 1, stringResource(tip)) }
        }
    }
}

@Composable
private fun Tip(number: Int, text: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer
        ) {
            Box(Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp), Alignment.Center) {
                Text(number.toString(), style = MaterialTheme.typography.titleMedium)
            }
        }
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

/** Corner marks that show where to hold the barcode. */
@Composable
private fun ScanFrame(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val length = 36.dp.toPx()
        val left = size.width * 0.12f
        val right = size.width - left
        val top = size.height * 0.28f
        val bottom = size.height - top
        listOf(left to 1, right to -1).forEach { (x, horizontal) ->
            listOf(top to 1, bottom to -1).forEach { (y, vertical) ->
                val corner = Offset(x, y)
                listOf(
                    Offset(x + length * horizontal, y), Offset(x, y + length * vertical)
                ).forEach { end ->
                    drawLine(Color.White, corner, end, 5.dp.toPx(), StrokeCap.Round)
                }
            }
        }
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
