package com.codex.app.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey
    val id: Int = 1,
    val totalFocusSeconds: Long = 0,
    val totalCompletedTodos: Int = 0,
    val currentStreak: Int = 0,
    val lastActiveDate: String = "" // yyyy-MM-dd
)
