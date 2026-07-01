package com.ministeriosalud.encuestas.util

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hash local del PIN de cada encuestador (regla: nunca se guarda el PIN en
 * texto plano). No es autenticación de servidor — es solo el candado local
 * para elegir "quién soy" en Gestor de encuestadores (ver memoria de
 * decisiones del proyecto). PBKDF2 con sal aleatoria por usuario, mismo
 * enfoque que usa Android para el PIN de desbloqueo del propio celular.
 */
object PinUtils {
    private const val ITERACIONES = 120_000
    private const val LONGITUD_CLAVE_BITS = 256
    private const val ALGORITMO = "PBKDF2WithHmacSHA256"
    private const val LONGITUD_SALT_BYTES = 16

    fun generarSalt(): String {
        val salt = ByteArray(LONGITUD_SALT_BYTES)
        SecureRandom().nextBytes(salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun hashPin(pin: String, saltBase64: String): String {
        val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERACIONES, LONGITUD_CLAVE_BITS)
        val factory = SecretKeyFactory.getInstance(ALGORITMO)
        val hash = factory.generateSecret(spec).encoded
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    fun verificarPin(pin: String, saltBase64: String, hashEsperadoBase64: String): Boolean {
        val hashCalculado = Base64.decode(hashPin(pin, saltBase64), Base64.NO_WRAP)
        val hashEsperado = Base64.decode(hashEsperadoBase64, Base64.NO_WRAP)
        return MessageDigest.isEqual(hashCalculado, hashEsperado)
    }
}
