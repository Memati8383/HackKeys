package dev.hackkeys.core

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Device-bound encrypted backup. The AES-256 key never leaves Android Keystore,
 * so the file can only be read back on this device by this app. File layout:
 * magic "HKB1" + 12-byte IV + GCM ciphertext (16-byte tag included).
 */
object BackupCrypto {
    private const val ALIAS = "hackkeys_backup_v1"
    private const val MAGIC = "HKB1"
    private const val IV_SIZE = 12
    private const val TAG_BITS = 128

    fun isEncrypted(bytes: ByteArray): Boolean =
        bytes.size > MAGIC.length + IV_SIZE && String(bytes, 0, MAGIC.length, Charsets.ISO_8859_1) == MAGIC

    fun encrypt(plain: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val iv = cipher.iv
        require(iv.size == IV_SIZE) { "Unexpected IV length" }
        val ciphertext = cipher.doFinal(plain)
        return MAGIC.toByteArray(Charsets.ISO_8859_1) + iv + ciphertext
    }

    fun decrypt(data: ByteArray): ByteArray {
        require(isEncrypted(data)) { "Not an encrypted backup" }
        val iv = data.copyOfRange(MAGIC.length, MAGIC.length + IV_SIZE)
        val ciphertext = data.copyOfRange(MAGIC.length + IV_SIZE, data.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(TAG_BITS, iv))
        return cipher.doFinal(ciphertext)
    }

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }
}
