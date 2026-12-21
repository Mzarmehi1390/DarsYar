package com.mzarmehi1390.darsyar.data

import com.mzarmehi1390.darsyar.features.settings.presentation.BackupCategorySelection
import com.mzarmehi1390.darsyar.features.settings.presentation.BackupSettingsGateway
import com.mzarmehi1390.darsyar.features.settings.presentation.BackupSettingsSummary
import com.mzarmehi1390.darsyar.features.settings.presentation.ValidatedBackup
import java.io.InputStream
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppBackupSettingsGateway @Inject constructor(
    private val backupService: DarsYarBackupService,
    private val backupProtection: DarsYarBackupProtection,
    private val automaticBackupStore: LocalAutomaticBackupStore,
) : BackupSettingsGateway {
    override suspend fun exportBackup(selection: BackupCategorySelection): String = withContext(Dispatchers.IO) {
        backupProtection.encryptForExport(
            backupService.exportBackup(
                DarsYarRestoreSelection(
                    tasks = selection.tasks,
                    studySessions = selection.studySessions,
                    studyRecords = selection.studyRecords,
                    exams = selection.exams,
                    flashcards = selection.flashcards,
                ),
            ),
        )
    }

    override suspend fun readBackup(input: InputStream): String = withContext(Dispatchers.IO) {
        DarsYarBackupFileReader.read(input)
    }

    override fun isEncryptedBackup(raw: String): Boolean = backupProtection.isEncryptedBackup(raw)

    override suspend fun validateBackup(raw: String, password: String?): ValidatedBackup =
        withContext(Dispatchers.IO) {
            val json = backupProtection.decryptForImport(raw, password)
            val summary = backupService.validateBackup(json)
            ValidatedBackup(
                json = json,
                summary = BackupSettingsSummary(
                    taskCount = summary.taskCount,
                    studySessionCount = summary.studySessionCount,
                    studyRecordCount = summary.studyRecordCount,
                    examCount = summary.examCount,
                    resultCount = summary.resultCount,
                    flashcardDeckCount = summary.flashcardDeckCount,
                    flashcardCount = summary.flashcardCount,
                    includedCategories = BackupCategorySelection(
                        tasks = summary.includedCategories.tasks,
                        studySessions = summary.includedCategories.studySessions,
                        studyRecords = summary.includedCategories.studyRecords,
                        exams = summary.includedCategories.exams,
                        flashcards = summary.includedCategories.flashcards,
                    ),
                ),
            )
        }

    override suspend fun hasBackupPassword(): Boolean = withContext(Dispatchers.IO) {
        backupProtection.hasPassword()
    }

    override suspend fun setBackupPassword(password: String) = withContext(Dispatchers.IO) {
        backupProtection.setPassword(password)
    }

    override suspend fun clearBackupPassword() = withContext(Dispatchers.IO) {
        backupProtection.clearPassword()
    }

    override suspend fun restoreBackup(json: String, selection: BackupCategorySelection) {
        backupService.restoreBackup(
            raw = json,
            selection = DarsYarRestoreSelection(
                tasks = selection.tasks,
                studySessions = selection.studySessions,
                studyRecords = selection.studyRecords,
                exams = selection.exams,
                flashcards = selection.flashcards,
            ),
        )
    }

    override suspend fun listAutomaticBackups(folderUri: String) = withContext(Dispatchers.IO) {
        automaticBackupStore.list(folderUri)
    }

    override suspend fun pruneAutomaticBackups(folderUri: String, keepCount: Int) =
        withContext(Dispatchers.IO) {
            automaticBackupStore.prune(folderUri, keepCount)
        }

    override suspend fun deleteAutomaticBackup(folderUri: String, backupUri: String) =
        withContext(Dispatchers.IO) {
            check(automaticBackupStore.delete(folderUri, backupUri)) {
                "The selected automatic backup is no longer available."
            }
            automaticBackupStore.list(folderUri)
        }
}
