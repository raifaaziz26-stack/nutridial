package com.example.nutridial.domain.usecase

import com.example.nutridial.domain.model.ActivityPlan
import com.example.nutridial.domain.model.ActivityRecord
import java.time.LocalDate

data class PlanWithCount(val plan: ActivityPlan, val recordsInLastSevenDays: Int)

/**
 * Counts how often each planned activity was recorded in the last seven days. Records have no link
 * to a plan, so they are matched by the activity name. The count is not rated against the plan.
 */
class CountPlanRecords(private val today: () -> LocalDate = LocalDate::now) {
    operator fun invoke(
        plans: List<ActivityPlan>,
        records: List<ActivityRecord>
    ): List<PlanWithCount> {
        val period = today().lastSevenDays()
        val recent = records.filter { it.date in period }
        return plans.map { plan ->
            val name = plan.activityType.trim()
            PlanWithCount(
                plan, recent.count { it.activityType.trim().equals(name, ignoreCase = true) }
            )
        }
    }
}
