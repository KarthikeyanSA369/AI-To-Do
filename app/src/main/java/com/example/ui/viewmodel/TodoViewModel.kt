package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.TaskCategories
import com.example.data.local.TaskEntity
import com.example.data.local.TaskPriority
import com.example.data.preferences.TaskSortOption
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.TaskRepository
import com.example.ui.state.TaskEditorState
import com.example.ui.state.TaskSectionTab
import com.example.ui.state.TaskStats
import com.example.ui.state.TodoUiEvent
import com.example.ui.state.TodoUiState
import com.example.ui.state.UndoAction
import com.example.ui.theme.AppThemeMode
import com.example.util.DateUtils
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TodoViewModel(
    private val taskRepository: TaskRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val activeSectionTab = MutableStateFlow(TaskSectionTab.ALL)
    private val myTasksSearchQuery = MutableStateFlow("")
    private val completedSearchQuery = MutableStateFlow("")
    private val selectedPriorityFilter = MutableStateFlow<TaskPriority?>(null)
    private val selectedCategoryFilter = MutableStateFlow<String?>(null)
    private val editorState = MutableStateFlow(TaskEditorState())
    private val pendingDeleteTask = MutableStateFlow<TaskEntity?>(null)
    private val detailTaskId = MutableStateFlow<Long?>(null)

    private val _events = Channel<TodoUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private data class FilterInputs(
        val tab: TaskSectionTab,
        val myQuery: String,
        val completedQuery: String,
        val priority: TaskPriority?,
        val category: String?
    )

    private data class OverlayInputs(
        val editor: TaskEditorState,
        val pendingDelete: TaskEntity?,
        val detailId: Long?
    )

    private val filterFlow = combine(
        activeSectionTab,
        myTasksSearchQuery,
        completedSearchQuery,
        selectedPriorityFilter,
        selectedCategoryFilter
    ) { tab, myQ, compQ, priority, category ->
        FilterInputs(tab, myQ, compQ, priority, category)
    }

    private val overlayFlow = combine(
        editorState,
        pendingDeleteTask,
        detailTaskId
    ) { editor, pendingDelete, detailId ->
        OverlayInputs(editor, pendingDelete, detailId)
    }

    val uiState: StateFlow<TodoUiState> = combine(
        taskRepository.allTasks,
        preferencesRepository.preferencesFlow,
        filterFlow,
        overlayFlow
    ) { tasks, prefs, filters, overlays ->
        buildUiState(tasks, prefs, filters, overlays)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodoUiState(isLoading = true)
    )

    private fun buildUiState(
        tasks: List<TaskEntity>,
        prefs: UserPreferences,
        filters: FilterInputs,
        overlays: OverlayInputs
    ): TodoUiState {
        val totalCount = tasks.size
        val completedAll = tasks.filter { it.isCompleted }
        val pendingAll = tasks.filter { !it.isCompleted }

        val todayAll = tasks.filter { DateUtils.isToday(it.dueDateMillis) }
        val todayCompleted = todayAll.count { it.isCompleted }
        val overdueCount = pendingAll.count {
            DateUtils.isOverdue(it.dueDateMillis, it.dueTimeMinutes, it.isCompleted)
        }
        val upcomingPending = pendingAll.filter { DateUtils.isUpcoming(it.dueDateMillis) }

        val stats = TaskStats(
            totalCount = totalCount,
            completedCount = completedAll.size,
            pendingCount = pendingAll.size,
            todayCount = todayAll.size,
            todayCompletedCount = todayCompleted,
            overdueCount = overdueCount,
            upcomingCount = upcomingPending.size
        )

        val categories = (TaskCategories.defaults + tasks.map { it.category.trim() }.filter { it.isNotEmpty() })
            .distinct()

        // Filter My Tasks section (All / Today / Upcoming)
        val sectionTasks = when (filters.tab) {
            TaskSectionTab.ALL -> tasks
            TaskSectionTab.TODAY -> todayAll
            TaskSectionTab.UPCOMING -> tasks.filter { DateUtils.isUpcoming(it.dueDateMillis) }
        }

        val myQueryTrimmed = filters.myQuery.trim().lowercase()
        val filteredMyTasks = sectionTasks
            .filter { task ->
                val matchesSearch = myQueryTrimmed.isEmpty() ||
                    task.title.lowercase().contains(myQueryTrimmed) ||
                    task.description.lowercase().contains(myQueryTrimmed) ||
                    task.category.lowercase().contains(myQueryTrimmed)
                val matchesPriority = filters.priority == null || task.taskPriority == filters.priority
                val matchesCategory = filters.category == null ||
                    task.category.equals(filters.category, ignoreCase = true)
                matchesSearch && matchesPriority && matchesCategory
            }
            .sortTasks(prefs.sortOption)

        val compQueryTrimmed = filters.completedQuery.trim().lowercase()
        val completedFiltered = completedAll
            .filter { task ->
                compQueryTrimmed.isEmpty() ||
                    task.title.lowercase().contains(compQueryTrimmed) ||
                    task.description.lowercase().contains(compQueryTrimmed) ||
                    task.category.lowercase().contains(compQueryTrimmed)
            }
            .sortedByDescending { it.completedAtMillis ?: it.updatedAtMillis }

        val todayPreview = pendingAll
            .filter { DateUtils.isToday(it.dueDateMillis) || DateUtils.isOverdue(it.dueDateMillis, it.dueTimeMinutes, false) }
            .sortTasks(TaskSortOption.DUE_DATE)
            .take(4)

        val upcomingPreview = upcomingPending
            .sortTasks(TaskSortOption.DUE_DATE)
            .take(3)

        return TodoUiState(
            isLoading = false,
            allTasks = tasks,
            filteredMyTasks = filteredMyTasks,
            completedTasks = completedFiltered,
            todayTasksPreview = todayPreview,
            upcomingTasksPreview = upcomingPreview,
            availableCategories = categories,
            stats = stats,
            activeSectionTab = filters.tab,
            myTasksSearchQuery = filters.myQuery,
            completedSearchQuery = filters.completedQuery,
            selectedPriorityFilter = filters.priority,
            selectedCategoryFilter = filters.category,
            preferences = prefs,
            editorState = overlays.editor,
            pendingDeleteTask = overlays.pendingDelete,
            detailTask = overlays.detailId?.let { id -> tasks.firstOrNull { it.id == id } }
        )
    }

    private fun List<TaskEntity>.sortTasks(option: TaskSortOption): List<TaskEntity> {
        return when (option) {
            TaskSortOption.DUE_DATE -> sortedWith(
                compareBy<TaskEntity> { it.isCompleted }
                    .thenBy { it.dueDateMillis == null }
                    .thenBy { it.dueDateMillis ?: Long.MAX_VALUE }
                    .thenBy { it.dueTimeMinutes ?: Int.MAX_VALUE }
                    .thenByDescending { it.taskPriority.sortWeight }
                    .thenByDescending { it.createdAtMillis }
            )
            TaskSortOption.PRIORITY -> sortedWith(
                compareBy<TaskEntity> { it.isCompleted }
                    .thenByDescending { it.taskPriority.sortWeight }
                    .thenBy { it.dueDateMillis == null }
                    .thenBy { it.dueDateMillis ?: Long.MAX_VALUE }
                    .thenByDescending { it.createdAtMillis }
            )
            TaskSortOption.NEWEST -> sortedWith(
                compareBy<TaskEntity> { it.isCompleted }
                    .thenByDescending { it.createdAtMillis }
            )
            TaskSortOption.TITLE -> sortedWith(
                compareBy<TaskEntity> { it.isCompleted }
                    .thenBy { it.title.lowercase() }
            )
        }
    }

    // Navigation & Filtering
    fun selectSectionTab(tab: TaskSectionTab) {
        activeSectionTab.value = tab
    }

    fun updateMyTasksSearch(query: String) {
        myTasksSearchQuery.value = query
    }

    fun updateCompletedSearch(query: String) {
        completedSearchQuery.value = query
    }

    fun selectPriorityFilter(priority: TaskPriority?) {
        selectedPriorityFilter.value = if (selectedPriorityFilter.value == priority) null else priority
    }

    fun selectCategoryFilter(category: String?) {
        selectedCategoryFilter.value = if (selectedCategoryFilter.value == category) null else category
    }

    fun clearAllFilters() {
        myTasksSearchQuery.value = ""
        selectedPriorityFilter.value = null
        selectedCategoryFilter.value = null
    }

    // Detail Sheet
    fun openTaskDetail(task: TaskEntity) {
        detailTaskId.value = task.id
    }

    fun closeTaskDetail() {
        detailTaskId.value = null
    }

    // Editor Actions
    fun openNewTaskEditor(defaultToday: Boolean = false) {
        val defaultPriority = uiState.value.preferences.defaultPriority
        editorState.value = TaskEditorState(
            isOpen = true,
            dueDateMillis = if (defaultToday) DateUtils.startOfDayMillis() else null,
            priority = defaultPriority,
            category = "Personal"
        )
    }

    fun openEditTaskEditor(task: TaskEntity) {
        detailTaskId.value = null
        editorState.value = TaskEditorState(
            isOpen = true,
            editingTaskId = task.id,
            title = task.title,
            description = task.description,
            dueDateMillis = task.dueDateMillis,
            dueTimeMinutes = task.dueTimeMinutes,
            priority = task.taskPriority,
            category = task.category,
            isCompleted = task.isCompleted,
            createdAtMillis = task.createdAtMillis,
            titleError = null
        )
    }

    fun closeEditor() {
        editorState.value = TaskEditorState(isOpen = false)
    }

    fun updateEditorTitle(title: String) {
        editorState.update {
            it.copy(
                title = title,
                titleError = when {
                    title.length > 120 -> "Title must be 120 characters or fewer."
                    else -> null
                }
            )
        }
    }

    fun updateEditorDescription(description: String) {
        if (description.length <= 1000) {
            editorState.update { it.copy(description = description) }
        }
    }

    fun updateEditorDueDate(dueDateMillis: Long?) {
        editorState.update {
            it.copy(
                dueDateMillis = dueDateMillis,
                dueTimeMinutes = if (dueDateMillis == null) null else it.dueTimeMinutes
            )
        }
    }

    fun updateEditorDueTime(dueTimeMinutes: Int?) {
        editorState.update {
            val targetDate = if (dueTimeMinutes != null && it.dueDateMillis == null) {
                DateUtils.startOfDayMillis()
            } else {
                it.dueDateMillis
            }
            it.copy(dueDateMillis = targetDate, dueTimeMinutes = dueTimeMinutes)
        }
    }

    fun updateEditorPriority(priority: TaskPriority) {
        editorState.update { it.copy(priority = priority) }
    }

    fun updateEditorCategory(category: String) {
        editorState.update { it.copy(category = category.take(30)) }
    }

    fun saveEditorTask() {
        val current = editorState.value
        val trimmedTitle = current.title.trim()
        if (trimmedTitle.isEmpty()) {
            editorState.update { it.copy(titleError = "Please enter a task title.") }
            return
        }
        if (trimmedTitle.length > 120) {
            editorState.update { it.copy(titleError = "Title must be 120 characters or fewer.") }
            return
        }

        val cleanCategory = current.category.trim().ifEmpty { "Personal" }
        val now = System.currentTimeMillis()

        viewModelScope.launch {
            if (current.editingTaskId != null) {
                val updatedTask = TaskEntity(
                    id = current.editingTaskId,
                    title = trimmedTitle,
                    description = current.description.trim(),
                    dueDateMillis = current.dueDateMillis,
                    dueTimeMinutes = current.dueTimeMinutes,
                    priority = current.priority.name,
                    category = cleanCategory,
                    isCompleted = current.isCompleted,
                    completedAtMillis = if (current.isCompleted) now else null,
                    createdAtMillis = current.createdAtMillis,
                    updatedAtMillis = now
                )
                taskRepository.updateTask(updatedTask)
                _events.send(TodoUiEvent.ShowMessage("Task updated"))
            } else {
                val newTask = TaskEntity(
                    title = trimmedTitle,
                    description = current.description.trim(),
                    dueDateMillis = current.dueDateMillis,
                    dueTimeMinutes = current.dueTimeMinutes,
                    priority = current.priority.name,
                    category = cleanCategory,
                    isCompleted = false,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
                taskRepository.insertTask(newTask)
                _events.send(TodoUiEvent.ShowMessage("Task added"))
            }
            closeEditor()
        }
    }

    // CRUD Operations
    fun toggleTaskCompletion(task: TaskEntity) {
        val nextCompleted = !task.isCompleted
        viewModelScope.launch {
            taskRepository.setTaskCompleted(task.id, nextCompleted)
            _events.send(
                TodoUiEvent.ShowMessage(
                    message = if (nextCompleted) "Task completed" else "Task marked pending",
                    actionLabel = "Undo",
                    undoAction = UndoAction.RevertCompletion(
                        taskId = task.id,
                        previousCompleted = task.isCompleted
                    )
                )
            )
        }
    }

    fun requestDeleteTask(task: TaskEntity) {
        detailTaskId.value = null
        if (uiState.value.preferences.confirmBeforeDelete) {
            pendingDeleteTask.value = task
        } else {
            executeDeleteTask(task)
        }
    }

    fun dismissDeleteDialog() {
        pendingDeleteTask.value = null
    }

    fun confirmDeleteTask() {
        val task = pendingDeleteTask.value ?: return
        pendingDeleteTask.value = null
        executeDeleteTask(task)
    }

    private fun executeDeleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.deleteTask(task)
            _events.send(
                TodoUiEvent.ShowMessage(
                    message = "Task deleted",
                    actionLabel = "Undo",
                    undoAction = UndoAction.RestoreDeletedTask(task)
                )
            )
        }
    }

    fun performUndo(action: UndoAction) {
        viewModelScope.launch {
            when (action) {
                is UndoAction.RestoreDeletedTask -> {
                    taskRepository.insertTask(action.task)
                }
                is UndoAction.RevertCompletion -> {
                    taskRepository.setTaskCompleted(action.taskId, action.previousCompleted)
                }
            }
        }
    }

    fun clearAllCompletedTasks() {
        viewModelScope.launch {
            taskRepository.deleteAllCompleted()
            _events.send(TodoUiEvent.ShowMessage("Completed tasks cleared"))
        }
    }

    fun clearAllTasks() {
        viewModelScope.launch {
            taskRepository.deleteAllTasks()
            _events.send(TodoUiEvent.ShowMessage("All tasks cleared"))
        }
    }

    // Preferences
    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setConfirmBeforeDelete(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setConfirmBeforeDelete(enabled) }
    }

    fun setDefaultPriority(priority: TaskPriority) {
        viewModelScope.launch { preferencesRepository.setDefaultPriority(priority) }
    }

    fun setCompactCards(compact: Boolean) {
        viewModelScope.launch { preferencesRepository.setCompactCards(compact) }
    }

    fun setSortOption(option: TaskSortOption) {
        viewModelScope.launch { preferencesRepository.setSortOption(option) }
    }

    companion object {
        fun factory(
            taskRepository: TaskRepository,
            preferencesRepository: UserPreferencesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(TodoViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return TodoViewModel(taskRepository, preferencesRepository) as T
            }
        }
    }
}
