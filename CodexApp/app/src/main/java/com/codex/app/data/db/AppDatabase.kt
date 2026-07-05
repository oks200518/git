package com.codex.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.codex.app.data.db.entities.FocusSession
import com.codex.app.data.db.entities.Todo
import com.codex.app.data.db.entities.UserStats

@Database(
    entities = [Todo::class, FocusSession::class, UserStats::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun todoDao(): TodoDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun userStatsDao(): UserStatsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "codex_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
