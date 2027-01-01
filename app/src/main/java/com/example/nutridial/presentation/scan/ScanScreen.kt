package com.example.nutridial.presentation.scan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.nutridial.R
import com.example.nutridial.presentation.common.ScreenTitle
import com.example.nutridial.presentation.common.ScrollingScreen
import com.example.nutridial.presentation.common.SectionTitle

/** Static guidance only: the camera and its state arrive with the scanner in Phase 3. */
@Composable
fun ScanScreen(onViewSamplesClick: () -> Unit) {
    ScrollingScreen {
        ScreenTitle(stringResource(R.string.nav_scan))
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    painterResource(R.drawable.ic_scan),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp)
                )
                Text(
                    stringResource(R.string.scan_unavailable),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
        SectionTitle(R.string.scan_tips_title)
        listOf(R.string.scan_tip_position, R.string.scan_tip_light, R.string.scan_tip_steady)
            .forEach { Text(stringResource(it), style = MaterialTheme.typography.bodyLarge) }
        OutlinedButton(
            onClick = onViewSamplesClick,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text(stringResource(R.string.scan_view_samples))
        }
    }
}
