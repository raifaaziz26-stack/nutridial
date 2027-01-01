package com.example.nutridial.data

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.nutridial.data.local.NutriDialDatabase
import com.example.nutridial.data.local.RoomActivityRepository
import com.example.nutridial.data.local.RoomProfileRepository
import com.example.nutridial.data.local.RoomScanHistoryRepository
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.NutrientValue
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserNutritionLimit
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.domain.usecase.AnalyzeNutrition
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Uses a separate database file that is closed and reopened, as after an app restart. */
@RunWith(AndroidJUnit4::class)
class RoomRepositoriesTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var database: NutriDialDatabase

    @Before
    fun setUp() {
        context.deleteDatabase(NAME)
        database = NutriDialDatabase.open(context, NAME)
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(NAME)
    }

    private fun reopen() {
        database.close()
        database = NutriDialDatabase.open(context, NAME)
    }

    private val limits = listOf(
        UserNutritionLimit(
            NutrientType.POTASSIUM, 300.0, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING
        ),
        UserNutritionLimit(
            NutrientType.SODIUM, 500.0, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING,
            LocalDate.of(2026, 12, 31), "Dokter"
        )
    )

    @Test
    fun scansSurviveARestartUnchanged() = runBlocking {
        val nutrients = listOf(
            NutrientValue(NutrientType.POTASSIUM, null, null, NutrientBasis.UNKNOWN),
            NutrientValue(NutrientType.PHOSPHORUS, 0.0, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING),
            NutrientValue(NutrientType.SODIUM, 1000.0, NutrientUnit.MILLIGRAM, NutrientBasis.PER_100G)
        )
        val first = ScanHistory(
            barcode = "3017620422003",
            productName = "Produk, \"Uji\"",
            brand = null,
            servingSize = "85 g",
            ingredientsTexts = listOf("Garam, E452", "Salt\nE452"),
            phosphateKeywords = listOf("E452"),
            source = "Open Food Facts",
            scannedAt = LocalDateTime.of(2027, 1, 2, 9, 30, 15),
            analyses = AnalyzeNutrition()(nutrients, 85.0, limits)
        )
        val second = first.copy(productName = null, ingredientsTexts = emptyList())
        RoomScanHistoryRepository(database.scanDao()).run {
            save(first)
            save(second)
        }
        reopen()

        val stored = RoomScanHistoryRepository(database.scanDao()).history.first()
        assertEquals(listOf(second, first), stored.map { it.copy(id = first.id) })
        assertEquals(2, stored.map { it.id }.toSet().size)
    }

    @Test
    fun savingTheProfileReplacesOldLimits() = runBlocking {
        RoomProfileRepository(database.profileDao()).run {
            assertEquals(UserProfile(), profile.first())
            save(UserProfile("Ani", limits))
            assertEquals(UserProfile("Ani", limits), profile.first())
            save(UserProfile("Ani", limits.takeLast(1)))
        }
        reopen()
        assertEquals(
            UserProfile("Ani", limits.takeLast(1)),
            RoomProfileRepository(database.profileDao()).profile.first()
        )
    }

    @Test
    fun activitiesAreSortedByDate() = runBlocking {
        val today = ActivityRecord(
            date = LocalDate.of(2027, 1, 2), activityType = "Jalan", durationMinutes = 10, steps = 0
        )
        val yesterday = today.copy(date = today.date.minusDays(1), steps = null, notes = "Pagi")
        RoomActivityRepository(database.activityDao()).run {
            save(today)
            save(yesterday)
        }
        reopen()
        val stored = RoomActivityRepository(database.activityDao()).records.first()
        assertEquals(listOf(today, yesterday), stored.map { it.copy(id = today.id) })
    }

    private companion object {
        const val NAME = "room-test.db"
    }
}
