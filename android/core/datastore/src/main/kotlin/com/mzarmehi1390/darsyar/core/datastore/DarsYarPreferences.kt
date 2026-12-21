package com.mzarmehi1390.darsyar.core.datastore

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.preferencesDataStore
import com.mzarmehi1390.darsyar.core.common.DailyStudyReminder
import com.mzarmehi1390.darsyar.core.common.RecentSearchQueries
import com.mzarmehi1390.darsyar.core.common.WeeklyStudyGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val LEGACY_PREFERENCES_FILE = "FlutterSharedPreferences"
private const val LEGACY_THEME_KEY = "flutter.darsyar.themeMode"
private const val LEGACY_ANIMATIONS_KEY = "flutter.darsyar.animationsEnabled"

private val themeModeKey = stringPreferencesKey("theme_mode")
private val animationsEnabledKey = booleanPreferencesKey("animations_enabled")
private val weeklyGoalMinutesKey = intPreferencesKey("weekly_goal_minutes")
private val dailyReminderEnabledKey = booleanPreferencesKey("daily_reminder_enabled")
private val dailyReminderMinuteKey = intPreferencesKey("daily_reminder_minute")
private val recentSearchQueriesKey = stringPreferencesKey("recent_search_queries")
private val legacyAppearanceMigratedKey = booleanPreferencesKey("legacy_appearance_migrated")

internal data class LegacyAppearancePreferences(
    val themeMode: String?,
    val animationsEnabled: Boolean?,
)

/**
 * Reads untyped legacy values without SharedPreferences' typed getters, which
 * throw ClassCastException when an old key exists with an unexpected type.
 * A mismatched value is treated like a missing value, matching Flutter's
 * nullable typed reads and keeping appearance migration non-blocking.
 */
internal fun readLegacyAppearancePreferences(
    values: Map<String, *>,
): LegacyAppearancePreferences {
    return LegacyAppearancePreferences(
        themeMode = values[LEGACY_THEME_KEY] as? String,
        animationsEnabled = values[LEGACY_ANIMATIONS_KEY] as? Boolean,
    )
}

internal fun migrateLegacyAppearancePreferences(
    legacyThemeMode: String?,
    legacyAnimationsEnabled: Boolean?,
    current: Preferences,
): MutablePreferences {
    val migrated = mutablePreferencesOf()
    current[themeModeKey]?.let { migrated[themeModeKey] = it }
    current[animationsEnabledKey]?.let { migrated[animationsEnabledKey] = it }

    if (!migrated.contains(themeModeKey)) {
        when (legacyThemeMode) {
            "light", "dark", "system" -> migrated[themeModeKey] = legacyThemeMode
            else -> Unit
        }
    }

    if (!migrated.contains(animationsEnabledKey) && legacyAnimationsEnabled != null) {
        migrated[animationsEnabledKey] = legacyAnimationsEnabled
    }
    return migrated
}

internal fun legacyAppearanceDataMigration(context: Context): DataMigration<Preferences> =
    object : DataMigration<Preferences> {
        private fun legacyValues(): Map<String, *> =
            context.getSharedPreferences(
                LEGACY_PREFERENCES_FILE,
                Context.MODE_PRIVATE,
            ).all

        override suspend fun shouldMigrate(currentData: Preferences): Boolean =
            currentData[legacyAppearanceMigratedKey] != true &&
                legacyValues().keys.any {
                    it == LEGACY_THEME_KEY || it == LEGACY_ANIMATIONS_KEY
                }

        override suspend fun migrate(currentData: Preferences): Preferences {
            val appearance = readLegacyAppearancePreferences(legacyValues())
            return migrateLegacyAppearancePreferences(
                legacyThemeMode = appearance.themeMode,
                legacyAnimationsEnabled = appearance.animationsEnabled,
                current = currentData,
            ).apply {
                this[legacyAppearanceMigratedKey] = true
            }
        }

        // Keep the Flutter source file intact for rollback and diagnostics.
        override suspend fun cleanUp() = Unit
    }

