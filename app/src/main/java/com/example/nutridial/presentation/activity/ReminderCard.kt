package com.example.nutridial.presentation.activity

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import com.example.nutridial.R
import com.example.nutridial.presentation.common.AppCard
import com.example.nutridial.presentation.common.TimeFormat
import java.time.LocalTime

/** Only where the time picker starts; the user confirms the time before anything is scheduled. */
private val FirstPickerTime: LocalTime = LocalTime.of(8, 0)

/** Notification permission is only asked for when the user turns the reminder on. */
@Composable
fun ReminderCard(time: LocalTime?, onTimeChange: (LocalTime?) -> Unit) {
    val context = LocalContext.current
    var isPickingTime by rememberSaveable { mutableStateOf(false) }
    var isPermissionDenied by rememberSaveable { mutableStateOf(false) }
    val requestPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        isPickingTime = isGranted
        isPermissionDenied = !isGranted
    }

    fun turnOn() {
        when {
            NotificationManagerCompat.from(context).areNotificationsEnabled() -> {
                isPermissionDenied = false
                isPickingTime = true
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            else -> isPermissionDenied = true
        }
    }

    if (isPickingTime) {
        TimeDialog(
            initial = time ?: FirstPickerTime,
            onConfirm = {
                isPickingTime = false
                onTimeChange(it)
            },
            onDismiss = { isPickingTime = false }
        )
    }
    AppCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(
                    value = time != null,
                    role = Role.Switch,
                    onValueChange = { isOn -> if (isOn) turnOn() else onTimeChange(null) }
                ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.reminder_switch),
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge
            )
            Switch(checked = time != null, onCheckedChange = null)
        }
        if (time != null) {
            OutlinedButton(
                onClick = { isPickingTime = true },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            ) {
                Text(stringResource(R.string.reminder_time, TimeFormat.format(time)))
            }
        }
        Text(stringResource(R.string.reminder_help), style = MaterialTheme.typography.bodyMedium)
        if (isPermissionDenied) {
            Text(
                stringResource(R.string.reminder_denied),
                style = MaterialTheme.typography.bodyLarge
            )
            OutlinedButton(
                onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    )
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            ) {
                Text(stringResource(R.string.reminder_open_settings))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(initial: LocalTime, onConfirm: (LocalTime) -> Unit, onDismiss: () -> Unit) {
    val state = rememberTimePickerState(initial.hour, initial.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reminder_pick_time)) },
        text = { TimeInput(state) },
        confirmButton = {
            TextButton({ onConfirm(LocalTime.of(state.hour, state.minute)) }) {
                Text(stringResource(R.string.profile_save))
            }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
