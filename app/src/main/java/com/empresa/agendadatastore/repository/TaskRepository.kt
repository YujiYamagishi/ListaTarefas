package com.empresa.listatarefas.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.empresa.listatarefas.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "task_list_prefs"
)

class TaskRepository(private val context: Context) {

    companion object {
        private val TASKS_KEY = stringPreferencesKey("tasks")
    }

    suspend fun addTask(name: String, priority: String, date: String) {
        val currentTasks = getTasksOnce().toMutableList()

        currentTasks.add(
            Task(name = name, priority = priority, date = date)
        )

        saveTasks(currentTasks)
    }

    fun getTasks(): Flow<List<Task>> {
        return context.dataStore.data.map { preferences ->
            val tasksString = preferences[TASKS_KEY] ?: ""
            stringToTasks(tasksString)
        }
    }

    private suspend fun getTasksOnce(): List<Task> {
        val preferences = context.dataStore.data.first()
        val taskString = preferences[TASKS_KEY] ?: ""

        return stringToTasks(taskString)
    }

    private suspend fun saveTasks(tasks: List<Task>) {
        val tasksString = tasksToString(tasks)
        context.dataStore.edit { preferences ->
            preferences[TASKS_KEY] = tasksString
        }
    }

    private fun tasksToString(tasks: List<Task>): String {
        return tasks.joinToString("|") { task ->
            "${task.name};${task.priority};${task.date}"
        }
    }

    private fun stringToTasks(data: String): List<Task> {
        if (data.isBlank()) {
            return emptyList()
        }
        return data.split("|").mapNotNull { item ->
            val parts = item.split(";")
            if (parts.size == 3) {
                Task(
                    name = parts[0],
                    priority = parts[1],
                    date = parts[2]
                )
            } else {
                null
            }
        }
    }
}
