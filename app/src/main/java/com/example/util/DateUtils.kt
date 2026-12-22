package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {

    fun getGreeting(nowMillis: Long = System.currentTimeMillis()): String {
        val hour = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    fun formatFullDate(millis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        return formatter.format(Date(millis))
    }

    fun formatShortDate(millis: Long): String {
        val formatter = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        return formatter.format(Date(millis))
    }

    fun formatFullDateWithYear(millis: Long): String {
        val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        return formatter.format(Date(millis))
    }

    fun formatRelativeDueDate(dueDateMillis: Long, dueTimeMinutes: Int? = null): String {
        val dayLabel = when {
            isToday(dueDateMillis) -> "Today"
            isTomorrow(dueDateMillis) -> "Tomorrow"
            isYesterday(dueDateMillis) -> "Yesterday"
            else -> {
                val nowYear = Calendar.getInstance().get(Calendar.YEAR)
                val targetYear = Calendar.getInstance().apply { timeInMillis = dueDateMillis }.get(Calendar.YEAR)
                if (nowYear == targetYear) formatShortDate(dueDateMillis)
                else formatFullDateWithYear(dueDateMillis)
            }
        }
        return if (dueTimeMinutes != null) {
            "$dayLabel • ${formatTimeMinutes(dueTimeMinutes)}"
        } else {
            dayLabel
        }
    }

    fun formatTimeMinutes(totalMinutes: Int): String {
        val safeMinutes = totalMinutes.coerceIn(0, 1439)
        val hour = safeMinutes / 60
        val minute = safeMinutes % 60
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
    }

    fun startOfDayMillis(millis: Long = System.currentTimeMillis()): Long {
        return Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun addDaysFromToday(days: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, days)
        }.timeInMillis
    }

    fun isSameDay(aMillis: Long, bMillis: Long): Boolean {
        val a = Calendar.getInstance().apply { timeInMillis = aMillis }
        val b = Calendar.getInstance().apply { timeInMillis = bMillis }
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    fun isToday(millis: Long?): Boolean {
        if (millis == null) return false
        return isSameDay(millis, System.currentTimeMillis())
    }

    fun isTomorrow(millis: Long?): Boolean {
        if (millis == null) return false
        return isSameDay(millis, addDaysFromToday(1))
    }

    fun isYesterday(millis: Long?): Boolean {
        if (millis == null) return false
        return isSameDay(millis, addDaysFromToday(-1))
    }

    fun isUpcoming(millis: Long?): Boolean {
        if (millis == null) return false
        val todayStart = startOfDayMillis()
        val taskStart = startOfDayMillis(millis)
        return taskStart > todayStart
    }

    fun isOverdue(dueDateMillis: Long?, dueTimeMinutes: Int?, isCompleted: Boolean): Boolean {
        if (isCompleted || dueDateMillis == null) return false
        val now = System.currentTimeMillis()
        val todayStart = startOfDayMillis(now)
        val taskStart = startOfDayMillis(dueDateMillis)
        if (taskStart < todayStart) return true
        if (taskStart == todayStart && dueTimeMinutes != null) {
            val dueCalendar = Calendar.getInstance().apply {
                timeInMillis = taskStart
                set(Calendar.HOUR_OF_DAY, dueTimeMinutes / 60)
                set(Calendar.MINUTE, dueTimeMinutes % 60)
                set(Calendar.SECOND, 59)
            }
            return dueCalendar.timeInMillis < now
        }
        return false
    }

    /**
     * Converts a local start-of-day timestamp to UTC midnight millis expected by Material 3 DatePicker.
     */
    fun localMillisToUtcPickerMillis(localMillis: Long): Long {
        val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH)
            )
        }.timeInMillis
    }

    /**
     * Converts a UTC midnight millis returned by Material 3 DatePicker to local start-of-day millis.
     */
    fun utcPickerMillisToLocalMillis(utcMillis: Long): Long {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return Calendar.getInstance().apply {
            clear()
            set(
                utcCal.get(Calendar.YEAR),
                utcCal.get(Calendar.MONTH),
                utcCal.get(Calendar.DAY_OF_MONTH),
                0, 0, 0
            )
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
