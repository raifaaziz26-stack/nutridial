package com.example.nutridial.domain

import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.usecase.ActivityTotal
import com.example.nutridial.domain.usecase.SummarizeActivity
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class SummarizeActivityTest {
    private val today = LocalDate.of(2027, 1, 2)
    private val summarize = SummarizeActivity { today }

    private fun record(daysAgo: Long, minutes: Int, steps: Int? = null) = ActivityRecord(
        date = today.minusDays(daysAgo),
        activityType = "Jalan",
        durationMinutes = minutes,
        steps = steps
    )

    @Test
    fun totalsTodayAndLastSevenDays() {
        val summary = summarize(
            listOf(record(0, 10, 1000), record(0, 5), record(6, 20, 500), record(7, 99, 9999))
        )
        assertEquals(ActivityTotal(15, 1000), summary.today)
        assertEquals(ActivityTotal(35, 1500), summary.lastSevenDays)
    }

    @Test
    fun unrecordedStepsAreUnknownNotZero() {
        assertEquals(ActivityTotal(5, null), summarize(listOf(record(0, 5))).today)
        assertEquals(ActivityTotal(5, 0), summarize(listOf(record(0, 5, steps = 0))).today)
    }

    @Test
    fun daysAreOldestFirstAndUnrecordedOnesAreNull() {
        val days = summarize(listOf(record(0, 10), record(0, 5), record(6, 20), record(7, 99)))
            .minutesPerDay
        assertEquals(listOf(20, null, null, null, null, null, 15), days.map { it.minutes })
        assertEquals(today.minusDays(6), days.first().date)
        assertEquals(today, days.last().date)
    }
}
