package com.example.ui.state

import com.example.data.local.TaskEntity
import com.example.data.local.TaskPriority
import com.example.data.preferences.UserPreferences

enum class TaskSectionTab(val label: String) {
    ALL("All"),
    TODAY("Today"),
    UPCOMING("Upcoming")
}

data class TaskStats(
    val totalCount: Int = 0,
    val completedCount: Int = 0,
    val pendingCount: Int = 0,
    val todayCount: Int = 0,
    val todayCompletedCount: Int = 0,
    val overdueCount: Int = 0,
    val upcomingCount: Int = 0
) {
    val completionProgress: Float
        get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()

    val completionPercent: Int
        get() = (completionProgress * 100f).toInt().coerceIn(0, 100)
}

data class TaskEditorState(
    val isOpen: Boolean = false,
    val editingTaskId: Long? = null,
    val title: String = "",
    val description: String = "",
    val dueDateMillis: Long? = null,
    val dueTimeMinutes: Int? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val category: String = "Personal",
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val titleError: String? = null
) {
    val isEditing: Boolean get() = editingTaskId != null
}

data class TodoUiState(
    val isLoading: Boolean = true,
    val allTasks: List<TaskEntity> = emptyList(),
    val filteredMyTasks: List<TaskEntity> = emptyList(),
    val completedTasks: List<TaskEntity> = emptyList(),
    val todayTasksPreview: List<TaskEntity> = emptyList(),
    val upcomingTasksPreview: List<TaskEntity> = emptyList(),
    val availableCategories: List<String> = emptyList(),
    val stats: TaskStats = TaskStats(),
    val activeSectionTab: TaskSectionTab = TaskSectionTab.ALL,
    val myTasksSearchQuery: String = "",
    val completedSearchQuery: String = "",
    val selectedPriorityFilter: TaskPriority? = null,
    val selectedCategoryFilter: String? = null,
    val preferences: UserPreferences = UserPreferences(),
    val editorState: TaskEditorState = TaskEditorState(),
    val pendingDeleteTask: TaskEntity? = null,
    val detailTask: TaskEntity? = null
)

sealed interface TodoUiEvent {
    data class ShowMessage(
        val message: String,
        val actionLabel: String? = null,
        val undoAction: UndoAction? = null
    ) : TodoUiEvent
}

sealed interface UndoAction {
    data class RestoreDeletedTask(val task: TaskEntity) : UndoAction
    data class RevertCompletion(val taskId: Long, val previousCompleted: Boolean) : UndoAction
}
