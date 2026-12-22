package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.TaskEntity
import com.example.ui.components.CompletionProgressCard
import com.example.ui.components.EmptyTasksState
import com.example.ui.components.StatCard
import com.example.ui.components.TaskCard
import com.example.ui.state.TaskSectionTab
import com.example.ui.state.TodoUiState
import com.example.ui.theme.DeepBlueAccent
import com.example.ui.theme.PriorityLowColor
import com.example.ui.theme.PriorityLowContainer
import com.example.ui.theme.PriorityMediumColor
import com.example.ui.theme.PriorityMediumContainer
import com.example.util.DateUtils

@Composable
fun HomeScreen(
    uiState: TodoUiState,
    onAddTask: (defaultToday: Boolean) -> Unit,
    onNavigateToMyTasks: (TaskSectionTab) -> Unit,
    onNavigateToCompleted: () -> Unit,
    onTaskClick: (TaskEntity) -> Unit,
    onToggleComplete: (TaskEntity) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val greeting = remember { DateUtils.getGreeting() }
    val currentDate = remember { DateUtils.formatFullDate() }
    val stats = uiState.stats

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .testTag("home_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Greeting Header
        item {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = currentDate,
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepBlueAccent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (stats.pendingCount == 0) {
                        "Your schedule is clear and calm."
                    } else {
                        "You have ${stats.pendingCount} pending ${if (stats.pendingCount == 1) "task" else "tasks"} to focus on."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Progress Hero Card
        item {
            CompletionProgressCard(
                stats = stats,
                onAddTaskClick = { onAddTask(false) }
            )
        }

        // 2x2 Statistics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label = "Total Tasks",
                        count = stats.totalCount,
                        icon = Icons.Rounded.Assignment,
                        iconTint = DeepBlueAccent,
                        iconBackground = MaterialTheme.colorScheme.secondaryContainer,
                        onClick = { onNavigateToMyTasks(TaskSectionTab.ALL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_total_tasks")
                    )
                    StatCard(
                        label = "Completed",
                        count = stats.completedCount,
                        icon = Icons.Outlined.CheckCircle,
                        iconTint = PriorityLowColor,
                        iconBackground = PriorityLowContainer,
                        onClick = onNavigateToCompleted,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_completed_tasks")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label = "Pending",
                        count = stats.pendingCount,
                        icon = Icons.Outlined.PendingActions,
                        iconTint = PriorityMediumColor,
                        iconBackground = PriorityMediumContainer,
                        onClick = { onNavigateToMyTasks(TaskSectionTab.ALL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_pending_tasks")
                    )
                    StatCard(
                        label = "Today's Tasks",
                        count = stats.todayCount,
                        icon = Icons.Outlined.Today,
                        iconTint = DeepBlueAccent,
                        iconBackground = MaterialTheme.colorScheme.secondaryContainer,
                        onClick = { onNavigateToMyTasks(TaskSectionTab.TODAY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_today_tasks")
                    )
                }
            }
        }

        // Today's Tasks Section
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Today's Focus",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = { onNavigateToMyTasks(TaskSectionTab.TODAY) },
                    modifier = Modifier.testTag("see_all_today_button")
                ) {
                    Text("See all", color = DeepBlueAccent)
                }
            }
        }

        if (uiState.allTasks.isEmpty()) {
            item {
                EmptyTasksState(
                    title = "No tasks yet",
                    subtitle = "Create your first task to start organizing your day offline.",
                    useIllustration = true,
                    actionLabel = "Add First Task",
                    onActionClick = { onAddTask(true) }
                )
            }
        } else if (uiState.todayTasksPreview.isEmpty()) {
            item {
                EmptyTasksState(
                    title = "Nothing due today",
                    subtitle = "You're all caught up for today. Add a task or review upcoming plans.",
                    useIllustration = false,
                    icon = Icons.Rounded.EventNote,
                    actionLabel = "Add Today's Task",
                    onActionClick = { onAddTask(true) }
                )
            }
        } else {
            items(uiState.todayTasksPreview, key = { "today_${it.id}" }) { task ->
                TaskCard(
                    task = task,
                    compact = uiState.preferences.compactCards,
                    onToggleComplete = { onToggleComplete(task) },
                    onClick = { onTaskClick(task) },
                    onEdit = { onEditTask(task) },
                    onDelete = { onDeleteTask(task) }
                )
            }
        }

        // Upcoming Preview Section
        if (uiState.upcomingTasksPreview.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.EventNote,
                            contentDescription = null,
                            tint = DeepBlueAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "  Upcoming",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    TextButton(
                        onClick = { onNavigateToMyTasks(TaskSectionTab.UPCOMING) },
                        modifier = Modifier.testTag("see_all_upcoming_button")
                    ) {
                        Text("See all", color = DeepBlueAccent)
                    }
                }
            }

            items(uiState.upcomingTasksPreview, key = { "upcoming_${it.id}" }) { task ->
                TaskCard(
                    task = task,
                    compact = true,
                    onToggleComplete = { onToggleComplete(task) },
                    onClick = { onTaskClick(task) },
                    onEdit = { onEditTask(task) },
                    onDelete = { onDeleteTask(task) }
                )
            }
        }
    }
}
