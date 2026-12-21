package com.mzarmehi1390.darsyar.data

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.mzarmehi1390.darsyar.core.datastore.AutomaticBackupRetention
import com.mzarmehi1390.darsyar.features.settings.presentation.AutomaticBackupFile
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

internal const val MAX_AUTOMATIC_BACKUPS = AutomaticBackupRetention.DEFAULT_COUNT
private const val AUTOMATIC_BACKUP_PREFIX = "darsyar-auto-backup-"
private val automaticBackupNamePattern = Regex("^${AUTOMATIC_BACKUP_PREFIX}(\\d+)\\.json$")

internal fun automaticBackupTimestamp(name: String): Long? =
    automaticBackupNamePattern.matchEntire(name)?.groupValues?.get(1)?.toLongOrNull()

internal fun automaticBackupNamesToPrune(
    names: List<String>,
    keepCount: Int = MAX_AUTOMATIC_BACKUPS,
): List<String> {
    require(keepCount >= 0)
    return names.mapNotNull { name ->
        automaticBackupTimestamp(name)?.let { timestamp -> name to timestamp }
    }
        .sortedWith(compareByDescending<Pair<String, Long>> { it.second }.thenBy { it.first })
        .drop(keepCount)
        .map { it.first }
}

internal fun automaticBackupUriToDelete(
    selectedUri: String,
    automaticBackupUris: List<String>,
): String? = automaticBackupUris.firstOrNull { it == selectedUri }

@Singleton
class LocalAutomaticBackupStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun list(folderUri: String): List<AutomaticBackupFile> =
        listStored(folderUri).map { AutomaticBackupFile(it.uri.toString(), it.timestamp) }

    fun write(
        folderUri: String,
        json: String,
        keepCount: Int = MAX_AUTOMATIC_BACKUPS,
    ): Long {
        require(AutomaticBackupRetention.isSupported(keepCount))
        val treeUri = Uri.parse(folderUri)
        require(treeUri.scheme == ContentResolver.SCHEME_CONTENT) {
            "Automatic backup requires a SAF folder URI."
        }
        val resolver = context.contentResolver
        val existing = listStored(folderUri)
        val usedTimestamps = existing.mapTo(hashSetOf(), StoredBackup::timestamp)
        val nextTimestamp = existing.maxOfOrNull(StoredBackup::timestamp)
            ?.let { latest -> if (latest < Long.MAX_VALUE) latest + 1L else latest }
            ?: 0L
        var timestamp = maxOf(System.currentTimeMillis(), nextTimestamp)
        while (timestamp in usedTimestamps) {
            if (timestamp == Long.MAX_VALUE) throw IOException("A unique backup file name could not be created.")
            timestamp += 1L
        }

        val fileName = "$AUTOMATIC_BACKUP_PREFIX$timestamp.json"
        val rootDocumentUri = DocumentsContract.buildDocumentUriUsingTree(
            treeUri,
            DocumentsContract.getTreeDocumentId(treeUri),
        )
        val fileUri = DocumentsContract.createDocument(
            resolver,
            rootDocumentUri,
            "application/json",
            fileName,
        ) ?: throw IOException("The selected folder could not create a backup file.")

        try {
            val output = resolver.openOutputStream(fileUri, "wt")
                ?: throw IOException("The selected backup file could not be opened.")
            output.bufferedWriter(Charsets.UTF_8).use { it.write(json) }
        } catch (error: Throwable) {
            try {
                DocumentsContract.deleteDocument(resolver, fileUri)
            } catch (_: Exception) {
                // Keep the original write failure as the useful error.
            }
            throw error
        }

        prune(folderUri, keepCount)
        return timestamp
    }

    fun prune(folderUri: String, keepCount: Int): List<AutomaticBackupFile> {
        require(AutomaticBackupRetention.isSupported(keepCount))
        val resolver = context.contentResolver
        val backups = listStored(folderUri)
        val namesToPrune = automaticBackupNamesToPrune(
            names = backups.map(StoredBackup::name),
            keepCount = keepCount,
        )
        val filesByName = backups.associateBy(StoredBackup::name)
        namesToPrune.forEach { name ->
            val obsolete = filesByName[name] ?: return@forEach
            if (!DocumentsContract.deleteDocument(resolver, obsolete.uri)) {
                throw IOException("An older automatic backup could not be removed.")
            }
        }
        return list(folderUri)
    }

    fun delete(folderUri: String, backupUri: String): Boolean {
        val backups = listStored(folderUri)
        val uriToDelete = automaticBackupUriToDelete(
            selectedUri = backupUri,
            automaticBackupUris = backups.map { it.uri.toString() },
        ) ?: return false
        return DocumentsContract.deleteDocument(context.contentResolver, Uri.parse(uriToDelete))
    }

    private fun listStored(folderUri: String): List<StoredBackup> {
        val treeUri = Uri.parse(folderUri)
        require(treeUri.scheme == ContentResolver.SCHEME_CONTENT) {
            "Automatic backup requires a SAF folder URI."
        }
        val resolver = context.contentResolver
        val documentId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, documentId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
        )
        val cursor = resolver.query(childrenUri, projection, null, null, null)
            ?: throw IOException("The selected backup folder could not be read.")
        return cursor.use { rows ->
            val idColumn = rows.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameColumn = rows.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            buildList {
                while (rows.moveToNext()) {
                    val name = rows.getString(nameColumn) ?: continue
                    val match = automaticBackupNamePattern.matchEntire(name) ?: continue
                    val timestamp = match.groupValues[1].toLongOrNull() ?: continue
                    val childDocumentId = rows.getString(idColumn) ?: continue
                    add(
                        StoredBackup(
                            uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childDocumentId),
                            name = name,
                            timestamp = timestamp,
                        ),
                    )
                }
            }.sortedByDescending(StoredBackup::timestamp)
        }
    }

    private data class StoredBackup(
        val uri: Uri,
        val name: String,
        val timestamp: Long,
    )
}
