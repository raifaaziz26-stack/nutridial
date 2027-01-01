package com.example.nutridial.domain

import com.example.nutridial.domain.model.ActivityPlan
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.usecase.CountPlanRecords
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class CountPlanRecordsTest {
    private val today = LocalDate.of(2027, 1, 10)
    private val count = CountPlanRecords { today }

    private fun record(type: String, daysAgo: Long) =
        ActivityRecord(date = today.minusDays(daysAgo), activityType = type, durationMinutes = 10)

    private fun countOf(type: String, vararg records: ActivityRecord) =
        count(listOf(ActivityPlan(activityType = type)), records.toList())
            .single().recordsInLastSevenDays

    @Test
    fun countsTodayAndTheSixDaysBefore() {
        assertEquals(
            2, countOf("Jalan", record("Jalan", 0), record("Jalan", 6), record("Jalan", 7))
        )
    }

    @Test
    fun ignoresCaseAndSurroundingSpaces() {
        assertEquals(2, countOf("Jalan kaki ", record("jalan kaki", 0), record(" JALAN KAKI", 1)))
    }

    @Test
    fun otherActivitiesAreNotCounted() {
        assertEquals(0, countOf("Jalan", record("Jalan cepat", 0), record("Senam", 0)))
    }
}
