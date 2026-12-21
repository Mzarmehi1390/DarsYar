package com.mzarmehi1390.darsyar.features.settings.presentation

import java.io.InputStream

data class BackupSettingsSummary(
    val taskCount: Int,
    val studySessionCount: Int,
    val studyRecordCount: Int,
    val examCount: Int,
    val resultCount: Int,
    val flashcardDeckCount: Int,
    val flashcardCount: Int,
    val includedCategories: BackupCategorySelection = BackupCategorySelection.ALL,
)

data class ValidatedBackup(
    val json: String,
    val summary: BackupSettingsSummary,
)

data class BackupCategorySelection(
    val tasks: Boolean = true,
    val studySessions: Boolean = true,
    val studyRecords: Boolean = true,
    val exams: Boolean = true,
    val flashcards: Boolean = true,
) {
    val hasSelectedCategory: Boolean
        get() = tasks || studySessions || studyRecords || exams || flashcards

    companion object {
        val ALL = BackupCategorySelection()
    }
}

data class AutomaticBackupFile(
    val uri: String,
    val createdAtEpochMillis: Long,
)

/** Boundary between the settings feature and the app's backup implementation. */
interface BackupSettingsGateway {
    suspend fun exportBackup(selection: BackupCategorySelection): String
    suspend fun readBackup(input: InputStream): String
    fun isEncryptedBackup(raw: String): Boolean
    suspend fun validateBackup(raw: String, password: String? = null): ValidatedBackup
    suspend fun hasBackupPassword(): Boolean
    suspend fun setBackupPassword(password: String)
    suspend fun clearBackupPassword()
    suspend fun restoreBackup(json: String, selection: BackupCategorySelection)
    suspend fun listAutomaticBackups(folderUri: String): List<AutomaticBackupFile>
    suspend fun pruneAutomaticBackups(folderUri: String, keepCount: Int): List<AutomaticBackupFile>
    suspend fun deleteAutomaticBackup(folderUri: String, backupUri: String): List<AutomaticBackupFile>
}
