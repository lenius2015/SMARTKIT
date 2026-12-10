package com.example.smartkit.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_history")
data class ActivityHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val toolName: String,
    val expression: String,
    val result: String,
    val timestamp: Long = System.currentTimeMillis()
)
