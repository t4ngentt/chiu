package com.chiu.finance.data.security

import android.content.Context
import android.database.sqlite.SQLiteDatabase as PlatformSQLiteDatabase
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import net.zetetic.database.sqlcipher.SQLiteDatabase as CipherSQLiteDatabase

/**
 * Converts the pre-SQLCipher `chiu.db` into an encrypted SQLCipher database exactly once. The
 * original file is only removed after the encrypted copy is written successfully.
 */
@Singleton
class DatabaseEncryptionMigrator @Inject constructor() {

  fun migrateIfNeeded(context: Context, passphrase: ByteArray) {
    val databaseFile = context.getDatabasePath(DATABASE_NAME)
    val parent = databaseFile.parentFile ?: throw IOException("Database directory missing")
    val backupFile = File(parent, "$DATABASE_NAME.plaintext.bak")

    // Recover a previous attempt that moved the original aside but died before installing the
    // encrypted copy. The backup is only removed after a complete, verified migration.
    if (backupFile.exists() && !databaseFile.exists()) {
      if (!backupFile.renameTo(databaseFile)) {
        throw IOException("Could not restore the plaintext database backup")
      }
    }

    if (!databaseFile.exists() || !isPlaintext(databaseFile)) {
      // If the encrypted database is already installed, any leftover plaintext backup is a
      // leak and must not survive the next launch.
      if (databaseFile.exists()) backupFile.delete()
      return
    }

    loadSqlCipher()
    val encryptedFile = File(parent, "$DATABASE_NAME.encrypted")
    encryptedFile.delete()
    File(parent, "$DATABASE_NAME.encrypted-wal").delete()
    File(parent, "$DATABASE_NAME.encrypted-shm").delete()

    try {
      val version = checkpointAndReadVersion(databaseFile)
      val encrypted =
        CipherSQLiteDatabase.openOrCreateDatabase(encryptedFile, passphrase, null, null, null)
      try {
        val attach = encrypted.compileStatement("ATTACH DATABASE ? AS plaintext KEY ''")
        try {
          attach.bindString(1, databaseFile.absolutePath)
          attach.execute()
        } finally {
          attach.close()
        }
        encrypted.rawExecSQL("SELECT sqlcipher_export('main', 'plaintext')")
        encrypted.rawExecSQL("DETACH DATABASE plaintext")
        encrypted.rawExecSQL("PRAGMA wal_checkpoint(TRUNCATE)")
        encrypted.version = version
      } finally {
        encrypted.close()
      }
      File(parent, "$DATABASE_NAME.encrypted-wal").delete()
      File(parent, "$DATABASE_NAME.encrypted-shm").delete()

      if (!encryptedFile.exists() || encryptedFile.length() == 0L) {
        throw IOException("Encrypted database was not written")
      }

      // Move, never delete, the original until the encrypted copy is in place. If anything
      // fails in between, the plaintext database is restored and the app can retry.
      backupFile.delete()
      if (!databaseFile.renameTo(backupFile)) {
        throw IOException("Could not move the plaintext database aside")
      }
      File(parent, "$DATABASE_NAME-wal").delete()
      File(parent, "$DATABASE_NAME-shm").delete()
      if (!encryptedFile.renameTo(databaseFile)) {
        backupFile.renameTo(databaseFile)
        throw IOException("Could not move encrypted database into place")
      }
      backupFile.delete()
    } catch (error: Exception) {
      encryptedFile.delete()
      throw error
    }
  }

  private fun checkpointAndReadVersion(file: File): Int {
    val plain =
      PlatformSQLiteDatabase.openDatabase(
        file.absolutePath,
        null,
        PlatformSQLiteDatabase.OPEN_READWRITE,
      )
    try {
      plain.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { cursor ->
        if (cursor.moveToFirst() && cursor.getInt(0) != 0) {
          throw IOException("Could not checkpoint the plaintext database")
        }
      }
      return plain.version
    } finally {
      plain.close()
    }
  }

  private fun loadSqlCipher() {
    synchronized(this) {
      if (!loaded) {
        System.loadLibrary("sqlcipher")
        loaded = true
      }
    }
  }

  companion object {
    const val DATABASE_NAME = "chiu.db"

    fun isPlaintext(file: File): Boolean {
      if (!file.exists() || file.length() < SQLITE_HEADER.size) return false
      val header = ByteArray(SQLITE_HEADER.size)
      FileInputStream(file).use { input ->
        var offset = 0
        while (offset < header.size) {
          val read = input.read(header, offset, header.size - offset)
          if (read <= 0) return false
          offset += read
        }
      }
      return header.contentEquals(SQLITE_HEADER)
    }

    private val SQLITE_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.ISO_8859_1)
    @Volatile private var loaded = false
  }
}
