package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.TaskRepository
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.TaskDetailSheet
import com.example.ui.components.TaskEditorSheet
import com.example.ui.navigation.AppDestination
import com.example.ui.screens.CompletedScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyTasksScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.state.TaskSectionTab
import com.example.ui.state.TodoUiEvent
import com.example.ui.theme.AIToDoTheme
import com.example.ui.theme.DeepBlueAccent
import com.example.ui.viewmodel.TodoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val taskRepository = TaskRepository(database.taskDao())
        val preferencesRepository = UserPreferencesRepository(applicationContext)

        setContent {
            val viewModel: TodoViewModel = viewModel(
                factory = TodoViewModel.factory(taskRepository, preferencesRepository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            AIToDoTheme(themeMode = uiState.preferences.themeMode) {
                AIToDoApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun AIToDoApp(viewModel: TodoViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Return to Home on back press when on a secondary destination
    BackHandler(enabled = currentDestination != AppDestination.HOME) {
        currentDestination = AppDestination.HOME
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is TodoUiEvent.ShowMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = event.actionLabel,
                        withDismissAction = true,
                        duration = if (event.undoAction != null) SnackbarDuration.Long else SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.undoAction != null) {
                        viewModel.performUndo(event.undoAction)
                    }
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 840.dp
        val borderColor = MaterialTheme.colorScheme.outline

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (currentDestination != AppDestination.SETTINGS) {
                    if (currentDestination == AppDestination.HOME) {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openNewTaskEditor(defaultToday = false) },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 2.dp,
                                pressedElevation = 4.dp
                            ),
                            modifier = Modifier.testTag("fab_add_task")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add new task",
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "New Task",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    } else {
                        FloatingActionButton(
                            onClick = {
                                val defaultToday = currentDestination == AppDestination.MY_TASKS &&
                                    uiState.activeSectionTab == TaskSectionTab.TODAY
                                viewModel.openNewTaskEditor(defaultToday = defaultToday)
                            },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 2.dp,
                                pressedElevation = 4.dp
                            ),
                            modifier = Modifier.testTag("fab_add_task")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add new task",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 0.dp,
                        modifier = Modifier.drawBehind {
                            drawLine(
                                color = borderColor,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    ) {
                        AppDestination.entries.forEach { destination ->
                            val selected = currentDestination == destination
                            val badgeCount = when (destination) {
                                AppDestination.MY_TASKS -> uiState.stats.pendingCount
                                AppDestination.COMPLETED -> uiState.stats.completedCount
                                else -> 0
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = destination },
                                icon = {
                                    if (badgeCount > 0 && destination == AppDestination.MY_TASKS) {
                                        BadgedBox(
                                            badge = {
                                                Badge(
                                                    containerColor = DeepBlueAccent,
                                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                                ) {
                                                    Text(if (badgeCount > 99) "99+" else badgeCount.toString())
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                                contentDescription = destination.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                            contentDescription = destination.label
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = destination.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DeepBlueAccent,
                                    selectedTextColor = DeepBlueAccent,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${destination.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier
                            .fillMaxHeight()
                            .drawBehind {
                                drawLine(
                                    color = borderColor,
                                    start = Offset(size.width, 0f),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AppDestination.entries.forEach { destination ->
                            val selected = currentDestination == destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestination = destination },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = destination.label
                                    )
                                },
                                label = { Text(destination.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DeepBlueAccent,
                                    selectedTextColor = DeepBlueAccent,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_${destination.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (currentDestination) {
                        AppDestination.HOME -> HomeScreen(
                            uiState = uiState,
                            onAddTask = { defaultToday -> viewModel.openNewTaskEditor(defaultToday) },
                            onNavigateToMyTasks = { tab ->
                                viewModel.selectSectionTab(tab)
                                currentDestination = AppDestination.MY_TASKS
                            },
                            onNavigateToCompleted = {
                                currentDestination = AppDestination.COMPLETED
                            },
                            onTaskClick = viewModel::openTaskDetail,
                            onToggleComplete = viewModel::toggleTaskCompletion,
                            onEditTask = viewModel::openEditTaskEditor,
                            onDeleteTask = viewModel::requestDeleteTask
                        )

                        AppDestination.MY_TASKS -> MyTasksScreen(
                            uiState = uiState,
                            onSelectTab = viewModel::selectSectionTab,
                            onSearchChange = viewModel::updateMyTasksSearch,
                            onSelectPriority = viewModel::selectPriorityFilter,
                            onSelectCategory = viewModel::selectCategoryFilter,
                            onSelectSort = viewModel::setSortOption,
                            onClearFilters = viewModel::clearAllFilters,
                            onAddTask = { defaultToday -> viewModel.openNewTaskEditor(defaultToday) },
                            onTaskClick = viewModel::openTaskDetail,
                            onToggleComplete = viewModel::toggleTaskCompletion,
                            onEditTask = viewModel::openEditTaskEditor,
                            onDeleteTask = viewModel::requestDeleteTask
                        )

                        AppDestination.COMPLETED -> CompletedScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateCompletedSearch,
                            onTaskClick = viewModel::openTaskDetail,
                            onToggleComplete = viewModel::toggleTaskCompletion,
                            onEditTask = viewModel::openEditTaskEditor,
                            onDeleteTask = viewModel::requestDeleteTask,
                            onClearAllCompleted = viewModel::clearAllCompletedTasks
                        )

                        AppDestination.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            onThemeModeChange = viewModel::setThemeMode,
                            onConfirmDeleteChange = viewModel::setConfirmBeforeDelete,
                            onDefaultPriorityChange = viewModel::setDefaultPriority,
                            onCompactCardsChange = viewModel::setCompactCards,
                            onSortOptionChange = viewModel::setSortOption,
                            onClearCompleted = viewModel::clearAllCompletedTasks,
                            onClearAllTasks = viewModel::clearAllTasks
                        )
                    }
                }
            }
        }

        // Task Editor Bottom Sheet (Add / Edit)
        if (uiState.editorState.isOpen) {
            TaskEditorSheet(
                state = uiState.editorState,
                availableCategories = uiState.availableCategories,
                onTitleChange = viewModel::updateEditorTitle,
                onDescriptionChange = viewModel::updateEditorDescription,
                onDueDateChange = viewModel::updateEditorDueDate,
                onDueTimeChange = viewModel::updateEditorDueTime,
                onPriorityChange = viewModel::updateEditorPriority,
                onCategoryChange = viewModel::updateEditorCategory,
                onSave = viewModel::saveEditorTask,
                onDismiss = viewModel::closeEditor
            )
        }

        // Task Detail Bottom Sheet
        uiState.detailTask?.let { task ->
            TaskDetailSheet(
                task = task,
                onToggleComplete = {
                    viewModel.toggleTaskCompletion(task)
                    viewModel.closeTaskDetail()
                },
                onEdit = { viewModel.openEditTaskEditor(task) },
                onDelete = { viewModel.requestDeleteTask(task) },
                onDismiss = viewModel::closeTaskDetail
            )
        }

        // Confirm Single Task Delete Dialog
        uiState.pendingDeleteTask?.let { task ->
            ConfirmDeleteDialog(
                title = "Delete task?",
                message = "Are you sure you want to delete \"${task.title}\"?",
                confirmLabel = "Delete",
                onConfirm = viewModel::confirmDeleteTask,
                onDismiss = viewModel::dismissDeleteDialog
            )
        }
    }
}
