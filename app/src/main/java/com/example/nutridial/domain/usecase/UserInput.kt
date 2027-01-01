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
 * Parses digits only. Separators are rejected on purpose: "1.500" could mean 1500 or 1.5, and
 * guessing wrong would change what the user meant.
 */
class ParseWholeNumber(private val range: IntRange) {
    operator fun invoke(input: String): ParsedInput<Int> {
        val text = input.trim()
        if (text.isEmpty()) return ParsedInput.Empty
        val number = text.takeIf { digits -> digits.all { it in '0'..'9' } }?.toIntOrNull()
        return if (number != null && number in range) {
            ParsedInput.Valid(number)
        } else {
            ParsedInput.Invalid
        }
    }
}

/** Parses a limit in whole milligrams. */
class ParseNutritionLimit {
    private val parseNumber = ParseWholeNumber(1..999_999)

    operator fun invoke(input: String): ParsedInput<Double> =
        when (val number = parseNumber(input)) {
            is ParsedInput.Valid -> ParsedInput.Valid(number.value.toDouble())
            ParsedInput.Empty -> ParsedInput.Empty
            ParsedInput.Invalid -> ParsedInput.Invalid
        }
}

/**
 * Parses kilograms with at most one decimal. Comma and point both work here: with a single digit
 * after it, a separator cannot be mistaken for a thousands separator.
 */
class ParseWeight {
    operator fun invoke(input: String): ParsedInput<Double> {
        val text = input.trim()
        if (text.isEmpty()) return ParsedInput.Empty
        val weight = text.takeIf(PATTERN::matches)?.replace(',', '.')?.toDouble()
        return if (weight != null && weight in 1.0..500.0) {
            ParsedInput.Valid(weight)
        } else {
            ParsedInput.Invalid
        }
    }

    private companion object {
        val PATTERN = Regex("[0-9]{1,3}([.,][0-9])?")
    }
}

/** Parses the DD/MM/YYYY date, which cannot be in the future. */
class ParsePastDate(private val today: () -> LocalDate = LocalDate::now) {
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
