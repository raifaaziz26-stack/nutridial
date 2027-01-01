package com.example.nutridial.data.local

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Upsert
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

@Dao
interface ScanDao {
    @Transaction
    @Query("SELECT * FROM scans WHERE accountId = :accountId ORDER BY id DESC")
    fun observeAll(accountId: Long): Flow<List<ScanWithNutrients>>

    @Insert
    suspend fun insert(scan: ScanEntity): Long

    /** The stored nutrients go with it. */
    @Query("DELETE FROM scans WHERE id = :id AND accountId = :accountId")
    suspend fun delete(id: Long, accountId: Long)

    @Insert
    suspend fun insertNutrients(nutrients: List<ScanNutrientEntity>)

    @Transaction
    suspend fun insert(scan: ScanEntity, nutrients: (Long) -> List<ScanNutrientEntity>) {
        insertNutrients(nutrients(insert(scan)))
    }
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities WHERE accountId = :accountId ORDER BY date DESC, id DESC")
    fun observeAll(accountId: Long): Flow<List<ActivityEntity>>

    @Insert
    suspend fun insert(activity: ActivityEntity)

    @Query("DELETE FROM activities WHERE id = :id AND accountId = :accountId")
    suspend fun delete(id: Long, accountId: Long)
}

@Dao
interface ActivityPlanDao {
    @Query("SELECT * FROM activity_plans WHERE accountId = :accountId ORDER BY id")
    fun observeAll(accountId: Long): Flow<List<ActivityPlanEntity>>

    @Insert
    suspend fun insert(plan: ActivityPlanEntity)

    @Query("DELETE FROM activity_plans WHERE id = :id AND accountId = :accountId")
    suspend fun delete(id: Long, accountId: Long)
}

@Dao
interface ProfileDao {
    @Transaction
    @Query("SELECT * FROM profile WHERE id = :accountId")
    fun observe(accountId: Long): Flow<ProfileWithLimits?>

    @Upsert
    suspend fun upsert(profile: ProfileEntity)

    @Query("DELETE FROM profile_limits WHERE profileId = :accountId")
    suspend fun deleteLimits(accountId: Long)

    @Insert
    suspend fun insertLimits(limits: List<ProfileLimitEntity>)

    @Transaction
    suspend fun replace(profile: ProfileEntity, limits: List<ProfileLimitEntity>) {
        upsert(profile)
        deleteLimits(profile.id)
        insertLimits(limits)
    }
}

class Converters {
    @TypeConverter
    fun dateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun epochDayToDate(day: Long?): LocalDate? = day?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun timeToMinuteOfDay(time: LocalTime?): Int? = time?.let { it.hour * 60 + it.minute }

    @TypeConverter
    fun minuteOfDayToTime(minute: Int?): LocalTime? = minute?.let { LocalTime.of(it / 60, it % 60) }

    /** Kept as local wall-clock time, which is how the user remembers it. */
    @TypeConverter
    fun dateTimeToText(dateTime: LocalDateTime): String = dateTime.toString()

    @TypeConverter
    fun textToDateTime(text: String): LocalDateTime = LocalDateTime.parse(text)

    @TypeConverter
    fun listToJson(list: List<String>): String = Json.encodeToString(list)

    @TypeConverter
    fun jsonToList(json: String): List<String> = Json.decodeFromString(json)
}

/** When an entity changes, raise the version and add a migration: this is users' only copy. */
@Database(
    entities = [
        AccountEntity::class,
        ScanEntity::class,
        ScanNutrientEntity::class,
        ActivityEntity::class,
        ActivityPlanEntity::class,
        ProfileEntity::class,
        ProfileLimitEntity::class
    ],
    version = 4,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4)
    ]
)
@TypeConverters(Converters::class)
abstract class NutriDialDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun scanDao(): ScanDao
    abstract fun activityDao(): ActivityDao
    abstract fun activityPlanDao(): ActivityPlanDao
    abstract fun profileDao(): ProfileDao

    companion object {
        fun open(context: Context, name: String = "nutridial.db"): NutriDialDatabase =
            Room.databaseBuilder(context, NutriDialDatabase::class.java, name).build()
    }
}
