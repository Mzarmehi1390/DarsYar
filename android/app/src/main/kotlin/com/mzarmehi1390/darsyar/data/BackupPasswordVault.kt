package com.mzarmehi1390.darsyar.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/** Stores the password needed by unattended backups, encrypted by an on-device Keystore key. */
@Singleton
class BackupPasswordVault @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val passwordFile = File(context.noBackupFilesDir, PASSWORD_FILE_NAME)

    @Synchronized
    fun hasPassword(): Boolean = hasStoredPasswordFile()

    @Synchronized
    fun storePassword(password: CharArray) {
        require(password.isNotEmpty())
        val plaintext = encodePassword(password)
        var encrypted: ByteArray? = null
        var contents: ByteArray? = null
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            cipher.updateAAD(VAULT_AAD)
            val encryptedPassword = cipher.doFinal(plaintext)
            encrypted = encryptedPassword
            val iv = cipher.iv
            val vaultContents = ByteArray(1 + iv.size + encryptedPassword.size)
            contents = vaultContents
            vaultContents[0] = VAULT_VERSION
            iv.copyInto(vaultContents, destinationOffset = 1)
            encryptedPassword.copyInto(vaultContents, destinationOffset = 1 + iv.size)
            writeAtomically(vaultContents)
        } catch (exception: GeneralSecurityException) {
            throw BackupPasswordVaultException(exception)
        } finally {
            plaintext.fill(0)
            encrypted?.fill(0)
            contents?.fill(0)
        }
    }

    @Synchronized
    fun readPassword(): CharArray? {
        if (!hasStoredPasswordFile()) return null
        val atomicFile = AtomicFile(passwordFile)
        val contents = try {
            atomicFile.openRead().use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(512)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (output.size() + count > MAX_VAULT_FILE_BYTES) {
                        throw BackupPasswordVaultException()
                    }
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
        } catch (exception: BackupPasswordVaultException) {
            throw exception
        } catch (exception: Exception) {
            throw BackupPasswordVaultException(exception)
        }
        if (contents.size !in MIN_VAULT_FILE_BYTES..MAX_VAULT_FILE_BYTES ||
            contents[0] != VAULT_VERSION
        ) {
            contents.fill(0)
            throw BackupPasswordVaultException()
        }

        val nonce = contents.copyOfRange(1, 1 + NONCE_BYTES)
        val encrypted = contents.copyOfRange(1 + NONCE_BYTES, contents.size)
        var plaintext: ByteArray? = null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getExistingKey(), GCMParameterSpec(AUTH_TAG_BITS, nonce))
            cipher.updateAAD(VAULT_AAD)
            plaintext = cipher.doFinal(encrypted)
            decodePassword(plaintext)
        } catch (exception: BackupPasswordVaultException) {
            throw exception
        } catch (exception: Exception) {
            throw BackupPasswordVaultException(exception)
        } finally {
            contents.fill(0)
            nonce.fill(0)
            encrypted.fill(0)
            plaintext?.fill(0)
        }
    }

    @Synchronized
    fun clearPassword() {
        // Remove the wrapper key first so a deletion failure never leaves a
        // configured vault that can silently fall back to plaintext exports.
        try {
            loadKeyStore().deleteEntry(KEY_ALIAS)
        } catch (exception: GeneralSecurityException) {
            throw BackupPasswordVaultException(exception)
        }
        AtomicFile(passwordFile).delete()
        if (passwordFile.exists()) throw BackupPasswordVaultException()
    }

    private fun writeAtomically(contents: ByteArray) {
        val atomicFile = AtomicFile(passwordFile)
        val output = atomicFile.startWrite()
        try {
            output.write(contents)
            atomicFile.finishWrite(output)
        } catch (exception: Exception) {
            atomicFile.failWrite(output)
            throw BackupPasswordVaultException(exception)
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = loadKeyStore()
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private fun getExistingKey(): SecretKey =
        (loadKeyStore().getKey(KEY_ALIAS, null) as? SecretKey)
            ?: throw BackupPasswordVaultException()

    private fun loadKeyStore(): KeyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }

    private fun hasStoredPasswordFile(): Boolean =
        passwordFile.exists() || File("${passwordFile.path}.bak").exists()

    private fun encodePassword(password: CharArray): ByteArray {
        val encoded = try {
            StandardCharsets.UTF_8.newEncoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .encode(CharBuffer.wrap(password))
        } catch (exception: CharacterCodingException) {
            throw BackupPasswordVaultException(exception)
        }
        return try {
            ByteArray(encoded.remaining()).also(encoded::get)
        } finally {
            if (encoded.hasArray()) encoded.array().fill(0)
        }
    }

    private fun decodePassword(plaintext: ByteArray): CharArray = try {
        StandardCharsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(plaintext))
            .toString()
            .toCharArray()
    } catch (exception: CharacterCodingException) {
        throw BackupPasswordVaultException(exception)
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "com.mzarmehi1390.darsyar.backup-password"
        const val PASSWORD_FILE_NAME = "backup-password.enc"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val VAULT_VERSION: Byte = 1
        const val AUTH_TAG_BITS = 128
        const val NONCE_BYTES = 12
        const val MIN_VAULT_FILE_BYTES = 1 + NONCE_BYTES + 16
        const val MAX_VAULT_FILE_BYTES = 4 * 1024
        val VAULT_AAD = "DarsYar backup password vault v1".toByteArray(StandardCharsets.UTF_8)
    }
}

internal class BackupPasswordVaultException(cause: Throwable? = null) :
    IllegalStateException("The saved backup password could not be accessed securely.", cause)
