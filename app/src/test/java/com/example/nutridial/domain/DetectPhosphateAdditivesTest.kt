package com.example.nutridial.domain

import com.example.nutridial.domain.usecase.DetectPhosphateAdditives
import org.junit.Assert.assertEquals
import org.junit.Test

class DetectPhosphateAdditivesTest {
    private val detect = DetectPhosphateAdditives()

    private fun detectIn(vararg texts: String) = detect(texts.toList())

    @Test
    fun findsNamesInEnglishAndIndonesian() {
        assertEquals(listOf("Disodium Phosphate"), detectIn("Flour, Disodium Phosphate, salt."))
        assertEquals(listOf("phosphoric acid"), detectIn("Water; phosphoric acid"))
        assertEquals(listOf("natrium tripolifosfat"), detectIn("Ikan, natrium tripolifosfat"))
        assertEquals(listOf("nabati dan fosfat"), detectIn("penstabil (nabati dan fosfat)"))
    }

    @Test
    fun findsAdditiveCodes() {
        assertEquals(listOf("452(i)"), detectIn("stabilizer (452(i), 412), antioxidant (319)"))
        assertEquals(
            listOf("E450", "E 451", "INS 339(ii)", "E341iii", "E450a", "1442"),
            detectIn("E450, E 451, INS 339(ii), E341iii, E450a, pati termodifikasi 1442")
        )
        assertEquals(listOf("450", "451"), detectIn("pengembang 450,451"))
    }

    @Test
    fun ignoresQuantitiesAndOtherCodes() {
        listOf(
            "Kalium 450 mg, energi 341 kkal, isi 452g, 340 ml", "1.450", "450.5", "14500", "E4500",
            "E500, 621, 412, E322", "Tanpa bahan lain", ""
        ).forEach { assertEquals(it, emptyList<String>(), detectIn(it)) }
    }

    @Test
    fun ignoresPhosphatidesAndRepeats() {
        assertEquals(emptyList<String>(), detectIn("lesitin (fosfatida), ammonium phosphatides"))
        assertEquals(listOf("E452"), detectIn("E452", "salt, e452"))
    }
}
