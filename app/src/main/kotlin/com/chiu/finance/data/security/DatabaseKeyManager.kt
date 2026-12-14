package com.chiu.finance.data.security

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Owns the SQLCipher passphrase. The passphrase itself is random; only a wrapped copy is written
 * to app-private no-backup storage. The wrapping key is non-auth-bound so background reminder
 * workers can still open the database.
 */
@Singleton
class DatabaseKeyManager
@Inject
constructor(
  @ApplicationContext private val context: Context,
  private val wrapper: DatabaseKeyWrapper,
) {

  private val keyFile = File(context.noBackupFilesDir, "chiu_db_key.bin")

  @Synchronized
  fun passphrase(): ByteArray {
    if (keyFile.exists()) return decrypt(keyFile.readBytes())
    val raw = ByteArray(PASSPHRASE_BYTES).also { SecureRandom().nextBytes(it) }
    val wrapped = encrypt(raw)
    val temp = File(keyFile.parentFile, "${keyFile.name}.tmp")
    temp.writeBytes(wrapped)
    if (!temp.renameTo(keyFile)) {
      temp.copyTo(keyFile, overwrite = true)
      temp.delete()
    }
    return raw
  }

  /** Test/development reset only. Never call this while the encrypted database still exists. */
  @Synchronized
  internal fun deleteKey() {
    keyFile.delete()
    wrapper.deleteKey()
  }

  private fun encrypt(plain: ByteArray): ByteArray =
    byteArrayOf(FORMAT_VERSION) + wrapper.encrypt(plain)

  private fun decrypt(payload: ByteArray): ByteArray {
    require(payload.size > 1) { "Database key file is truncated" }
    require(payload[0] == FORMAT_VERSION) { "Unsupported database key format" }
    return wrapper.decrypt(payload.copyOfRange(1, payload.size))
  }

  private companion object {
    const val PASSPHRASE_BYTES = 32
    const val FORMAT_VERSION: Byte = 1
  }
}
