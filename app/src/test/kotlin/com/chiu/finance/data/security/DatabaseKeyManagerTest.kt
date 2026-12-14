package com.chiu.finance.data.security

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DatabaseKeyManagerTest {

  private val context = ApplicationProvider.getApplicationContext<Context>()

  @Test
  fun the_same_wrapped_passphrase_survives_a_new_manager_instance() {
    val wrapper = FakeDatabaseKeyWrapper()
    val first = DatabaseKeyManager(context, wrapper)
    first.deleteKey()

    val passphrase = first.passphrase()
    val second = DatabaseKeyManager(context, wrapper).passphrase()

    assertTrue(passphrase.contentEquals(second))
    assertEquals(32, passphrase.size)

    val keyFile = File(context.noBackupFilesDir, "chiu_db_key.bin")
    assertTrue(keyFile.exists())
    assertFalse(keyFile.readBytes().contentEquals(passphrase))

    first.deleteKey()
  }

  @Test
  fun plaintext_detection_checks_the_sqlite_header() {
    val dir = File(context.cacheDir, "migrator-test").apply { mkdirs() }
    val plain = File(dir, "plain.db").apply {
      writeBytes("SQLite format 3\u0000".toByteArray(Charsets.ISO_8859_1) + ByteArray(32))
    }
    val encrypted = File(dir, "encrypted.db").apply { writeBytes(ByteArray(32) { 7 }) }

    assertTrue(DatabaseEncryptionMigrator.isPlaintext(plain))
    assertFalse(DatabaseEncryptionMigrator.isPlaintext(encrypted))
    assertFalse(DatabaseEncryptionMigrator.isPlaintext(File(dir, "missing.db")))
  }
}
