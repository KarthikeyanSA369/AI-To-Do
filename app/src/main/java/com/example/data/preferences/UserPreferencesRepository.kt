package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.TaskPriority
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ai_todo_preferences"
)

enum class TaskSortOption(val label: String) {
    DUE_DATE("Due Date"),
    PRIORITY("Priority"),
    NEWEST("Newest First"),
    TITLE("Title (A-Z)")
}

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val confirmBeforeDelete: Boolean = true,
    val defaultPriority: TaskPriority = TaskPriority.MEDIUM,
    val compactCards: Boolean = false,
    val sortOption: TaskSortOption = TaskSortOption.DUE_DATE
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CONFIRM_BEFORE_DELETE = booleanPreferencesKey("confirm_before_delete")
        val DEFAULT_PRIORITY = stringPreferencesKey("default_priority")
        val COMPACT_CARDS = booleanPreferencesKey("compact_cards")
        val SORT_OPTION = stringPreferencesKey("sort_option")
    }

    val preferencesFlow: Flow<UserPreferences> = context.userPreferencesDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val themeName = prefs[Keys.THEME_MODE] ?: AppThemeMode.LIGHT.name
            val priorityName = prefs[Keys.DEFAULT_PRIORITY] ?: TaskPriority.MEDIUM.name
            val sortName = prefs[Keys.SORT_OPTION] ?: TaskSortOption.DUE_DATE.name

            UserPreferences(
                themeMode = AppThemeMode.entries.firstOrNull { it.name == themeName }
                    ?: AppThemeMode.LIGHT,
                confirmBeforeDelete = prefs[Keys.CONFIRM_BEFORE_DELETE] ?: true,
                defaultPriority = TaskPriority.fromName(priorityName),
                compactCards = prefs[Keys.COMPACT_CARDS] ?: false,
                sortOption = TaskSortOption.entries.firstOrNull { it.name == sortName }
                    ?: TaskSortOption.DUE_DATE
            )
        }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.userPreferencesDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setConfirmBeforeDelete(enabled: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.CONFIRM_BEFORE_DELETE] = enabled }
    }

    suspend fun setDefaultPriority(priority: TaskPriority) {
        context.userPreferencesDataStore.edit { it[Keys.DEFAULT_PRIORITY] = priority.name }
    }

    suspend fun setCompactCards(compact: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.COMPACT_CARDS] = compact }
    }

    suspend fun setSortOption(option: TaskSortOption) {
        context.userPreferencesDataStore.edit { it[Keys.SORT_OPTION] = option.name }
    }
}
