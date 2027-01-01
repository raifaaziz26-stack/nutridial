package com.example.nutridial.domain.usecase

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

sealed interface ParsedInput<out T> {
    data object Empty : ParsedInput<Nothing>
    data object Invalid : ParsedInput<Nothing>
    data class Valid<T>(val value: T) : ParsedInput<T>
}

/**
 * Parses a limit in whole milligrams. Separators are rejected on purpose: "1.500" could mean
 * 1500 or 1.5, and guessing wrong would change a clinical limit.
 */
class ParseNutritionLimit {
    operator fun invoke(input: String): ParsedInput<Double> {
        val text = input.trim()
        if (text.isEmpty()) return ParsedInput.Empty
        if (text.length > MAX_DIGITS || text.any { it !in '0'..'9' }) return ParsedInput.Invalid
        val amount = text.toInt()
        return if (amount > 0) ParsedInput.Valid(amount.toDouble()) else ParsedInput.Invalid
    }

    private companion object {
        const val MAX_DIGITS = 6
    }
}

/** Parses the DD/MM/YYYY date of the clinician's guidance, which cannot be in the future. */
class ParseGuidanceDate(private val today: () -> LocalDate = LocalDate::now) {
    operator fun invoke(input: String): ParsedInput<LocalDate> {
        val text = input.trim()
        if (text.isEmpty()) return ParsedInput.Empty
        val date = try {
            LocalDate.parse(text, FORMAT)
        } catch (_: DateTimeParseException) {
            return ParsedInput.Invalid
        }
        return if (date.isAfter(today())) ParsedInput.Invalid else ParsedInput.Valid(date)
    }

    companion object {
        val FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)
    }
}
