package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.havenDataStore by preferencesDataStore(name = "haven_prefs")

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromRaw(raw: String?): ThemePreference =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

data class DailyUsageState(
    val dateKey: String = ScreenTimeHelper.todayDateKey(),
    val secondsToday: Long = 0L,
    val reminderLimitMinutes: Int = 0,
    val dismissedDateKey: String = ""
) {
    val minutesToday: Int
        get() = (secondsToday / 60L).toInt()

    val isLimitReachedToday: Boolean
        get() = ScreenTimeHelper.shouldShowReminder(
            secondsToday = secondsToday,
            limitMinutes = reminderLimitMinutes,
            todayDateKey = dateKey,
            dismissedDateKey = dismissedDateKey
        )
}

object ScreenTimeHelper {
    val REMINDER_MINUTE_OPTIONS = listOf(0, 15, 30, 45, 60)

    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

    fun nextUsageSnapshot(
        storedDate: String?,
        storedSeconds: Long,
        todayDate: String,
        deltaSeconds: Long
    ): Pair<String, Long> {
        val safeDelta = deltaSeconds.coerceAtLeast(0L)
        return if (storedDate == todayDate) {
            todayDate to (storedSeconds.coerceAtLeast(0L) + safeDelta)
        } else {
            todayDate to safeDelta
        }
    }

    fun shouldShowReminder(
        secondsToday: Long,
        limitMinutes: Int,
        todayDateKey: String,
        dismissedDateKey: String
    ): Boolean {
        if (limitMinutes <= 0) return false
        if (dismissedDateKey == todayDateKey) return false
        return secondsToday >= limitMinutes * 60L
    }

    fun formatDuration(totalSeconds: Long): String {
        val clamped = totalSeconds.coerceAtLeast(0L)
        val totalMinutes = clamped / 60L
        val hours = totalMinutes / 60L
        val mins = totalMinutes % 60L
        return when {
            hours > 0L && mins > 0L -> "${hours}h ${mins}m"
            hours > 0L -> "${hours}h"
            totalMinutes > 0L -> "${mins}m"
            clamped > 0L -> "<1m"
            else -> "0m"
        }
    }

    fun appendRecentSearch(
        current: List<String>,
        rawQuery: String,
        maxItems: Int = 6
    ): List<String> {
        val clean = rawQuery.trim()
        if (clean.length < 2) return current
        val deduped = current.filterNot { it.equals(clean, ignoreCase = true) }
        return (listOf(clean) + deduped).take(maxItems)
    }
}

class HavenPreferences(private val context: Context) {

    val themePreferenceFlow: Flow<ThemePreference> =
        context.havenDataStore.data.map { prefs ->
            ThemePreference.fromRaw(prefs[KEY_THEME_PREFERENCE])
        }

    val manualOfflineModeFlow: Flow<Boolean> =
        context.havenDataStore.data.map { prefs ->
            prefs[KEY_MANUAL_OFFLINE] ?: false
        }