internal val Context.darsYarPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "darsyar_preferences",
    produceMigrations = { migrationContext ->
        listOf(legacyAppearanceDataMigration(migrationContext))
    },
)

data class DarsYarPreferences(
    val themeMode: String = "system",
    val animationsEnabled: Boolean = true,
    val weeklyGoalMinutes: Int? = null,
    val dailyReminderEnabled: Boolean = false,
    val dailyReminderMinuteOfDay: Int = DailyStudyReminder.DEFAULT_MINUTE_OF_DAY,
    val recentSearchQueries: List<String> = emptyList(),
)

class DarsYarPreferencesRepository(context: Context) {
    private val store = context.applicationContext.darsYarPreferencesDataStore

    val preferences: Flow<DarsYarPreferences> = store.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { values ->
            DarsYarPreferences(
                themeMode = values[themeModeKey]?.takeIf { it in setOf("light", "dark", "system") } ?: "system",
                animationsEnabled = values[animationsEnabledKey] ?: true,
                weeklyGoalMinutes = values[weeklyGoalMinutesKey]
                    ?.takeIf(WeeklyStudyGoal::isValid),
                dailyReminderEnabled = values[dailyReminderEnabledKey] ?: false,
                dailyReminderMinuteOfDay = values[dailyReminderMinuteKey]
                    ?.takeIf(DailyStudyReminder::isValid)
                    ?: DailyStudyReminder.DEFAULT_MINUTE_OF_DAY,
                recentSearchQueries = RecentSearchQueries.decode(values[recentSearchQueriesKey]),
            )
        }

    suspend fun setThemeMode(mode: String) {
        require(mode == "light" || mode == "dark" || mode == "system") {
            "Unsupported theme mode: $mode"
        }
        store.edit { it[themeModeKey] = mode }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        store.edit { it[animationsEnabledKey] = enabled }
    }

    suspend fun setWeeklyGoalMinutes(minutes: Int) {
        require(WeeklyStudyGoal.isValid(minutes)) {
            "Weekly goal must be between ${WeeklyStudyGoal.MIN_MINUTES} and ${WeeklyStudyGoal.MAX_MINUTES} minutes."
        }
        store.edit { it[weeklyGoalMinutesKey] = minutes }
    }

    suspend fun clearWeeklyGoalMinutes() {
        store.edit { values -> values.remove(weeklyGoalMinutesKey) }
    }

    suspend fun setDailyReminderEnabled(enabled: Boolean) {
        store.edit { it[dailyReminderEnabledKey] = enabled }
    }

    suspend fun setDailyReminderMinuteOfDay(minuteOfDay: Int) {
        require(DailyStudyReminder.isValid(minuteOfDay)) {
            "Daily reminder minute must be between ${DailyStudyReminder.MIN_MINUTE_OF_DAY} and " +
                "${DailyStudyReminder.MAX_MINUTE_OF_DAY}."
        }
        store.edit { it[dailyReminderMinuteKey] = minuteOfDay }
    }

    suspend fun recordRecentSearch(query: String) {
        if (RecentSearchQueries.normalize(query) == null) return
        store.edit { values ->
            val updated = RecentSearchQueries.add(
                existing = RecentSearchQueries.decode(values[recentSearchQueriesKey]),
                query = query,
            )
            if (updated.isEmpty()) {
                values.remove(recentSearchQueriesKey)
            } else {
                values[recentSearchQueriesKey] = RecentSearchQueries.encode(updated)
            }
        }
    }

    suspend fun removeRecentSearch(query: String) {
        store.edit { values ->
            val updated = RecentSearchQueries.remove(
                existing = RecentSearchQueries.decode(values[recentSearchQueriesKey]),
                query = query,
            )
            if (updated.isEmpty()) {
                values.remove(recentSearchQueriesKey)
            } else {
                values[recentSearchQueriesKey] = RecentSearchQueries.encode(updated)
            }
        }
    }

    suspend fun clearRecentSearches() {
        store.edit { values -> values.remove(recentSearchQueriesKey) }
    }
}
