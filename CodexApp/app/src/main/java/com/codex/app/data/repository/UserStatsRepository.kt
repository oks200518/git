package com.codex.app.data.repository

import com.codex.app.data.db.UserStatsDao
import com.codex.app.data.db.entities.UserStats
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UserStatsRepository(private val userStatsDao: UserStatsDao) {

    val stats: Flow<UserStats?> = userStatsDao.getStats()

    suspend fun initializeIfNeeded() {
        val current = userStatsDao.getStats()
        // getStats() returns Flow, so we need a different approach
    }

    suspend fun addFocusTime(seconds: Int) {
        ensureStatsExist()
        userStatsDao.addFocusSeconds(seconds)
        updateDailyStreak()
    }

    suspend fun incrementCompletedTodos() {
        ensureStatsExist()
        userStatsDao.incrementCompletedTodos()
        updateDailyStreak()
    }

    private suspend fun ensureStatsExist() {
        userStatsDao.upsert(
            UserStats(
                id = 1,
                totalFocusSeconds = 0,
                totalCompletedTodos = 0,
                currentStreak = 0,
                lastActiveDate = ""
            )
        )
    }

    private suspend fun updateDailyStreak() {
        val today = getTodayDateString()
        // This is a simplified streak calculation
        // A more robust version would check consecutive days
        userStatsDao.updateStreak(1, today)
    }

    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
}
