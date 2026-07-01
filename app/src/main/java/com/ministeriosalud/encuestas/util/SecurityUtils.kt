package com.ministeriosalud.encuestas.util

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Genera/recupera la passphrase de SQLCipher cifrada con una clave que vive
 * exclusivamente en Android Keystore (nunca sale del hardware ni se guarda en
 * texto plano en código fuente o SharedPreferences). Regla #10.
 *
 * Patrón: la passphrase real es aleatoria y se cifra con AES/GCM usando una
 * clave del Keystore; solo el blob cifrado (IV + ciphertext) se persiste.
 */
object SecurityUtils {

    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "encuestas_db_passphrase_key"
    private const val PREFS_NAME = "encuestas_security_prefs"
    private const val PREF_KEY_ENCRYPTED_PASSPHRASE = "encrypted_db_passphrase"
    private const val PREF_KEY_IV = "db_passphrase_iv"
    private const val GCM_TAG_LENGTH_BITS = 128
    private const val PASSPHRASE_LENGTH_BYTES = 32

    fun getOrCreateDatabasePassphrase(context: Context): ByteArray {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val keystore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val secretKey = keystore.getKey(KEY_ALIAS, null) as? SecretKey
            ?: generateKeystoreKey()

        val encryptedBase64 = prefs.getString(PREF_KEY_ENCRYPTED_PASSPHRASE, null)
        val ivBase64 = prefs.getString(PREF_KEY_IV, null)

        if (encryptedBase64 != null && ivBase64 != null) {
            return decryptPassphrase(secretKey, encryptedBase64, ivBase64)
        }

        val newPassphrase = ByteArray(PASSPHRASE_LENGTH_BYTES).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val ciphertext = cipher.doFinal(newPassphrase)

        prefs.edit()
            .putString(PREF_KEY_ENCRYPTED_PASSPHRASE, Base64.encodeToString(ciphertext, Base64.NO_WRAP))
            .putString(PREF_KEY_IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .apply()

        return newPassphrase
    }

    private fun decryptPassphrase(secretKey: SecretKey, encryptedBase64: String, ivBase64: String): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val iv = Base64.decode(ivBase64, Base64.NO_WRAP)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
        return cipher.doFinal(Base64.decode(encryptedBase64, Base64.NO_WRAP))
    }

    private fun generateKeystoreKey(): SecretKey {
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private const val TRANSFORMATION =
        "${KeyProperties.KEY_ALGORITHM_AES}/${KeyProperties.BLOCK_MODE_GCM}/${KeyProperties.ENCRYPTION_PADDING_NONE}"
}
