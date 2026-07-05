package com.codex.app.data.db

import androidx.room.*
import com.codex.app.data.db.entities.UserStats
import kotlinx.coroutines.flow.Flow

@Dao
interface UserStatsDao {

    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun getStats(): Flow<UserStats?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(stats: UserStats)

    @Query("UPDATE user_stats SET totalFocusSeconds = totalFocusSeconds + :seconds WHERE id = 1")
    suspend fun addFocusSeconds(seconds: Int)

    @Query("UPDATE user_stats SET totalCompletedTodos = totalCompletedTodos + 1 WHERE id = 1")
    suspend fun incrementCompletedTodos()

    @Query("UPDATE user_stats SET currentStreak = :streak, lastActiveDate = :date WHERE id = 1")
    suspend fun updateStreak(streak: Int, date: String)
}
