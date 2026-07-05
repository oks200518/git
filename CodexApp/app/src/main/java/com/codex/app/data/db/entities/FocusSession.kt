package com.codex.app.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val taskName: String = "",
    val durationSeconds: Int = 0,
    val date: String = "", // yyyy-MM-dd
    val createdAt: Long = System.currentTimeMillis()
)
