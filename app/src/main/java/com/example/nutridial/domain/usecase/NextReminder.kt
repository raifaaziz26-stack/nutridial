package com.example.nutridial.domain.usecase

import java.time.LocalTime
import java.time.ZonedDateTime

/** The first moment strictly after [now] at which the clock shows [time]. */
fun nextReminder(time: LocalTime, now: ZonedDateTime): ZonedDateTime {
    val today = now.with(time)
    return if (today.isAfter(now)) today else now.plusDays(1).with(time)
}
