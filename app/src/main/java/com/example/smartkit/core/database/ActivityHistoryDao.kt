package com.example.smartkit.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityHistoryDao {
    @Query("SELECT * FROM activity_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<ActivityHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: ActivityHistoryEntity)

    @Query("DELETE FROM activity_history")
    suspend fun clearHistory()
}
