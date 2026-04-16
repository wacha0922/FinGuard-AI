package com.example.finguardai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.finguardai.data.model.ScamNotification
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for scam notification persistence operations.
 */
@Dao
interface ScamNotificationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: ScamNotification): Long

    @Query("SELECT * FROM scam_notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<ScamNotification>>

    @Query("SELECT * FROM scam_notifications ORDER BY timestamp DESC LIMIT 1")
    fun getLatestNotification(): Flow<ScamNotification?>

    @Query("DELETE FROM scam_notifications")
    suspend fun clearAll()

    @Query("DELETE FROM scam_notifications WHERE id = :id")
    suspend fun deleteById(id: Long)
}
