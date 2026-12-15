package com.example.data.local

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

@Entity(tableName = "saved_cities")
data class SavedCityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean = false,
    val isWidgetPrimary: Boolean = false,
    val isSaved: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "cached_weather")
data class CachedWeatherEntity(
    @PrimaryKey val cityId: Long,
    val snapshotJson: String,
    val updatedAtMillis: Long
)

@Dao
interface WeatherDao {
    @Query("SELECT * FROM saved_cities ORDER BY isCurrentLocation DESC, isWidgetPrimary DESC, sortOrder ASC, id ASC")
    fun observeSavedCities(): Flow<List<SavedCityEntity>>

    @Query("SELECT * FROM saved_cities ORDER BY isCurrentLocation DESC, isWidgetPrimary DESC, sortOrder ASC, id ASC")
    suspend fun getAllCities(): List<SavedCityEntity>

    @Query("SELECT * FROM saved_cities WHERE id = :id LIMIT 1")
    suspend fun getCityById(id: Long): SavedCityEntity?

    @Query("SELECT * FROM saved_cities WHERE isWidgetPrimary = 1 LIMIT 1")
    suspend fun getWidgetPrimaryCity(): SavedCityEntity?

    @Query("SELECT * FROM saved_cities WHERE isCurrentLocation = 1 LIMIT 1")
    suspend fun getCurrentLocationCity(): SavedCityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCity(city: SavedCityEntity): Long

    @Query("UPDATE saved_cities SET isWidgetPrimary = 0")
    suspend fun clearWidgetPrimary()

    @Query("UPDATE saved_cities SET isWidgetPrimary = 1 WHERE id = :cityId")
    suspend fun markWidgetPrimary(cityId: Long)

    @Query("UPDATE saved_cities SET isSaved = :saved WHERE id = :cityId")
    suspend fun setCitySaved(cityId: Long, saved: Boolean)

    @Query("DELETE FROM saved_cities WHERE id = :cityId")
    suspend fun deleteCity(cityId: Long)

    @Query("SELECT * FROM cached_weather")
    fun observeAllCachedWeather(): Flow<List<CachedWeatherEntity>>

    @Query("SELECT * FROM cached_weather WHERE cityId = :cityId LIMIT 1")
    suspend fun getCachedWeather(cityId: Long): CachedWeatherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedWeather(cached: CachedWeatherEntity)

    @Query("DELETE FROM cached_weather WHERE cityId = :cityId")
    suspend fun deleteCachedWeather(cityId: Long)
}

@Database(
    entities = [SavedCityEntity::class, CachedWeatherEntity::class],
    version = 2,
    exportSchema = false
)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao

    companion object {
        @Volatile
        private var INSTANCE: WeatherDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_cities ADD COLUMN isSaved INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): WeatherDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WeatherDatabase::class.java,
                    "aether_weather_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
