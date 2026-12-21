package com.mzarmehi1390.darsyar.data

import com.mzarmehi1390.darsyar.core.database.DarsYarDatabase
import com.mzarmehi1390.darsyar.core.datastore.DarsYarPreferencesRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.launch

private val PORTABLE_BACKUP_TABLES = arrayOf(
    "study_tasks",
    "study_sessions",
    "study_records",
    "exam_sheets",
    "exam_results",
    "flashcard_decks",
    "flashcard_cards",
)

@Singleton
class AutomaticBackupObserver @Inject constructor(
    private val database: DarsYarDatabase,
    private val preferencesRepository: DarsYarPreferencesRepository,
    private val backupService: DarsYarBackupService,
    private val backupProtection: DarsYarBackupProtection,
    private val backupStore: LocalAutomaticBackupStore,
) {
    @OptIn(FlowPreview::class)
    fun start(scope: CoroutineScope): Job = scope.launch {
        preferencesRepository.preferences
            .map { preferences ->
                preferences.automaticBackupFolderUri.takeIf { preferences.automaticBackupEnabled }
            }
            .distinctUntilChanged()
            .flatMapLatest { folderUri ->
                if (folderUri.isNullOrBlank()) {
                    emptyFlow()
                } else {
                    flow {
                        var initialState = true
                        database.invalidationTracker
                            .createFlow(*PORTABLE_BACKUP_TABLES)
                            .transform {
                                if (initialState) {
                                    initialState = false
                                    val needsInitialBackup = try {
                                        backupStore.list(folderUri).isEmpty()
                                    } catch (_: Exception) {
                                        true
                                    }
                                    if (needsInitialBackup) emit(folderUri)
                                } else {
                                    emit(folderUri)
                                }
                            }
                            .debounce(750L)
                            .collect { emit(it) }
                    }
                }
            }
            .collect { folderUri ->
                try {
                    val json = backupProtection.encryptForExport(backupService.exportBackup())
                    val keepCount = preferencesRepository.preferences.first().automaticBackupRetentionCount
                    val timestamp = backupStore.write(folderUri, json, keepCount)
                    preferencesRepository.recordAutomaticBackupSuccess(timestamp)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    try {
                        preferencesRepository.recordAutomaticBackupFailure()
                    } catch (_: Exception) {
                        // A backup failure must never affect normal app use.
                    }
                }
            }
    }
}
