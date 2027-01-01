package com.example.nutridial.domain.usecase

import com.example.nutridial.domain.model.ActivityRecord
import java.time.LocalDate

/** [steps] is null when no record in the period has a step count. */
data class ActivityTotal(val minutes: Int, val steps: Int?)

data class ActivitySummary(val today: ActivityTotal, val lastSevenDays: ActivityTotal)

/** Plain totals only. Activity is never rated or compared with a recommended amount. */
class SummarizeActivity(private val today: () -> LocalDate = LocalDate::now) {
    operator fun invoke(records: List<ActivityRecord>): ActivitySummary {
        val today = today()
        return ActivitySummary(
            today = total(records.filter { it.date == today }),
            lastSevenDays = total(records.filter { it.date in today.minusDays(6)..today })
        )
    }

    private fun total(records: List<ActivityRecord>) = ActivityTotal(
        minutes = records.sumOf { it.durationMinutes },
        steps = records.mapNotNull { it.steps }.takeIf { it.isNotEmpty() }?.sum()
    )
}
