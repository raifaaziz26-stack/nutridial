package com.example.nutridial.domain.usecase

import com.example.nutridial.domain.model.ActivityRecord
import java.time.LocalDate

/** [steps] is null when no record in the period has a step count. */
data class ActivityTotal(val minutes: Int, val steps: Int?)

/** [minutes] is null when nothing was recorded that day, which is not the same as zero. */
data class DailyMinutes(val date: LocalDate, val minutes: Int?)

data class ActivitySummary(
    val today: ActivityTotal,
    val lastSevenDays: ActivityTotal,
    /** The last seven days, oldest first. */
    val minutesPerDay: List<DailyMinutes>
)

/** This date and the six days before it. */
fun LocalDate.lastSevenDays(): ClosedRange<LocalDate> = minusDays(6)..this

/** Plain totals only. Activity is never rated or compared with a recommended amount. */
class SummarizeActivity(private val today: () -> LocalDate = LocalDate::now) {
    operator fun invoke(records: List<ActivityRecord>): ActivitySummary {
        val today = today()
        return ActivitySummary(
            today = total(records.filter { it.date == today }),
            lastSevenDays = total(records.filter { it.date in today.lastSevenDays() }),
            minutesPerDay = (6L downTo 0L).map { daysAgo ->
                val date = today.minusDays(daysAgo)
                val ofDay = records.filter { it.date == date }
                DailyMinutes(date, if (ofDay.isEmpty()) null else total(ofDay).minutes)
            }
        )
    }

    private fun total(records: List<ActivityRecord>) = ActivityTotal(
        minutes = records.sumOf { it.durationMinutes },
        steps = records.mapNotNull { it.steps }.takeIf { it.isNotEmpty() }?.sum()
    )
}
