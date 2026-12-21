package com.mzarmehi1390.darsyar.data

import android.util.Base64
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Portable password-based encryption for backup files. */
internal object DarsYarBackupEncryption {
    const val MAX_ENCRYPTED_BACKUP_BYTES = 15 * 1024 * 1024

    private const val FORMAT = "darsyar-encrypted-backup"
    private const val FORMAT_VERSION = 1
    private const val KDF_NAME = "PBKDF2-HMAC-SHA256"
    private const val KDF_ITERATIONS = 600_000
    private const val SALT_BYTES = 16
    private const val NONCE_BYTES = 12
    private const val AUTH_TAG_BITS = 128
    private const val AUTH_TAG_BYTES = AUTH_TAG_BITS / 8
    private val json = Json
    private val random = SecureRandom()
    private val associatedData = "$FORMAT:$FORMAT_VERSION:$KDF_NAME:$KDF_ITERATIONS"
        .toByteArray(StandardCharsets.UTF_8)

    fun isEncrypted(raw: String): Boolean = try {
        val root = json.parseToJsonElement(raw).jsonObject
        root["format"]?.jsonPrimitive?.content == FORMAT
    } catch (_: Exception) {
        false
    }

    fun encrypt(plaintext: String, password: CharArray): String {
        require(password.isNotEmpty()) { "A backup password is required." }
        DarsYarBackupCodec.validateExportSize(plaintext)

        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val nonce = ByteArray(NONCE_BYTES).also(random::nextBytes)
        var key: ByteArray? = null
        var plaintextBytes: ByteArray? = null
        var ciphertext: ByteArray? = null
        return try {
            val derivedKey = deriveKey(password, salt)
            key = derivedKey
            val encodedPlaintext = plaintext.toByteArray(StandardCharsets.UTF_8)
            plaintextBytes = encodedPlaintext
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.ENCRYPT_MODE,
                SecretKeySpec(derivedKey, "AES"),
                GCMParameterSpec(AUTH_TAG_BITS, nonce),
            )
            cipher.updateAAD(associatedData)
            val encryptedBytes = cipher.doFinal(encodedPlaintext)
            ciphertext = encryptedBytes
            buildJsonObject {
                put("format", JsonPrimitive(FORMAT))
                put("version", JsonPrimitive(FORMAT_VERSION))
                put("kdf", JsonPrimitive(KDF_NAME))
                put("iterations", JsonPrimitive(KDF_ITERATIONS))
                put("salt", JsonPrimitive(Base64.encodeToString(salt, Base64.NO_WRAP)))
                put("nonce", JsonPrimitive(Base64.encodeToString(nonce, Base64.NO_WRAP)))
                put("ciphertext", JsonPrimitive(Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)))
            }.toString().also { envelope ->
                if (envelope.toByteArray(StandardCharsets.UTF_8).size > MAX_ENCRYPTED_BACKUP_BYTES) {
                    throw BackupFileTooLargeException(MAX_ENCRYPTED_BACKUP_BYTES)
                }
            }
        } catch (exception: GeneralSecurityException) {
            throw BackupEncryptionException("Backup encryption could not be completed.", exception)
        } finally {
            salt.fill(0)
            nonce.fill(0)
            key?.fill(0)
            plaintextBytes?.fill(0)
            ciphertext?.fill(0)
        }
    }

    /** Decrypts this app's envelope, or returns a validated-size legacy JSON file unchanged. */
    fun decryptIfEncrypted(raw: String, password: CharArray?): String {
        val rawBytes = raw.toByteArray(StandardCharsets.UTF_8)
        val rawSize = rawBytes.size
        rawBytes.fill(0)
        if (rawSize > MAX_ENCRYPTED_BACKUP_BYTES) {
            throw BackupFileTooLargeException(MAX_ENCRYPTED_BACKUP_BYTES)
        }
        val root = try {
            json.parseToJsonElement(raw).jsonObject
        } catch (_: Exception) {
            DarsYarBackupCodec.validateExportSize(raw)
            return raw
        }
        val format = root["format"]?.let { element ->
            (element as? JsonPrimitive)?.takeIf(JsonPrimitive::isString)?.content
        }
        if (format != FORMAT) {
            DarsYarBackupCodec.validateExportSize(raw)
            return raw
        }
        val suppliedPassword = password?.takeIf(CharArray::isNotEmpty)
            ?: throw BackupPasswordRequiredException()
        validateEnvelopeHeader(root)

        val salt = decodeBinary(root.requiredString("salt"), "salt")
        val nonce = decodeBinary(root.requiredString("nonce"), "nonce")
        val ciphertext = decodeBinary(root.requiredString("ciphertext"), "ciphertext")
        var key: ByteArray? = null
        var plaintextBytes: ByteArray? = null
        return try {
            if (salt.size != SALT_BYTES || nonce.size != NONCE_BYTES ||
                ciphertext.size !in AUTH_TAG_BYTES..(DarsYarBackupCodec.MAX_BACKUP_BYTES + AUTH_TAG_BYTES)
            ) {
                throw BackupFormatException("Invalid encrypted backup envelope.")
            }
            val derivedKey = deriveKey(suppliedPassword, salt)
            key = derivedKey
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                SecretKeySpec(derivedKey, "AES"),
                GCMParameterSpec(AUTH_TAG_BITS, nonce),
            )
            cipher.updateAAD(associatedData)
            val decryptedBytes = cipher.doFinal(ciphertext)
            plaintextBytes = decryptedBytes
            if (decryptedBytes.size > DarsYarBackupCodec.MAX_BACKUP_BYTES) {
                throw BackupPayloadTooLargeException(DarsYarBackupCodec.MAX_BACKUP_BYTES)
            }
            val plaintext = decodeUtf8(decryptedBytes)
            DarsYarBackupCodec.validateExportSize(plaintext)
            plaintext
        } catch (exception: BackupFormatException) {
            throw exception
        } catch (exception: BackupPayloadTooLargeException) {
            throw exception
        } catch (exception: GeneralSecurityException) {
            throw BackupDecryptionException(exception)
        } finally {
            key?.fill(0)
            salt.fill(0)
            nonce.fill(0)
            ciphertext.fill(0)
            plaintextBytes?.fill(0)
        }
    }

    private fun validateEnvelopeHeader(root: JsonObject) {
        val version = root["version"]?.jsonPrimitive?.intOrNull
        val iterations = root["iterations"]?.jsonPrimitive?.intOrNull
        if (version != FORMAT_VERSION ||
            root.requiredString("kdf") != KDF_NAME ||
            iterations != KDF_ITERATIONS
        ) {
            throw BackupFormatException("Unsupported encrypted backup format.")
        }
    }

    private fun decodeBinary(value: String, field: String): ByteArray = try {
        Base64.decode(value, Base64.DEFAULT)
    } catch (exception: IllegalArgumentException) {
        throw BackupFormatException("Invalid encrypted backup $field.", exception)
    }

    private fun decodeUtf8(bytes: ByteArray): String = try {
        StandardCharsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes))
            .toString()
    } catch (exception: CharacterCodingException) {
        throw BackupFormatException("Decrypted backup is not valid UTF-8.", exception)
    }

    /** PBKDF2-HMAC-SHA256 implemented with Android's broadly available HMAC provider. */
    private fun deriveKey(password: CharArray, salt: ByteArray): ByteArray {
        val encodedPassword = try {
            StandardCharsets.UTF_8.newEncoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .encode(CharBuffer.wrap(password))
        } catch (exception: CharacterCodingException) {
            throw BackupEncryptionException("Backup password contains invalid characters.", exception)
        }
        val passwordBytes = ByteArray(encodedPassword.remaining()).also(encodedPassword::get)
        val block = ByteArray(salt.size + Int.SIZE_BYTES)
        salt.copyInto(block)
        block[block.lastIndex] = 1
        var previous: ByteArray? = null
        var derived: ByteArray? = null
        try {
            val mac = try {
                Mac.getInstance("HmacSHA256").apply {
                    init(SecretKeySpec(passwordBytes, "HmacSHA256"))
                }
            } catch (exception: GeneralSecurityException) {
                throw BackupEncryptionException("Backup key derivation could not be completed.", exception)
            }

            val first = mac.doFinal(block)
            previous = first
            val key = first.copyOf()
            derived = key
            repeat(KDF_ITERATIONS - 1) {
                val prior = checkNotNull(previous)
                val next = mac.doFinal(prior)
                for (index in key.indices) {
                    key[index] = (key[index].toInt() xor next[index].toInt()).toByte()
                }
                prior.fill(0)
                previous = next
            }
            derived = null
            return key
        } finally {
            if (encodedPassword.hasArray()) encodedPassword.array().fill(0)
            passwordBytes.fill(0)
            block.fill(0)
            previous?.fill(0)
            derived?.fill(0)
        }
    }

    private fun JsonObject.requiredString(key: String): String =
        this[key]?.jsonPrimitive?.takeIf(JsonPrimitive::isString)?.content
            ?: throw BackupFormatException("Invalid encrypted backup envelope.")
}

class BackupPasswordRequiredException : IllegalArgumentException("This backup requires its password.")

class BackupDecryptionException(cause: Throwable? = null) :
    IllegalArgumentException("The password is incorrect or the encrypted backup is damaged.", cause)

class BackupEncryptionException(message: String, cause: Throwable? = null) :
    IllegalStateException(message, cause)
