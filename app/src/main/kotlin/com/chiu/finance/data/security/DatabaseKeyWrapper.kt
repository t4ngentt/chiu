package com.chiu.finance.data.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Encrypts/decrypts the random SQLCipher passphrase with an app-private wrapping key. */
interface DatabaseKeyWrapper {
  fun encrypt(plain: ByteArray): ByteArray

  fun decrypt(payload: ByteArray): ByteArray

  fun deleteKey()
}

class KeystoreKeyWrapper : DatabaseKeyWrapper {

  override fun encrypt(plain: ByteArray): ByteArray {
    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, wrappingKey())
    return cipher.iv + cipher.doFinal(plain)
  }

  override fun decrypt(payload: ByteArray): ByteArray {
    require(payload.size > IV_BYTES) { "Wrapped database key is truncated" }
    val iv = payload.copyOfRange(0, IV_BYTES)
    val ciphertext = payload.copyOfRange(IV_BYTES, payload.size)
    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.DECRYPT_MODE, wrappingKey(), GCMParameterSpec(128, iv))
    return cipher.doFinal(ciphertext)
  }

  override fun deleteKey() {
    runCatching { keyStore().deleteEntry(KEY_ALIAS) }
  }

  private fun wrappingKey(): SecretKey {
    val store = keyStore()
    (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let {
      return it
    }
    val generator =
      KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
    generator.init(
      KeyGenParameterSpec.Builder(
          KEY_ALIAS,
          KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(256)
        .setUserAuthenticationRequired(false)
        .build()
    )
    return generator.generateKey()
  }

  private fun keyStore(): KeyStore =
    KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

  private companion object {
    const val ANDROID_KEYSTORE = "AndroidKeyStore"
    const val KEY_ALIAS = "chiu_database_wrap"
    const val TRANSFORMATION = "AES/GCM/NoPadding"
    const val IV_BYTES = 12
  }
}
