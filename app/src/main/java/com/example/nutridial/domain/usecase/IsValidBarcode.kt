package com.example.nutridial.domain.usecase

/** Accepts EAN-8, UPC-A and EAN-13 codes whose check digit is right, to filter out misreads. */
class IsValidBarcode {
    operator fun invoke(barcode: String): Boolean {
        if (barcode.length !in LENGTHS || barcode.any { it !in '0'..'9' }) return false
        val digits = barcode.map { it - '0' }
        val sum = digits.dropLast(1).reversed()
            .mapIndexed { index, digit -> if (index % 2 == 0) digit * 3 else digit }
            .sum()
        return (10 - sum % 10) % 10 == digits.last()
    }

    private companion object {
        val LENGTHS = setOf(8, 12, 13)
    }
}
