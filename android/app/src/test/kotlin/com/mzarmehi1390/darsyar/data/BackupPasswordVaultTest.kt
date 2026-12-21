package com.mzarmehi1390.darsyar.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BackupPasswordVaultTest {
    @Test
    fun interruptedAtomicWriteDoesNotDisableEncryptionOrAllowPlaintextFallback() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val passwordFile = File(context.noBackupFilesDir, "backup-password.enc")
        val backupFile = File("${passwordFile.path}.bak")
        passwordFile.delete()
        backupFile.delete()
        File("${passwordFile.path}.new").delete()
        backupFile.writeBytes(byteArrayOf(1))
        val vault = BackupPasswordVault(context)

        assertTrue(vault.hasPassword())
        assertThrows(BackupPasswordVaultException::class.java) {
            vault.readPassword()
        }
        assertTrue(vault.hasPassword())
    }
}
