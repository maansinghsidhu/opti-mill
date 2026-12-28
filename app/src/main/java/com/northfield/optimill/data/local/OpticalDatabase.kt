package com.northfield.optimill.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface OpticalDao {
    @Query("SELECT * FROM optical_profiles ORDER BY updatedAtMillis DESC")
    fun observeProfiles(): Flow<List<OpticalProfileEntity>>

    @Query("SELECT * FROM optical_profiles ORDER BY updatedAtMillis DESC")
    suspend fun getAllProfiles(): List<OpticalProfileEntity>

    @Query("SELECT * FROM optical_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: Long): OpticalProfileEntity?

    @Upsert
    suspend fun upsertProfile(profile: OpticalProfileEntity): Long

    @Query("DELETE FROM optical_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Long)

    @Query("SELECT * FROM measurement_history ORDER BY recordedAtMillis DESC LIMIT 50")
    fun observeHistory(): Flow<List<MeasurementHistoryEntity>>

    @Upsert
    suspend fun upsertHistory(entry: MeasurementHistoryEntity): Long

    @Query("DELETE FROM measurement_history WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)
}

@Database(
    entities = [OpticalProfileEntity::class, MeasurementHistoryEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class OpticalDatabase : RoomDatabase() {
    abstract fun opticalDao(): OpticalDao
}
