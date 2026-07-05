package com.codex.app

import android.app.Application
import com.codex.app.data.db.AppDatabase
import com.codex.app.data.repository.FocusRepository
import com.codex.app.data.repository.TodoRepository
import com.codex.app.data.repository.UserStatsRepository

class CodexApplication : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var todoRepository: TodoRepository
        private set

    lateinit var focusRepository: FocusRepository
        private set

    lateinit var userStatsRepository: UserStatsRepository
        private set

    override fun onCreate() {
        super.onCreate()

        database = AppDatabase.getInstance(this)

        todoRepository = TodoRepository(database.todoDao())
        focusRepository = FocusRepository(database.focusSessionDao())
        userStatsRepository = UserStatsRepository(database.userStatsDao())
    }
}
