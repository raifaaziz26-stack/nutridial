package com.example.nutridial.data

import android.content.Context
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.nutridial.data.local.NutriDialDatabase
import com.example.nutridial.data.local.PasswordHasher
import com.example.nutridial.data.local.RoomAccountRepository
import com.example.nutridial.data.local.RoomActivityPlanRepository
import com.example.nutridial.data.local.RoomActivityRepository
import com.example.nutridial.data.local.RoomProfileRepository
import com.example.nutridial.data.local.RoomScanHistoryRepository
import com.example.nutridial.domain.model.ActivityLevel
import com.example.nutridial.domain.model.ActivityPlan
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
import java.time.LocalTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Uses a separate database file that is closed and reopened, as after an app restart. */
@RunWith(AndroidJUnit4::class)
class RoomRepositoriesTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var database: NutriDialDatabase

    @get:Rule
    val migrationHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(), NutriDialDatabase::class.java
    )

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
        RoomScanHistoryRepository(database.scanDao(), flowOf(1L)).run {
            save(first)
            save(second)
        }
        reopen()

        val stored = RoomScanHistoryRepository(database.scanDao(), flowOf(1L)).history.first()
        assertEquals(listOf(second, first), stored.map { it.copy(id = first.id) })
        assertEquals(2, stored.map { it.id }.toSet().size)
    }

    @Test
    fun savingTheProfileReplacesOldLimits() = runBlocking {
        RoomProfileRepository(database.profileDao(), flowOf(1L)).run {
            assertEquals(UserProfile(), profile.first())
            save(UserProfile("Ani", limits = limits))
            assertEquals(UserProfile("Ani", limits = limits), profile.first())
            save(UserProfile("Ani", limits = limits.takeLast(1)))
        }
        reopen()
        assertEquals(
            UserProfile("Ani", limits = limits.takeLast(1)),
            RoomProfileRepository(database.profileDao(), flowOf(1L)).profile.first()
        )
    }

    @Test
    fun activitiesAreSortedByDate() = runBlocking {
        val today = ActivityRecord(
            date = LocalDate.of(2027, 1, 2), activityType = "Jalan", durationMinutes = 10, steps = 0
        )
        val yesterday = today.copy(date = today.date.minusDays(1), steps = null, notes = "Pagi")
        RoomActivityRepository(database.activityDao(), flowOf(1L)).run {
            save(today)
            save(yesterday)
        }
        reopen()
        val stored = RoomActivityRepository(database.activityDao(), flowOf(1L)).records.first()
        assertEquals(listOf(today, yesterday), stored.map { it.copy(id = today.id) })
    }

    @Test
    fun accountsKeepTheirRecordsApart() = runBlocking {
        val accounts = RoomAccountRepository(database.accountDao(), PasswordHasher(1_000))
        val accountId = accounts.current.map { it?.id }
        val activities = RoomActivityRepository(database.activityDao(), accountId)
        val profiles = RoomProfileRepository(database.profileDao(), accountId)
        val plans = RoomActivityPlanRepository(database.activityPlanDao(), accountId)
        val plan = ActivityPlan(activityType = "Jalan", durationMinutes = 15, notes = "Pagi")
        val record = ActivityRecord(
            date = LocalDate.of(2027, 1, 2), activityType = "Jalan", durationMinutes = 10
        )

        assertTrue(accounts.register("Ani", "ani", "rahasia 1"))
        activities.save(record)
        plans.save(plan)
        val anisPlanId = plans.plans.first().single().id
        profiles.save(profiles.profile.first().copy(limits = limits))
        val anisRecordId = activities.records.first().single().id

        assertFalse(accounts.register("Lain", "ani", "rahasia 2"))
        assertTrue(accounts.register("Budi", "budi", "rahasia 2"))
        assertEquals(UserProfile("Budi"), profiles.profile.first())
        assertTrue(activities.records.first().isEmpty())
        activities.delete(anisRecordId)
        assertTrue(plans.plans.first().isEmpty())
        plans.delete(anisPlanId)
        profiles.save(UserProfile("Budi"))

        accounts.signOut()
        assertEquals(null, accounts.current.first())
        assertTrue(activities.records.first().isEmpty())

        assertFalse(accounts.signIn("ani", "rahasia 2"))
        assertTrue(accounts.signIn("ani", "rahasia 1"))
        reopen()
        val reopened = RoomAccountRepository(database.accountDao())
        assertEquals("ani", reopened.current.first()?.username)
        val reopenedId = reopened.current.map { it?.id }
        assertEquals(
            anisRecordId,
            RoomActivityRepository(database.activityDao(), reopenedId).records.first().single().id
        )
        assertEquals(
            listOf(plan.copy(id = anisPlanId)),
            RoomActivityPlanRepository(database.activityPlanDao(), reopenedId).plans.first()
        )
        assertEquals(
            UserProfile("Ani", limits = limits),
            RoomProfileRepository(database.profileDao(), reopenedId).profile.first()
        )
    }

    @Test
    fun firstAccountTakesOverRecordsFromVersion1() = runBlocking {
        database.close()
        context.deleteDatabase(NAME)
        migrationHelper.createDatabase(NAME, 1).use {
            it.execSQL("INSERT INTO activities (date, activityType, durationMinutes) VALUES (20000, 'Jalan', 15)")
            it.execSQL(
                "INSERT INTO scans (barcode, ingredientsTexts, phosphateKeywords, source, scannedAt) " +
                    "VALUES ('3017620422003', '[]', '[]', 'Open Food Facts', '2027-01-01T10:00')"
            )
            it.execSQL("INSERT INTO profile (id, name) VALUES (1, 'Lama')")
            it.execSQL(
                "INSERT INTO profile_limits (profileId, type, amount, unit, basis) " +
                    "VALUES (1, 'SODIUM', 500, 'MILLIGRAM', 'PER_SERVING')"
            )
        }
        database = NutriDialDatabase.open(context, NAME)

        val accounts = RoomAccountRepository(database.accountDao(), PasswordHasher(1_000))
        assertTrue(accounts.register("Ani", "ani", "rahasia 1"))
        val accountId = accounts.current.map { it?.id }
        val profile = RoomProfileRepository(database.profileDao(), accountId).profile.first()
        assertEquals("Ani", profile.name)
        assertEquals(500.0, profile.limits.single().amount, 0.0)
        assertEquals(1, RoomScanHistoryRepository(database.scanDao(), accountId).history.first().size)
        assertEquals(
            15,
            RoomActivityRepository(database.activityDao(), accountId)
                .records.first().single().durationMinutes
        )
    }

    @Test
    fun version3KeepsTheProfileAndStoresTheNewAnswers() = runBlocking {
        database.close()
        context.deleteDatabase(NAME)
        migrationHelper.createDatabase(NAME, 3).use {
            it.execSQL("INSERT INTO profile (id, name, isOnDialysis) VALUES (1, 'Ani', 1)")
            it.execSQL("INSERT INTO activity_plans (accountId, activityType) VALUES (1, 'Senam')")
        }
        database = NutriDialDatabase.open(context, NAME)

        val accountId = flowOf(1L)
        assertEquals(
            "Senam",
            RoomActivityPlanRepository(database.activityPlanDao(), accountId)
                .plans.first().single().activityType
        )
        val profiles = RoomProfileRepository(database.profileDao(), accountId)
        val old = UserProfile("Ani", isOnDialysis = true)
        assertEquals(old, profiles.profile.first())
        val new = old.copy(
            activityLevel = ActivityLevel.RARELY,
            hasActivityRestriction = false,
            reminderTime = LocalTime.of(23, 59)
        )
        profiles.save(new)
        assertEquals(new, profiles.profile.first())
    }

    @Test
    fun version2KeepsItsRecordsAndCanStorePlans() = runBlocking {
        database.close()
        context.deleteDatabase(NAME)
        migrationHelper.createDatabase(NAME, 2).use {
            it.execSQL(
                "INSERT INTO activities (accountId, date, activityType, durationMinutes) " +
                    "VALUES (2, 20000, 'Jalan', 15)"
            )
        }
        database = NutriDialDatabase.open(context, NAME)

        val accountId = flowOf(2L)
        assertEquals(
            15,
            RoomActivityRepository(database.activityDao(), accountId)
                .records.first().single().durationMinutes
        )
        val plans = RoomActivityPlanRepository(database.activityPlanDao(), accountId)
        assertTrue(plans.plans.first().isEmpty())
        plans.save(ActivityPlan(activityType = "Senam"))
        assertEquals("Senam", plans.plans.first().single().activityType)
    }

    private companion object {
        const val NAME = "room-test.db"
    }
}
