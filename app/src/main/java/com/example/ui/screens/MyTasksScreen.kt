package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TaskEntity
import com.example.data.local.TaskPriority
import com.example.data.preferences.TaskSortOption
import com.example.ui.components.EmptyTasksState
import com.example.ui.components.TaskCard
import com.example.ui.state.TaskSectionTab
import com.example.ui.state.TodoUiState
import com.example.ui.theme.DeepBlueAccent

@Composable
fun MyTasksScreen(
    uiState: TodoUiState,
    onSelectTab: (TaskSectionTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectPriority: (TaskPriority?) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectSort: (TaskSortOption) -> Unit,
    onClearFilters: () -> Unit,
    onAddTask: (defaultToday: Boolean) -> Unit,
    onTaskClick: (TaskEntity) -> Unit,
    onToggleComplete: (TaskEntity) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val hasActiveFilters = uiState.myTasksSearchQuery.isNotBlank() ||
        uiState.selectedPriorityFilter != null ||
        uiState.selectedCategoryFilter != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .testTag("my_tasks_screen")
    ) {
        // Screen Title + Sort Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "My Tasks",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${uiState.filteredMyTasks.size} shown • Sorted by ${uiState.preferences.sortOption.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box {
                IconButton(
                    onClick = { sortMenuExpanded = true },
                    modifier = Modifier.testTag("sort_tasks_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = "Sort tasks",
                        tint = DeepBlueAccent
                    )
                }
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false }
                ) {
                    TaskSortOption.entries.forEach { option ->
                        val selected = uiState.preferences.sortOption == option
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option.label,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            trailingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = DeepBlueAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else null,
                            onClick = {
                                onSelectSort(option)
                                sortMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Section Tabs: All / Today / Upcoming
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TaskSectionTab.entries.forEach { tab ->
                    val selected = uiState.activeSectionTab == tab
                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("section_tab_${tab.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) DeepBlueAccent else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = uiState.myTasksSearchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search tasks, notes, or category...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = if (uiState.myTasksSearchQuery.isNotEmpty()) {
                {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier.testTag("clear_my_tasks_search")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DeepBlueAccent,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("my_tasks_search_input")
        )

        // Priority & Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (hasActiveFilters) {
                TextButton(
                    onClick = onClearFilters,
                    modifier = Modifier.testTag("clear_all_filters_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FilterListOff,
                        contentDescription = null,
                        tint = DeepBlueAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear", color = DeepBlueAccent)
                }
            }

            TaskPriority.entries.forEach { priority ->
                val selected = uiState.selectedPriorityFilter == priority
                FilterChip(
                    selected = selected,
                    onClick = { onSelectPriority(priority) },
                    label = { Text(priority.label) },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = DeepBlueAccent
                    ),
                    modifier = Modifier.testTag("filter_priority_${priority.name.lowercase()}")
                )
            }

            uiState.availableCategories.forEach { category ->
                val selected = uiState.selectedCategoryFilter.equals(category, ignoreCase = true)
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(category) },
                    label = { Text(category) },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = DeepBlueAccent
                    ),
                    modifier = Modifier.testTag("filter_category_${category.lowercase().replace(" ", "_")}")
                )
            }
        }

        // Task List
        if (uiState.filteredMyTasks.isEmpty()) {
            val emptyTitle = when {
                hasActiveFilters -> "No matching tasks"
                uiState.activeSectionTab == TaskSectionTab.TODAY -> "No tasks for today"
                uiState.activeSectionTab == TaskSectionTab.UPCOMING -> "No upcoming tasks"
                else -> "Your task list is empty"
            }
            val emptySubtitle = when {
                hasActiveFilters -> "Try clearing your search or changing the active filters."
                uiState.activeSectionTab == TaskSectionTab.TODAY -> "Add a task scheduled for today to stay on track."
                uiState.activeSectionTab == TaskSectionTab.UPCOMING -> "Schedule tasks for future dates to see them here."
                else -> "Tap the + button to create your first task."
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                EmptyTasksState(
                    title = emptyTitle,
                    subtitle = emptySubtitle,
                    useIllustration = !hasActiveFilters,
                    icon = if (hasActiveFilters) Icons.Rounded.FilterListOff else null,
                    actionLabel = if (hasActiveFilters) null else "Add Task",
                    onActionClick = if (hasActiveFilters) null else {
                        { onAddTask(uiState.activeSectionTab == TaskSectionTab.TODAY) }
                    }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.filteredMyTasks, key = { it.id }) { task ->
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
        }
    }
}
