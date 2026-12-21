package com.mzarmehi1390.darsyar.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DarsYarBackupEncryptionTest {
    @Test
    fun encryptAndDecrypt_roundTripsUtf8AndUsesFreshRandomParameters() {
        val plaintext = """{"app":"DarsYar","title":"برنامهٔ مطالعه"}"""
        val password = "رمز امن 123".toCharArray()

        val first = DarsYarBackupEncryption.encrypt(plaintext, password)
        val second = DarsYarBackupEncryption.encrypt(plaintext, password)

        assertTrue(DarsYarBackupEncryption.isEncrypted(first))
        assertEquals(plaintext, DarsYarBackupEncryption.decryptIfEncrypted(first, password))
        assertNotEquals(first, second)
    }

    @Test
    fun decrypt_rejectsWrongPasswordAndModifiedCiphertext() {
        val encrypted = DarsYarBackupEncryption.encrypt("portable backup", "correct horse".toCharArray())

        assertThrows(BackupDecryptionException::class.java) {
            DarsYarBackupEncryption.decryptIfEncrypted(encrypted, "wrong password".toCharArray())
        }

        val ciphertext = Regex("\"ciphertext\":\"([^\"]+)\"")
            .find(encrypted)
            ?.groupValues
            ?.get(1)
            ?: error("Encrypted envelope had no ciphertext.")
        val changedFirstCharacter = if (ciphertext.first() == 'A') 'B' else 'A'
        val modified = encrypted.replace(
            "\"ciphertext\":\"$ciphertext\"",
            "\"ciphertext\":\"$changedFirstCharacter${ciphertext.drop(1)}\"",
        )

        assertThrows(BackupDecryptionException::class.java) {
            DarsYarBackupEncryption.decryptIfEncrypted(modified, "correct horse".toCharArray())
        }
    }

    @Test
    fun decrypt_preservesLegacyPlaintextBackupsAndRequiresPasswordForEncryptedFiles() {
        val legacy = """{"app":"DarsYar","schemaVersion":1}"""
        val encrypted = DarsYarBackupEncryption.encrypt(legacy, "portable password".toCharArray())

        assertFalse(DarsYarBackupEncryption.isEncrypted(legacy))
        assertEquals(legacy, DarsYarBackupEncryption.decryptIfEncrypted(legacy, null))
        assertThrows(BackupPasswordRequiredException::class.java) {
            DarsYarBackupEncryption.decryptIfEncrypted(encrypted, null)
        }
    }

    @Test
    fun decrypt_rejectsUnsupportedEnvelopeAndOversizedEncryptedInput() {
        val encrypted = DarsYarBackupEncryption.encrypt("backup", "password".toCharArray())
        val unsupported = encrypted.replace("\"version\":1", "\"version\":2")

        assertThrows(BackupFormatException::class.java) {
            DarsYarBackupEncryption.decryptIfEncrypted(unsupported, "password".toCharArray())
        }
        assertThrows(BackupFileTooLargeException::class.java) {
            DarsYarBackupEncryption.decryptIfEncrypted(
                " ".repeat(DarsYarBackupEncryption.MAX_ENCRYPTED_BACKUP_BYTES + 1),
                null,
            )
        }
    }
}
