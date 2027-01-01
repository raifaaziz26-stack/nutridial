package com.example.nutridial.domain

import com.example.nutridial.domain.usecase.ParseGuidanceDate
import com.example.nutridial.domain.usecase.ParseNutritionLimit
import com.example.nutridial.domain.usecase.ParsedInput
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileInputTest {
    private val parseLimit = ParseNutritionLimit()
    private val parseDate = ParseGuidanceDate { LocalDate.of(2027, 1, 1) }

    @Test
    fun blankInputIsEmptyNotZero() {
        assertEquals(ParsedInput.Empty, parseLimit("  "))
        assertEquals(ParsedInput.Empty, parseDate(""))
    }

    @Test
    fun wholeMilligramsAreValid() {
        assertEquals(ParsedInput.Valid(1500.0), parseLimit(" 1500 "))
    }

    @Test
    fun ambiguousOrNonPositiveLimitsAreInvalid() {
        listOf("1.500", "1,5", "0", "-5", "abc", "1500 mg", "1234567").forEach {
            assertEquals(it, ParsedInput.Invalid, parseLimit(it))
        }
    }

    @Test
    fun realPastOrPresentDatesAreValid() {
        assertEquals(ParsedInput.Valid(LocalDate.of(2026, 12, 31)), parseDate("31/12/2026"))
        assertEquals(ParsedInput.Valid(LocalDate.of(2027, 1, 1)), parseDate("01/01/2027"))
    }

    @Test
    fun impossibleFutureOrMisformattedDatesAreInvalid() {
        listOf("31/02/2026", "02/01/2027", "2026-12-31", "1/1/2026").forEach {
            assertEquals(it, ParsedInput.Invalid, parseDate(it))
        }
    }
}
