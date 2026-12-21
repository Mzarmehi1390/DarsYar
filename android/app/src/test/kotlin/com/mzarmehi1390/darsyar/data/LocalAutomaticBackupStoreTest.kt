package com.mzarmehi1390.darsyar.data

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalAutomaticBackupStoreTest {
    @Test
    fun pruningKeepsOnlyTheNewestAutomaticBackups() {
        val names = listOf(
            "darsyar-backup.json",
            "darsyar-auto-backup-10.json",
            "darsyar-auto-backup-30.json",
            "darsyar-auto-backup-20.json",
            "darsyar-auto-backup-40.json",
            "darsyar-auto-backup-50.json",
            "darsyar-auto-backup-60.json",
            "other.json",
        )

        assertEquals(
            listOf("darsyar-auto-backup-10.json"),
            automaticBackupNamesToPrune(names, keepCount = 5),
        )
    }

    @Test
    fun pruningUsesSelectedLimitAndKeepsManualBackupsUntouched() {
        val names = listOf(
            "darsyar-backup.json",
            "darsyar-auto-backup-10.json",
            "darsyar-auto-backup-30.json",
            "darsyar-auto-backup-20.json",
            "darsyar-auto-backup-40.json",
            "darsyar-auto-backup-50.json",
            "darsyar-auto-backup-60.json",
        )

        assertEquals(
            listOf(
                "darsyar-auto-backup-30.json",
                "darsyar-auto-backup-20.json",
                "darsyar-auto-backup-10.json",
            ),
            automaticBackupNamesToPrune(names, keepCount = 3),
        )
        assertEquals(emptyList<String>(), automaticBackupNamesToPrune(names, keepCount = 10))
    }

    @Test
    fun pruningNeverSelectsManualOrMalformedFiles() {
        val names = listOf(
            "darsyar-backup.json",
            "darsyar-auto-backup-old.json",
            "darsyar-auto-backup-42.txt",
        )

        assertEquals(emptyList<String>(), automaticBackupNamesToPrune(names))
        assertEquals(null, automaticBackupTimestamp("darsyar-backup.json"))
    }

    @Test
    fun deleteTargetMustExactlyMatchAListedAutomaticBackup() {
        val automaticUri = "content://provider/tree/backup/document/darsyar-auto-backup-42.json"
        val manualUri = "content://provider/tree/backup/document/darsyar-backup.json"

        assertEquals(automaticUri, automaticBackupUriToDelete(automaticUri, listOf(automaticUri)))
        assertEquals(null, automaticBackupUriToDelete(manualUri, listOf(automaticUri)))
        assertEquals(null, automaticBackupUriToDelete("$automaticUri/extra", listOf(automaticUri)))
    }
}
