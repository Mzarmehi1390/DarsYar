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
    suspend fun exportBackup(): String {
        val snapshot = repository.createBackupSnapshot()
        val backup = DarsYarBackupCodec.encode(
            snapshot = snapshot,
            exportedAt = Instant.now().toString(),
        )
        // Every exported file must remain importable by this app's bounded reader.
        DarsYarBackupCodec.validateExportSize(backup)
        return backup
    }

    fun validateBackup(raw: String): DarsYarBackupSummary {
        val snapshot = DarsYarBackupCodec.decode(raw)
        return DarsYarBackupSummary(
            taskCount = snapshot.tasks.size,
            studySessionCount = snapshot.studySessions.size,
            studyRecordCount = snapshot.studyRecords.size,
            examCount = snapshot.exams.size,
            resultCount = snapshot.results.size,
            flashcardDeckCount = snapshot.flashcardDecks.size,
            flashcardCount = snapshot.flashcards.size,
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
        val decoded = DarsYarBackupCodec.decode(raw)
        val snapshot = decoded.copy(
            studySessions = PlannerOperations.migrateLegacySessions(
                decoded.studySessions,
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
)


class BackupPayloadTooLargeException(maxBytes: Int) :
    IllegalArgumentException("Generated backup exceeds the maximum supported size of $maxBytes bytes.")
