package com.example.util

import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private fun keyFormatter() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private fun headerFormatter() = SimpleDateFormat("EEEE, MMM d", Locale.US)
    private fun monthFormatter() = SimpleDateFormat("MMMM yyyy", Locale.US)
    private fun shortDayFormatter() = SimpleDateFormat("EEE", Locale.US)
    private fun shortDateFormatter() = SimpleDateFormat("d MMM", Locale.US)

    fun todayKey(): String = keyFormatter().format(Date())

    fun greetingForHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    fun formatHeaderDate(dateKey: String = todayKey()): String {
        val date = parseKey(dateKey) ?: Date()
        return headerFormatter().format(date)
    }

    fun formatShortDate(dateKey: String): String {
        val date = parseKey(dateKey) ?: return dateKey
        return shortDateFormatter().format(date)
    }

    fun formatMonthYear(year: Int, monthZeroIndexed: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return monthFormatter().format(cal.time)
    }

    fun parseKey(dateKey: String): Date? = try {
        keyFormatter().parse(dateKey)
    } catch (_: Exception) {
        null
    }

    fun keyFor(year: Int, monthZeroIndexed: Int, day: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, day)
        }
        return keyFormatter().format(cal.time)
    }

    /** Returns day number 1..7 (Monday = 1, Sunday = 7) to align with the 6-day split + Day 7 Rest. */
    fun splitDayNumberFor(dateKey: String): Int {
        val cal = Calendar.getInstance().apply {
            time = parseKey(dateKey) ?: Date()
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
    }

    fun lastNDays(days: Int, endDateKey: String = todayKey()): List<Pair<String, String>> {
        val cal = Calendar.getInstance().apply {
            time = parseKey(endDateKey) ?: Date()
            add(Calendar.DAY_OF_YEAR, -(days - 1))
        }
        return (0 until days).map {
            val d = cal.time
            val pair = keyFormatter().format(d) to shortDayFormatter().format(d)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            pair
        }
    }

    /** Returns nullable date keys padded to Monday-start 7-column calendar weeks. */
    fun buildMonthGrid(year: Int, monthZeroIndexed: Int): List<String?> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val firstDayOffset = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
        val cells = MutableList<String?>(firstDayOffset) { null }
        for (day in 1..maxDay) {
            cells.add(keyFor(year, monthZeroIndexed, day))
        }
        while (cells.size % 7 != 0) cells.add(null)
        return cells
    }

    fun calculateStreak(logsByDate: Map<String, WorkoutLog>, todayKey: String = todayKey()): Int {
        val cal = Calendar.getInstance().apply {
            time = parseKey(todayKey) ?: Date()
        }
        var streak = 0
        for (i in 0 until 60) {
            val key = keyFormatter().format(cal.time)
            val log = logsByDate[key]
            val dayNum = splitDayNumberFor(key)
            val status = enumValues<WorkoutStatus>().firstOrNull { it.name == log?.status }
            when {
                status == WorkoutStatus.COMPLETED || status == WorkoutStatus.PARTIAL -> streak++
                status == WorkoutStatus.REST || (log == null && dayNum == 7) -> Unit // Rest day preserves streak
                i == 0 && log == null -> Unit // Today not logged yet
                else -> break
            }
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun formatDuration(seconds: Long): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return if (mins >= 60) {
            val hrs = mins / 60
            val remMin = mins % 60
            String.format(Locale.US, "%dh %02dm", hrs, remMin)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatWeight(kg: Double, unit: String): String {
        return if (unit == WeightUnit.LB.name) {
            String.format(Locale.US, "%.1f lb", kg * 2.20462)
        } else {
            if (kg % 1.0 == 0.0) String.format(Locale.US, "%.0f kg", kg)
            else String.format(Locale.US, "%.1f kg", kg)
        }
    }

    fun formatWeightValueOnly(kg: Double, unit: String): String {
        val value = if (unit == WeightUnit.LB.name) kg * 2.20462 else kg
        return if (value % 1.0 == 0.0) String.format(Locale.US, "%.0f", value)
        else String.format(Locale.US, "%.1f", value)
    }

    fun unitLabel(unit: String): String = if (unit == WeightUnit.LB.name) "lb" else "kg"

    fun parseToKg(input: String, unit: String): Double {
        val raw = input.toDoubleOrNull() ?: return 0.0
        return if (unit == WeightUnit.LB.name) raw / 2.20462 else raw
    }
}
