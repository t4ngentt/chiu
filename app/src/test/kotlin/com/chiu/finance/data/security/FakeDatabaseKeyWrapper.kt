package com.chiu.finance.data.security

import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class FakeDatabaseKeyWrapper : DatabaseKeyWrapper {

  private val key: SecretKey =
    KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

  override fun encrypt(plain: ByteArray): ByteArray {
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, key)
    return cipher.iv + cipher.doFinal(plain)
  }

  override fun decrypt(payload: ByteArray): ByteArray {
    val iv = payload.copyOfRange(0, 12)
    val ciphertext = payload.copyOfRange(12, payload.size)
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
    return cipher.doFinal(ciphertext)
  }

  override fun deleteKey() = Unit
}
