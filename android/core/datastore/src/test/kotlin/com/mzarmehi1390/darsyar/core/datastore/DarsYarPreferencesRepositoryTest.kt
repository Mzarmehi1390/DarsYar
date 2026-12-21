package com.mzarmehi1390.darsyar.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.test.core.app.ApplicationProvider
import com.mzarmehi1390.darsyar.core.common.DailyStudyReminder
import com.mzarmehi1390.darsyar.core.common.RecentSearchQueries
import com.mzarmehi1390.darsyar.core.common.WeeklyStudyGoal
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DarsYarPreferencesRepositoryTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Before
    fun clearSavedPreferences() {
        runBlocking {
            context.darsYarPreferencesDataStore.edit { it.clear() }
        }
    }

    @Test
    fun defaultsAreUsedWhenNoPreferencesHaveBeenSaved() = runBlocking {
        val preferences = DarsYarPreferencesRepository(context).preferences.first()

        assertEquals(DarsYarPreferences(), preferences)
    }

    @Test
    fun themeAndAnimationPreferencesRemainSavedAcrossRepositoryInstances() = runBlocking {
        val repository = DarsYarPreferencesRepository(context)
        repository.setThemeMode("dark")
        repository.setAnimationsEnabled(false)

        val restored = DarsYarPreferencesRepository(context).preferences.first()

        assertEquals("dark", restored.themeMode)
        assertEquals(false, restored.animationsEnabled)
    }

    @Test
    fun legacyFlutterAppearancePreferencesAreMigratedWithoutOverwritingCurrentValues() {
        val legacy = legacyPreferences()
        legacy.edit()
            .putString("flutter.darsyar.themeMode", "light")
            .putBoolean("flutter.darsyar.animationsEnabled", false)
            .commit()

        val appearance = readLegacyAppearancePreferences(legacy.all)
        val migrated = migrateLegacyAppearancePreferences(
            legacyThemeMode = appearance.themeMode,
            legacyAnimationsEnabled = appearance.animationsEnabled,
            current = emptyPreferences(),
        )

        assertEquals("light", migrated.asMap().entries.first { it.key.name == "theme_mode" }.value)
        assertEquals(false, migrated.asMap().entries.first { it.key.name == "animations_enabled" }.value)
    }

    @Test
    fun legacyAppearanceMigrationReadsFlutterPreferencesAndKeepsItsSource() = runBlocking {
        val legacy = legacyPreferences()
        legacy.edit()
            .putString("flutter.darsyar.themeMode", "dark")
            .putBoolean("flutter.darsyar.animationsEnabled", false)
            .commit()

        val migration = legacyAppearanceDataMigration(context)

        assertEquals(true, migration.shouldMigrate(emptyPreferences()))
        val migrated = migration.migrate(emptyPreferences())

        assertEquals("dark", migrated.asMap().entries.first { it.key.name == "theme_mode" }.value)
        assertEquals(false, migrated.asMap().entries.first { it.key.name == "animations_enabled" }.value)
        assertEquals(true, migration.shouldMigrate(migrated).not())
        assertEquals("dark", legacy.all["flutter.darsyar.themeMode"])
        assertEquals(false, legacy.all["flutter.darsyar.animationsEnabled"])
        legacy.edit().clear().commit()
        Unit // JUnit 4 test methods must return void.
    }

    @Test
    fun existingDataStoreValuesTakePrecedenceOverLegacyValues() {
        val legacy = legacyPreferences()
        legacy.edit()
            .putString("flutter.darsyar.themeMode", "light")
            .putBoolean("flutter.darsyar.animationsEnabled", false)
            .commit()

        val current = androidx.datastore.preferences.core.mutablePreferencesOf(
            androidx.datastore.preferences.core.stringPreferencesKey("theme_mode") to "dark",
            androidx.datastore.preferences.core.booleanPreferencesKey("animations_enabled") to true,
        )
        val appearance = readLegacyAppearancePreferences(legacy.all)
        val migrated = migrateLegacyAppearancePreferences(
            legacyThemeMode = appearance.themeMode,
            legacyAnimationsEnabled = appearance.animationsEnabled,
            current = current,
        )

        assertEquals("dark", migrated.asMap().entries.first { it.key.name == "theme_mode" }.value)
        assertEquals(true, migrated.asMap().entries.first { it.key.name == "animations_enabled" }.value)
    }

    @Test
    fun wrongTypedLegacyAppearanceValuesAreIgnoredInsteadOfThrowing() {
        val legacy = legacyPreferences()
        legacy.edit()
            .putInt("flutter.darsyar.themeMode", 1)
            .putString("flutter.darsyar.animationsEnabled", "false")
            .commit()

        val appearance = readLegacyAppearancePreferences(legacy.all)

        assertNull(appearance.themeMode)
        assertNull(appearance.animationsEnabled)

        val migrated = migrateLegacyAppearancePreferences(
            legacyThemeMode = appearance.themeMode,
            legacyAnimationsEnabled = appearance.animationsEnabled,
            current = emptyPreferences(),
        )
        assertFalse(migrated.asMap().containsKey(androidx.datastore.preferences.core.stringPreferencesKey("theme_mode")))
        assertFalse(migrated.asMap().containsKey(androidx.datastore.preferences.core.booleanPreferencesKey("animations_enabled")))
    }

    @Test
    fun unsupportedThemeModesAreRejected() {
        val repository = DarsYarPreferencesRepository(context)

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.setThemeMode("sepia") }
        }
    }

    @Test
    fun weeklyGoalRemainsUnsetUntilSavedAndPersistsAcrossRepositoryInstances() = runBlocking {
        val repository = DarsYarPreferencesRepository(context)
        assertNull(repository.preferences.first().weeklyGoalMinutes)

        repository.setWeeklyGoalMinutes(900)

        val restored = DarsYarPreferencesRepository(context).preferences.first()
        assertEquals(900, restored.weeklyGoalMinutes)
    }

    @Test
    fun weeklyGoalCanBeClearedAfterBeingSaved() = runBlocking {
        val repository = DarsYarPreferencesRepository(context)
        repository.setWeeklyGoalMinutes(600)

        repository.clearWeeklyGoalMinutes()

        assertNull(DarsYarPreferencesRepository(context).preferences.first().weeklyGoalMinutes)
    }

    @Test
    fun weeklyGoalRejectsValuesOutsideItsBounds() {
        val repository = DarsYarPreferencesRepository(context)

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.setWeeklyGoalMinutes(WeeklyStudyGoal.MIN_MINUTES - 1) }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.setWeeklyGoalMinutes(WeeklyStudyGoal.MAX_MINUTES + 1) }
        }
    }

    @Test
    fun dailyReminderDefaultsOffAndPersistsTimeAcrossRepositoryInstances() = runBlocking {
        val repository = DarsYarPreferencesRepository(context)
        val defaults = repository.preferences.first()
        assertFalse(defaults.dailyReminderEnabled)
        assertEquals(
            DailyStudyReminder.DEFAULT_MINUTE_OF_DAY,
            defaults.dailyReminderMinuteOfDay,
        )

        repository.setDailyReminderMinuteOfDay(7 * 60 + 30)
        repository.setDailyReminderEnabled(true)

        val restored = DarsYarPreferencesRepository(context).preferences.first()
        assertEquals(true, restored.dailyReminderEnabled)
        assertEquals(7 * 60 + 30, restored.dailyReminderMinuteOfDay)
    }

    @Test
    fun dailyReminderRejectsTimesOutsideTheDay() {
        val repository = DarsYarPreferencesRepository(context)

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.setDailyReminderMinuteOfDay(-1) }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.setDailyReminderMinuteOfDay(24 * 60) }
        }
    }

    @Test
    fun automaticBackupSettingsAndStatusPersistAcrossRepositoryInstances() = runBlocking {
        val repository = DarsYarPreferencesRepository(context)
        repository.setAutomaticBackupFolderUri("content://provider/tree/backup")
        repository.setAutomaticBackupEnabled(true)
        repository.recordAutomaticBackupSuccess(1_800_000_000_000L)
        repository.recordAutomaticBackupFailure()

        val restored = DarsYarPreferencesRepository(context).preferences.first()
        assertEquals("content://provider/tree/backup", restored.automaticBackupFolderUri)
        assertEquals(true, restored.automaticBackupEnabled)
        assertEquals(1_800_000_000_000L, restored.lastAutomaticBackupAtEpochMillis)
        assertEquals(true, restored.automaticBackupError)

        repository.recordAutomaticBackupSuccess(1_800_000_000_100L)
        val recovered = DarsYarPreferencesRepository(context).preferences.first()
        assertEquals(1_800_000_000_100L, recovered.lastAutomaticBackupAtEpochMillis)
        assertFalse(recovered.automaticBackupError)

        repository.setAutomaticBackupFolderUri("content://provider/tree/another-backup")
        assertNull(DarsYarPreferencesRepository(context).preferences.first().lastAutomaticBackupAtEpochMillis)

        repository.setLastAutomaticBackupAt(1_800_000_000_200L)
        assertEquals(
            1_800_000_000_200L,
            DarsYarPreferencesRepository(context).preferences.first().lastAutomaticBackupAtEpochMillis,
        )
        repository.setLastAutomaticBackupAt(null)
        assertNull(DarsYarPreferencesRepository(context).preferences.first().lastAutomaticBackupAtEpochMillis)
    }

    @Test
    fun automaticBackupRetentionDefaultsToFiveAndPersistsSupportedValues() = runBlocking {
        val repository = DarsYarPreferencesRepository(context)
        assertEquals(
            AutomaticBackupRetention.DEFAULT_COUNT,
            repository.preferences.first().automaticBackupRetentionCount,
        )

        repository.setAutomaticBackupRetentionCount(3)
        assertEquals(
            3,
            DarsYarPreferencesRepository(context).preferences.first().automaticBackupRetentionCount,
        )

        repository.setAutomaticBackupRetentionCount(10)
        assertEquals(
            10,
            DarsYarPreferencesRepository(context).preferences.first().automaticBackupRetentionCount,
        )
    }

    @Test
    fun automaticBackupRetentionRejectsUnsupportedCounts() {
        val repository = DarsYarPreferencesRepository(context)

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.setAutomaticBackupRetentionCount(4) }
        }
    }

    @Test
    fun unsupportedStoredAutomaticBackupRetentionFallsBackToDefault() = runBlocking {
        context.darsYarPreferencesDataStore.edit {
            it[intPreferencesKey("automatic_backup_retention_count")] = 4
        }

        assertEquals(
            AutomaticBackupRetention.DEFAULT_COUNT,
            DarsYarPreferencesRepository(context).preferences.first().automaticBackupRetentionCount,
        )
    }

    @Test
    fun automaticBackupCannotBeEnabledWithoutASelectedFolder() {
        val repository = DarsYarPreferencesRepository(context)

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.setAutomaticBackupEnabled(true) }
        }
    }

    @Test
    fun recentSearchesDefaultEmptyAndPersistNewestFirstAcrossRepositoryInstances() = runBlocking {
        val repository = DarsYarPreferencesRepository(context)
        assertEquals(emptyList<String>(), repository.preferences.first().recentSearchQueries)

        repository.recordRecentSearch("ریاضی")
        repository.recordRecentSearch("  فیزیک   فصل اول ")

        val restored = DarsYarPreferencesRepository(context).preferences.first()
        assertEquals(listOf("فیزیک فصل اول", "ریاضی"), restored.recentSearchQueries)
    }

    @Test
    fun recentSearchesCanRemoveOneQueryOrClearAll() = runBlocking {
        val repository = DarsYarPreferencesRepository(context)
        repository.recordRecentSearch("ریاضی")
        repository.recordRecentSearch("فیزیک")

        repository.removeRecentSearch("ریاضی")
        assertEquals(listOf("فیزیک"), repository.preferences.first().recentSearchQueries)

        repository.clearRecentSearches()
        val restored = DarsYarPreferencesRepository(context).preferences.first()
        assertEquals(emptyList<String>(), restored.recentSearchQueries)
    }

    @Test
    fun recentSearchesAreDeduplicatedBoundedAndIgnoreBlankQueries() = runBlocking {
        val repository = DarsYarPreferencesRepository(context)
        repository.recordRecentSearch("   ")
        for (index in 1..RecentSearchQueries.MAX_COUNT + 3) {
            repository.recordRecentSearch("جست‌وجوی $index")
        }
        repository.recordRecentSearch("جست‌وجوی 2")

        val queries = repository.preferences.first().recentSearchQueries
        assertEquals(RecentSearchQueries.MAX_COUNT, queries.size)
        assertEquals("جست‌وجوی 2", queries.first())
        assertEquals(1, queries.count { it == "جست‌وجوی 2" })
    }

    private fun legacyPreferences() =
        context.getSharedPreferences("FlutterSharedPreferences", Context.MODE_PRIVATE).also {
            it.edit().clear().commit()
        }
}