    val onboardingCompletedFlow: Flow<Boolean> =
        context.havenDataStore.data.map { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] ?: false
        }

    val hapticsEnabledFlow: Flow<Boolean> =
        context.havenDataStore.data.map { prefs ->
            prefs[KEY_HAPTICS_ENABLED] ?: true
        }

    val zenModeFlow: Flow<Boolean> =
        context.havenDataStore.data.map { prefs ->
            prefs[KEY_ZEN_MODE] ?: false
        }

    val dailyUsageFlow: Flow<DailyUsageState> =
        context.havenDataStore.data.map { prefs ->
            val today = ScreenTimeHelper.todayDateKey()
            val storedDate = prefs[KEY_USAGE_DATE]
            val storedSeconds = prefs[KEY_USAGE_SECONDS] ?: 0L
            DailyUsageState(
                dateKey = today,
                secondsToday = if (storedDate == today) storedSeconds.coerceAtLeast(0L) else 0L,
                reminderLimitMinutes = prefs[KEY_DAILY_LIMIT_MINUTES] ?: 0,
                dismissedDateKey = prefs[KEY_DISMISSED_BREAK_DATE].orEmpty()
            )
        }

    val recentSearchesFlow: Flow<List<String>> =
        context.havenDataStore.data.map { prefs ->
            decodeSearchList(prefs[KEY_RECENT_SEARCHES])
        }

    suspend fun setThemePreference(preference: ThemePreference) {
        context.havenDataStore.edit { prefs ->
            prefs[KEY_THEME_PREFERENCE] = preference.name
        }
    }

    suspend fun setManualOfflineMode(enabled: Boolean) {
        context.havenDataStore.edit { prefs ->
            prefs[KEY_MANUAL_OFFLINE] = enabled
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.havenDataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.havenDataStore.edit { prefs ->
            prefs[KEY_HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setZenMode(enabled: Boolean) {
        context.havenDataStore.edit { prefs ->
            prefs[KEY_ZEN_MODE] = enabled
        }
    }

    suspend fun recordForegroundUsageSeconds(deltaSeconds: Long) {
        if (deltaSeconds <= 0L) return
        val today = ScreenTimeHelper.todayDateKey()
        context.havenDataStore.edit { prefs ->
            val (nextDate, nextSeconds) = ScreenTimeHelper.nextUsageSnapshot(
                storedDate = prefs[KEY_USAGE_DATE],
                storedSeconds = prefs[KEY_USAGE_SECONDS] ?: 0L,
                todayDate = today,
                deltaSeconds = deltaSeconds
            )
            prefs[KEY_USAGE_DATE] = nextDate
            prefs[KEY_USAGE_SECONDS] = nextSeconds
        }
    }

    suspend fun setDailyReminderLimitMinutes(minutes: Int) {
        context.havenDataStore.edit { prefs ->
            prefs[KEY_DAILY_LIMIT_MINUTES] = minutes.coerceAtLeast(0)
            if (minutes <= 0) {
                prefs.remove(KEY_DISMISSED_BREAK_DATE)
            }
        }
    }

    suspend fun dismissBreakReminderForToday() {
        val today = ScreenTimeHelper.todayDateKey()
        context.havenDataStore.edit { prefs ->
            prefs[KEY_DISMISSED_BREAK_DATE] = today
        }
    }

    suspend fun addRecentSearch(query: String) {
        context.havenDataStore.edit { prefs ->
            val current = decodeSearchList(prefs[KEY_RECENT_SEARCHES])
            val updated = ScreenTimeHelper.appendRecentSearch(current, query)
            prefs[KEY_RECENT_SEARCHES] = encodeSearchList(updated)
        }
    }

    suspend fun removeRecentSearch(query: String) {
        context.havenDataStore.edit { prefs ->
            val current = decodeSearchList(prefs[KEY_RECENT_SEARCHES])
            val updated = current.filterNot { it.equals(query.trim(), ignoreCase = true) }
            prefs[KEY_RECENT_SEARCHES] = encodeSearchList(updated)
        }
    }

    suspend fun clearRecentSearches() {
        context.havenDataStore.edit { prefs ->
            prefs.remove(KEY_RECENT_SEARCHES)
        }
    }

    private fun decodeSearchList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i, "").trim()
                    if (item.isNotBlank()) add(item)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeSearchList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }

    private companion object {
        val KEY_THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val KEY_MANUAL_OFFLINE = booleanPreferencesKey("manual_offline_mode")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val KEY_ZEN_MODE = booleanPreferencesKey("zen_mode_enabled")
        val KEY_USAGE_DATE = stringPreferencesKey("daily_usage_date")
        val KEY_USAGE_SECONDS = longPreferencesKey("daily_usage_seconds")
        val KEY_DAILY_LIMIT_MINUTES = intPreferencesKey("daily_limit_minutes")
        val KEY_DISMISSED_BREAK_DATE = stringPreferencesKey("dismissed_break_date")
        val KEY_RECENT_SEARCHES = stringPreferencesKey("recent_searches_json")
    }
}
