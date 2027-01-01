package com.example.nutridial.domain

import com.example.nutridial.domain.usecase.nextReminder
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class NextReminderTest {
    private val now = ZonedDateTime.of(2027, 1, 31, 8, 0, 30, 0, ZoneId.of("Asia/Jakarta"))

    @Test
    fun laterTodayStaysToday() {
        assertEquals("2027-01-31T08:01", next(LocalTime.of(8, 1)))
    }

    @Test
    fun aTimeThatHasPassedIsTomorrow() {
        assertEquals("2027-02-01T08:00", next(LocalTime.of(8, 0)))
        assertEquals("2027-02-01T00:00", next(LocalTime.MIDNIGHT))
    }

    private fun next(time: LocalTime) = nextReminder(time, now).toLocalDateTime().toString()
}
