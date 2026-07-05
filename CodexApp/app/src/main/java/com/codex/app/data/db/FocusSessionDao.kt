package com.codex.app.data.db

import androidx.room.*
import com.codex.app.data.db.entities.FocusSession
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {

    @Query("SELECT * FROM focus_sessions ORDER BY createdAt DESC")
    fun getAllSessions(): Flow<List<FocusSession>>

    @Query("SELECT * FROM focus_sessions WHERE date = :date")
    fun getSessionsByDate(date: String): Flow<List<FocusSession>>

    @Query("SELECT COALESCE(SUM(durationSeconds), 0) FROM focus_sessions WHERE date = :date")
    fun getTotalDurationByDate(date: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(durationSeconds), 0) FROM focus_sessions")
    suspend fun getTotalDuration(): Long

    @Query("SELECT COUNT(DISTINCT date) FROM focus_sessions")
    suspend fun getTotalActiveDays(): Int

    @Insert
    suspend fun insert(session: FocusSession): Long

    @Delete
    suspend fun delete(session: FocusSession)
}
