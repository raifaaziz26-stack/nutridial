package com.example.nutridial.data.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.nutridial.MainActivity
import com.example.nutridial.R
import com.example.nutridial.domain.usecase.nextReminder
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

class ReminderScheduler(private val context: Context) {
    private val workManager get() = WorkManager.getInstance(context)

    /** Keeps the scheduled reminder equal to [time], where null means no reminder. */
    suspend fun follow(time: Flow<LocalTime?>) {
        // The process may have been started to show a reminder that is due right now. Updating it
        // then would move it to tomorrow, so the first value only fills in a missing schedule.
        var policy = ExistingPeriodicWorkPolicy.KEEP
        time.distinctUntilChanged().collect {
            if (it == null) workManager.cancelUniqueWork(WORK_NAME) else schedule(it, policy)
            policy = ExistingPeriodicWorkPolicy.UPDATE
        }
    }

    fun schedule(time: LocalTime, policy: ExistingPeriodicWorkPolicy) {
        val next = nextReminder(time, ZonedDateTime.now())
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setNextScheduleTimeOverride(next.toInstant().toEpochMilli())
            .setInputData(workDataOf(ReminderWorker.TIME_KEY to time.toString()))
            .build()
        workManager.enqueueUniquePeriodicWork(WORK_NAME, policy, request)
    }

    companion object {
        const val WORK_NAME = "activity-reminder"
    }
}

class ReminderWorker(context: Context, parameters: WorkerParameters) :
    Worker(context, parameters) {
    override fun doWork(): Result {
        showReminder(applicationContext)
        // Aims for the same clock time again, so that delays do not add up.
        inputData.getString(TIME_KEY)?.let {
            ReminderScheduler(applicationContext)
                .schedule(LocalTime.parse(it), ExistingPeriodicWorkPolicy.UPDATE)
        }
        return Result.success()
    }

    companion object {
        const val TIME_KEY = "time"
    }
}

/** The text has no health information, because it can be visible on the lock screen. */
private fun showReminder(context: Context) {
    val isAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    if (!isAllowed) return

    val manager = NotificationManagerCompat.from(context)
    manager.createNotificationChannel(
        NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_title),
            NotificationManager.IMPORTANCE_DEFAULT
        )
    )
    val openApp = PendingIntent.getActivity(
        context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
    )
    manager.notify(
        NOTIFICATION_ID,
        NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_activity)
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(context.getString(R.string.reminder_text))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
    )
}

private const val CHANNEL_ID = "activity-reminder"
private const val NOTIFICATION_ID = 1
