package com.mzarmehi1390.darsyar.data

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DarsYarBackupProtection @Inject constructor(
    private val passwordVault: BackupPasswordVault,
) {
    fun hasPassword(): Boolean = passwordVault.hasPassword()

    fun setPassword(password: String) {
        val chars = password.toCharArray()
        try {
            passwordVault.storePassword(chars)
        } finally {
            chars.fill('\u0000')
        }
    }

    fun clearPassword() = passwordVault.clearPassword()

    fun encryptForExport(plaintext: String): String {
        val password = passwordVault.readPassword() ?: return plaintext
        return try {
            DarsYarBackupEncryption.encrypt(plaintext, password)
        } finally {
            password.fill('\u0000')
        }
    }

    fun isEncryptedBackup(raw: String): Boolean = DarsYarBackupEncryption.isEncrypted(raw)

    fun decryptForImport(raw: String, password: String? = null): String {
        val chars = password?.toCharArray()
        return try {
            DarsYarBackupEncryption.decryptIfEncrypted(raw, chars)
        } finally {
            chars?.fill('\u0000')
        }
    }
}
