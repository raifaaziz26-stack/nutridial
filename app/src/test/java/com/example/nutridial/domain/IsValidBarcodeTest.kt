package com.example.nutridial.domain

import com.example.nutridial.domain.usecase.IsValidBarcode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IsValidBarcodeTest {
    private val isValid = IsValidBarcode()

    @Test
    fun acceptsCorrectCheckDigits() {
        listOf("3017620422003", "0089686010947", "089686010947", "96385074").forEach {
            assertTrue(it, isValid(it))
        }
    }

    @Test
    fun rejectsMisreadsAndOtherFormats() {
        listOf("3017620422004", "", "123", "30176204220A3", "https://x.id", "4006381333931 ")
            .forEach { assertFalse(it, isValid(it)) }
    }
}
