package com.ajkeramolnama.app.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "daily_amal")
data class DailyAmalEntity(
    @PrimaryKey val dateKey: String, // YYYY-MM-DD
    val fajr: Boolean = false,
    val dhuhr: Boolean = false,
    val asr: Boolean = false,
    val maghrib: Boolean = false,
    val isha: Boolean = false,
    val tahajjud: Boolean = false,
    val quranPages: Int = 0,
    val tasbihCount: Int = 0,
    val fasting: Boolean = false,
    val naflPrayers: Int = 0,
    val morningEveningDhikr: Boolean = false,
    val charityOrKindness: Boolean = false,
    val parentsRespect: Boolean = false,
    val istighfar100: Boolean = false,
    val durood100: Boolean = false
) {
    val completedFardCount: Int
        get() = listOf(fajr, dhuhr, asr, maghrib, isha).count { it }

    val prayerPercentage: Int
        get() = (completedFardCount * 100) / 5

    val overallAmalPercentage: Int
        get() {
            var score = completedFardCount * 12 // up to 60%
            if (tahajjud) score += 8
            if (quranPages > 0) score += 8
            if (tasbihCount >= 33) score += 8
            if (morningEveningDhikr) score += 4
            if (charityOrKindness) score += 4
            if (parentsRespect) score += 4
            if (istighfar100 || durood100) score += 4
            return score.coerceIn(0, 100)
        }
}

@Entity(tableName = "quran_cache")
data class QuranCacheEntity(
    @PrimaryKey val cacheKey: String,
    val jsonPayload: String,
    val updatedAt: Long
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val type: String, // "AYAH" or "DUA"
    val title: String,
    val subtitle: String,
    val arabicText: String,
    val bengaliText: String,
    val surahNumber: Int = 0,
    val ayahNumber: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_history")
data class TasbihHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val dhikrArabic: String,
    val count: Int,
    val target: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val titleBn: String,
    val titleEn: String,
    val messageBn: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean,
    val category: String // DUROOD, ISTIGHFAR, DAILY, CUSTOM
)

@Entity(tableName = "ramadan_fasts")
data class RamadanFastEntity(
    @PrimaryKey val id: String, // "${hijriYear}_${ramadanDay}"
    val hijriYear: Int,
    val ramadanDay: Int,
    val gregorianIso: String,
    val status: String // "COMPLETED", "MISSED", "NONE"
)

@Dao
interface DailyAmalDao {
    @Query("SELECT * FROM daily_amal WHERE dateKey = :dateKey LIMIT 1")
    fun observeDay(dateKey: String): Flow<DailyAmalEntity?>

    @Query("SELECT * FROM daily_amal WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDay(dateKey: String): DailyAmalEntity?

    @Query("SELECT * FROM daily_amal ORDER BY dateKey DESC LIMIT 31")
    fun observeRecentDays(): Flow<List<DailyAmalEntity>>

    @Query("SELECT * FROM daily_amal ORDER BY dateKey DESC")
    suspend fun getAllDays(): List<DailyAmalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyAmalEntity)
}

@Dao
interface QuranCacheDao {
    @Query("SELECT * FROM quran_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun getCache(key: String): QuranCacheEntity?

    @Query("SELECT cacheKey FROM quran_cache WHERE cacheKey LIKE 'surah_v2_%'")
    fun observeCachedSurahKeys(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCache(entity: QuranCacheEntity)
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface TasbihHistoryDao {
    @Query("SELECT * FROM tasbih_history ORDER BY timestamp DESC LIMIT 50")
    fun observeHistory(): Flow<List<TasbihHistoryEntity>>

    @Query("SELECT COALESCE(SUM(count), 0) FROM tasbih_history WHERE dateKey = :dateKey")
    fun observeDailyTotal(dateKey: String): Flow<Int>

    @Insert
    suspend fun insert(entry: TasbihHistoryEntity)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface RamadanFastDao {
    @Query("SELECT * FROM ramadan_fasts WHERE hijriYear = :hijriYear ORDER BY ramadanDay ASC")
    fun observeYear(hijriYear: Int): Flow<List<RamadanFastEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RamadanFastEntity)
}

@Database(
    entities = [
        DailyAmalEntity::class,
        QuranCacheEntity::class,
        BookmarkEntity::class,
        TasbihHistoryEntity::class,
        ReminderEntity::class,
        RamadanFastEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dailyAmalDao(): DailyAmalDao
    abstract fun quranCacheDao(): QuranCacheDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun tasbihHistoryDao(): TasbihHistoryDao
    abstract fun reminderDao(): ReminderDao
    abstract fun ramadanFastDao(): RamadanFastDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ramadan_fasts` (" +
                        "`id` TEXT NOT NULL, " +
                        "`hijriYear` INTEGER NOT NULL, " +
                        "`ramadanDay` INTEGER NOT NULL, " +
                        "`gregorianIso` TEXT NOT NULL, " +
                        "`status` TEXT NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ajker_amol_nama.db"
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
