package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskPriority(val label: String, val sortWeight: Int) {
    HIGH("High", 3),
    MEDIUM("Medium", 2),
    LOW("Low", 1);

    companion object {
        fun fromName(name: String): TaskPriority {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: MEDIUM
        }
    }
}

object TaskCategories {
    val defaults = listOf(
        "Personal",
        "Work",
        "Shopping",
        "Health",
        "Study",
        "Finance",
        "Home"
    )
}

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val dueDateMillis: Long? = null,
    val dueTimeMinutes: Int? = null,
    val priority: String = TaskPriority.MEDIUM.name,
    val category: String = "Personal",
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val taskPriority: TaskPriority
        get() = TaskPriority.fromName(priority)
}
