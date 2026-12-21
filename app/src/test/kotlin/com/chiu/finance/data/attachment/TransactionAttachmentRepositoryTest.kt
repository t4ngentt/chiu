package com.chiu.finance.data.attachment

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.chiu.finance.data.ChiuDatabase
import com.chiu.finance.domain.attachment.AttachmentError
import com.chiu.finance.domain.attachment.AttachmentLimits
import com.chiu.finance.domain.attachment.AttachmentStageResult
import com.chiu.finance.domain.attachment.StagedAttachment
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TransactionAttachmentRepositoryTest {

  private lateinit var context: Context
  private lateinit var database: ChiuDatabase
  private lateinit var repository: RoomTransactionAttachmentRepository
  private val reader = FakeAttachmentSourceReader()
  private val root: File
    get() = File(context.filesDir, "attachments")

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    root.deleteRecursively()
    database =
      Room.inMemoryDatabaseBuilder(context, ChiuDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    repository =
      RoomTransactionAttachmentRepository(
        context,
        database.attachmentDao(),
        database.transactionDao(),
        database,
        reader,
      )
  }

  @After
  fun tearDown() {
    database.close()
    root.deleteRecursively()
  }

  @Test
  fun stage_accepts_jpeg_png_webp_and_pdf_and_discard_removes_files() = runBlocking {
    listOf("image/jpeg", "image/png", "image/webp", "application/pdf").forEachIndexed { index, mime ->
      val uri = "content://test/file-$index"
      reader.sources[uri] =
        AttachmentSource("file-$index", mime, { ByteArrayInputStream(ByteArray(16) { 1 }) })

      val result = repository.stage("tx", uri)

      assertTrue("Expected success for $mime, was $result", result is AttachmentStageResult.Success)
      val staged = (result as AttachmentStageResult.Success).attachment
      assertEquals(mime, staged.mimeType)
      assertEquals("file-$index", staged.displayName)
      assertEquals(16L, staged.sizeBytes)
      assertTrue(File(root, staged.fileName).exists())

      repository.discardStaged(listOf(staged))
      assertFalse(File(root, staged.fileName).exists())
    }
  }

  @Test
  fun stage_rejects_unsupported_empty_oversized_and_unreadable_files() = runBlocking {
    reader.sources["gif"] = AttachmentSource("a.gif", "image/gif", { ByteArrayInputStream(byteArrayOf(1)) })
    assertEquals(
      AttachmentStageResult.Failure(AttachmentError.UnsupportedType),
      repository.stage("tx", "gif"),
    )

    reader.sources["empty"] = AttachmentSource("a.png", "image/png", { ByteArrayInputStream(ByteArray(0)) })
    assertEquals(AttachmentStageResult.Failure(AttachmentError.Empty), repository.stage("tx", "empty"))

    val tooBig = ByteArray((AttachmentLimits.MAX_BYTES + 1).toInt())
    reader.sources["big"] = AttachmentSource("big.pdf", "application/pdf", { ByteArrayInputStream(tooBig) })
    assertEquals(AttachmentStageResult.Failure(AttachmentError.TooLarge), repository.stage("tx", "big"))

    reader.sources["missing"] = AttachmentSource("missing.pdf", "application/pdf", { null })
    assertEquals(AttachmentStageResult.Failure(AttachmentError.ReadFailed), repository.stage("tx", "missing"))

    reader.sources["throws"] =
      AttachmentSource("throws.png", "image/png", { throw IOException("boom") })
    assertEquals(AttachmentStageResult.Failure(AttachmentError.ReadFailed), repository.stage("tx", "throws"))

    assertTrue(readerUnknownReturnsNull())
    assertEquals(
      AttachmentStageResult.Failure(AttachmentError.ReadFailed),
      repository.stage("tx", "unknown"),
    )
    assertTrue(root.walkTopDown().filter { it.isFile }.toList().isEmpty())
  }

  private fun readerUnknownReturnsNull(): Boolean = reader.open("unknown") == null

  @Test
  fun stage_falls_back_to_extension_when_mime_type_is_missing() = runBlocking {
    reader.sources["ext"] = AttachmentSource("receipt.PDF", null, { ByteArrayInputStream(byteArrayOf(1, 2)) })

    val result = repository.stage("tx", "ext") as AttachmentStageResult.Success

    assertEquals("application/pdf", result.attachment.mimeType)
  }

  @Test
  fun commit_moves_files_inserts_metadata_and_observes_oldest_first() = runBlocking {
    val first = stage("tx", "first.png", "image/png", "first.png")
    val second = stage("tx", "second.pdf", "application/pdf", "second.pdf")

    repository.commit("tx", listOf(first, second), emptyList())

    val rows = repository.observeForTransaction("tx").first()
    assertEquals(listOf("first.png", "second.pdf"), rows.map { it.displayName })
    assertEquals("tx/${first.id}", rows.first().storedFileName)
    assertFalse(File(root, first.fileName).exists())
    assertTrue(File(root, rows.first().storedFileName).exists())
  }

  @Test
  fun commit_deletes_removed_attachments_and_keeps_new_ones() = runBlocking {
    val old = stage("tx", "old.png", "image/png", "old.png")
    repository.commit("tx", listOf(old), emptyList())
    val committed = repository.observeForTransaction("tx").first().single()
    val new = stage("tx", "new.webp", "image/webp", "new.webp")

    repository.commit("tx", listOf(new), listOf(committed.id))

    val rows = repository.observeForTransaction("tx").first()
    assertEquals(listOf("new.webp"), rows.map { it.displayName })
    assertFalse(File(root, committed.storedFileName).exists())
    assertTrue(File(root, rows.single().storedFileName).exists())
  }

  @Test
  fun commit_rejects_more_than_five_attachments() = runBlocking {
    val staged = mutableListOf<StagedAttachment>()
    repeat(AttachmentLimits.MAX_PER_TRANSACTION) { index ->
      val uri = "content://test/$index"
      reader.sources[uri] =
        AttachmentSource("file-$index.png", "image/png", { ByteArrayInputStream(byteArrayOf(1)) })
      staged += (repository.stage("tx", uri) as AttachmentStageResult.Success).attachment
    }
    repository.commit("tx", staged, emptyList())
    val extra = stage("tx", "extra.png", "image/png", "extra.png")

    val failure = runCatching { repository.commit("tx", listOf(extra), emptyList()) }.exceptionOrNull()

    assertTrue(failure is IllegalStateException)
    assertEquals(5, repository.observeForTransaction("tx").first().size)
  }

  @Test
  fun deleting_a_transaction_attachments_removes_rows_and_files() = runBlocking {
    val staged = stage("tx", "a.png", "image/png", "a.png")
    repository.commit("tx", listOf(staged), emptyList())
    val committed = repository.observeForTransaction("tx").first().single()

    repository.deleteForTransaction("tx")

    assertTrue(repository.observeForTransaction("tx").first().isEmpty())
    assertFalse(File(root, committed.storedFileName).exists())
  }

  @Test
  fun discard_staging_removes_an_abandoned_transaction_directory() = runBlocking {
    val staged = stage("tx", "abandoned.png", "image/png", "abandoned.png")
    assertTrue(File(root, staged.fileName).exists())

    repository.discardStaging("tx")

    assertFalse(File(root, staged.fileName).exists())
    assertFalse(File(root, "staging/tx").exists())
  }

  @Test
  fun cleanup_removes_staging_and_orphan_files_but_keeps_valid_attachments() = runBlocking {
    database.transactionDao().upsert(
      com.chiu.finance.data.transaction.TransactionEntity(
        id = "tx",
        accountId = "bank",
        categoryId = null,
        amountMinorUnits = 100,
        type = "EXPENSE",
        dateEpochDay = 20_000,
        note = null,
        merchant = null,
      )
    )
    val validStaged = stage("tx", "valid.png", "image/png", "valid.png")
    repository.commit("tx", listOf(validStaged), emptyList())
    val valid = repository.observeForTransaction("tx").first().single()
    val orphanStaged = stage("ghost", "ghost.png", "image/png", "ghost.png")
    // Stage for a transaction that does not exist and leave staging behind too.
    val leftoverStaging = stage("tx", "leftover.png", "image/png", "leftover.png")
    val unreferenced = File(root, "tx/unreferenced.bin").apply {
      parentFile?.mkdirs()
      writeBytes(byteArrayOf(1, 2, 3))
    }

    repository.cleanupOnStart()

    val rows = repository.observeForTransaction("tx").first()
    assertEquals(listOf(valid.id), rows.map { it.id })
    assertTrue(File(root, valid.storedFileName).exists())
    assertFalse(File(root, leftoverStaging.fileName).exists())
    assertFalse(File(root, orphanStaged.fileName).exists())
    assertFalse(unreferenced.exists())
  }

  private suspend fun stage(
    transactionId: String,
    uriSuffix: String,
    mime: String,
    displayName: String,
  ): StagedAttachment {
    val uri = "content://test/$uriSuffix"
    reader.sources[uri] =
      AttachmentSource(displayName, mime, { ByteArrayInputStream(byteArrayOf(1, 2, 3)) })
    val result = repository.stage(transactionId, uri)
    assertTrue("Expected stage success, was $result", result is AttachmentStageResult.Success)
    return (result as AttachmentStageResult.Success).attachment
  }

  private class FakeAttachmentSourceReader : AttachmentSourceReader {
    val sources = mutableMapOf<String, AttachmentSource?>()

    override fun open(uri: String): AttachmentSource? = sources[uri]
  }
}
