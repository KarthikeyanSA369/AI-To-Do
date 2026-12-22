package com.example.data.repository

import com.example.data.local.TaskDao
import com.example.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()

    suspend fun getTaskById(taskId: Long): TaskEntity? = taskDao.getTaskById(taskId)

    suspend fun insertTask(task: TaskEntity): Long = taskDao.insertTask(task)

    suspend fun updateTask(task: TaskEntity) = taskDao.updateTask(
        task.copy(updatedAtMillis = System.currentTimeMillis())
    )

    suspend fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)

    suspend fun deleteTaskById(taskId: Long) = taskDao.deleteTaskById(taskId)

    suspend fun setTaskCompleted(taskId: Long, isCompleted: Boolean) {
        val now = System.currentTimeMillis()
        taskDao.setTaskCompleted(
            taskId = taskId,
            isCompleted = isCompleted,
            completedAtMillis = if (isCompleted) now else null,
            updatedAtMillis = now
        )
    }

    suspend fun deleteAllCompleted() = taskDao.deleteAllCompleted()

    suspend fun deleteAllTasks() = taskDao.deleteAllTasks()
}
