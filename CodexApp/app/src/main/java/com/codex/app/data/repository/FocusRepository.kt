package com.codex.app.data.repository

import com.codex.app.data.db.FocusSessionDao
import com.codex.app.data.db.entities.FocusSession
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FocusRepository(private val focusSessionDao: FocusSessionDao) {

    val allSessions: Flow<List<FocusSession>> = focusSessionDao.getAllSessions()

    fun getTodaySessions(): Flow<List<FocusSession>> {
        val today = getTodayDateString()
        return focusSessionDao.getSessionsByDate(today)
    }

    fun getTodayTotalDuration(): Flow<Int> {
        val today = getTodayDateString()
        return focusSessionDao.getTotalDurationByDate(today)
    }

    suspend fun getTotalDuration(): Long {
        return focusSessionDao.getTotalDuration()
    }

    suspend fun getTotalActiveDays(): Int {
        return focusSessionDao.getTotalActiveDays()
    }

    suspend fun saveSession(taskName: String, durationSeconds: Int) {
        val today = getTodayDateString()
        focusSessionDao.insert(
            FocusSession(
                taskName = taskName,
                durationSeconds = durationSeconds,
                date = today
            )
        )
    }

    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
}
