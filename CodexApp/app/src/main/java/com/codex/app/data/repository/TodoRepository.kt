package com.codex.app.data.repository

import com.codex.app.data.db.TodoDao
import com.codex.app.data.db.entities.Todo
import kotlinx.coroutines.flow.Flow

class TodoRepository(private val todoDao: TodoDao) {

    val allTodos: Flow<List<Todo>> = todoDao.getAllTodos()
    val activeTodos: Flow<List<Todo>> = todoDao.getActiveTodos()
    val completedTodos: Flow<List<Todo>> = todoDao.getCompletedTodos()
    val completedCount: Flow<Int> = todoDao.getCompletedCount()
    val activeCount: Flow<Int> = todoDao.getActiveCount()

    suspend fun addTodo(title: String): Long {
        return todoDao.insert(Todo(title = title))
    }

    suspend fun toggleTodo(id: Long, completed: Boolean) {
        val completedAt = if (completed) System.currentTimeMillis() else null
        todoDao.toggleComplete(id, completed, completedAt)
    }

    suspend fun updateTodo(todo: Todo) {
        todoDao.update(todo)
    }

    suspend fun deleteTodo(todo: Todo) {
        todoDao.delete(todo)
    }
}
