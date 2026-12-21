package com.mzarmehi1390.darsyar.data

import java.time.Instant
import java.time.LocalDate
import com.mzarmehi1390.darsyar.features.planner.domain.PlannerOperations
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Coordinates portable backup creation and restoration.
 *
 * Validation is intentionally separate from restoration so the UI can inspect
 * a selected file and ask for confirmation before replacing local data.
 */
@Singleton
class DarsYarBackupService @Inject constructor(
    private val repository: DarsYarRepository,
) {
    suspend fun exportBackup(
        selection: DarsYarRestoreSelection = DarsYarRestoreSelection.ALL,
    ): String {
        require(selection.hasSelectedCategory) { "Select at least one backup category to export." }
        val snapshot = repository.createBackupSnapshot()
        val backup = DarsYarBackupCodec.encode(
            snapshot = snapshot,
            exportedAt = Instant.now().toString(),
            includedCategories = selection,
        )
        // Every exported file must remain importable by this app's bounded reader.
        DarsYarBackupCodec.validateExportSize(backup)
        return backup
    }

    fun validateBackup(raw: String): DarsYarBackupSummary {
        val document = DarsYarBackupCodec.decodeDocument(raw)
        val snapshot = document.snapshot
        return DarsYarBackupSummary(
            taskCount = snapshot.tasks.size,
            studySessionCount = snapshot.studySessions.size,
            studyRecordCount = snapshot.studyRecords.size,
            examCount = snapshot.exams.size,
            resultCount = snapshot.results.size,
            flashcardDeckCount = snapshot.flashcardDecks.size,
            flashcardCount = snapshot.flashcards.size,
            includedCategories = document.includedCategories,
        )
    }

    suspend fun restoreBackup(
        raw: String,
        referenceDate: LocalDate = LocalDate.now(),
        selection: DarsYarRestoreSelection = DarsYarRestoreSelection.ALL,
    ) {
        require(selection.hasSelectedCategory) { "Select at least one backup category to restore." }
        // Decode and validate the complete document before the transaction
        // starts; malformed input can never partially replace existing data.
        // Match the Flutter importer: legacy weekday-only sessions are materialized
        // into the Saturday-based week containing the restore date.
        val document = DarsYarBackupCodec.decodeDocument(raw)
        require(selection.isSubsetOf(document.includedCategories)) {
            "The backup does not include every selected category."
        }
        val snapshot = document.snapshot.copy(
            studySessions = PlannerOperations.migrateLegacySessions(
                document.snapshot.studySessions,
                referenceDate,
            ),
        )
        repository.restoreSelected(snapshot, selection)
    }
}

data class DarsYarBackupSummary(
    val taskCount: Int,
    val studySessionCount: Int,
    val studyRecordCount: Int,
    val examCount: Int,
    val resultCount: Int,
    val flashcardDeckCount: Int,
    val flashcardCount: Int,
    val includedCategories: DarsYarRestoreSelection = DarsYarRestoreSelection.ALL,
)


class BackupPayloadTooLargeException(maxBytes: Int) :
    IllegalArgumentException("Generated backup exceeds the maximum supported size of $maxBytes bytes.")
