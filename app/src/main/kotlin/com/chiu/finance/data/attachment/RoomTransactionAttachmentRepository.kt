package com.chiu.finance.data.attachment

import android.content.Context
import androidx.room.withTransaction
import com.chiu.finance.core.id.UuidV7
import com.chiu.finance.data.ChiuDatabase
import com.chiu.finance.data.transaction.TransactionDao
import com.chiu.finance.domain.attachment.AttachmentError
import com.chiu.finance.domain.attachment.AttachmentLimits
import com.chiu.finance.domain.attachment.AttachmentRepository
import com.chiu.finance.domain.attachment.AttachmentStageResult
import com.chiu.finance.domain.attachment.StagedAttachment
import com.chiu.finance.domain.attachment.TransactionAttachment
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class RoomTransactionAttachmentRepository
@Inject
constructor(
  @ApplicationContext private val context: Context,
  private val dao: TransactionAttachmentDao,
  private val transactionDao: TransactionDao,
  private val database: ChiuDatabase,
  private val sourceReader: AttachmentSourceReader,
) : AttachmentRepository {

  private val attachmentsRoot: File
    get() = File(context.filesDir, "attachments")

  override fun observeForTransaction(transactionId: String): Flow<List<TransactionAttachment>> =
    dao.observeForTransaction(transactionId).map { rows -> rows.map { it.toDomain() } }

  override suspend fun stage(transactionId: String, uri: String): AttachmentStageResult =
    withContext(Dispatchers.IO) {
      val source = runCatching { sourceReader.open(uri) }.getOrNull()
        ?: return@withContext AttachmentStageResult.Failure(AttachmentError.ReadFailed)
      val displayName =
        source.displayName?.trim()?.take(120)?.ifEmpty { null } ?: "Attachment"
      val mimeType = normalizeMimeType(source.mimeType, displayName)
      if (mimeType == null || mimeType !in AttachmentLimits.allowedMimeTypes) {
        return@withContext AttachmentStageResult.Failure(AttachmentError.UnsupportedType)
      }

      val id = UuidV7.generate()
      val stagingDir = File(attachmentsRoot, "staging/$transactionId").apply { mkdirs() }
      val part = File(stagingDir, "$id.part")
      val destination = File(stagingDir, id)
      var total = 0L
      var staged = false
      try {
        val input =
          runCatching { source.open() }.getOrNull()
            ?: return@withContext AttachmentStageResult.Failure(AttachmentError.ReadFailed)
        input.use { stream ->
          part.outputStream().use { output ->
            val buffer = ByteArray(8 * 1024)
            while (true) {
              ensureActive()
              val read = stream.read(buffer)
              if (read < 0) break
              total += read
              if (total > AttachmentLimits.MAX_BYTES) {
                return@withContext AttachmentStageResult.Failure(AttachmentError.TooLarge)
              }
              if (read > 0) output.write(buffer, 0, read)
            }
          }
        }
        if (total == 0L) {
          return@withContext AttachmentStageResult.Failure(AttachmentError.Empty)
        }
        ensureActive()
        if (!part.renameTo(destination)) {
          part.copyTo(destination, overwrite = true)
          part.delete()
        }
        staged = true
        ensureActive()
        AttachmentStageResult.Success(
          StagedAttachment(
            id = id,
            displayName = displayName,
            mimeType = mimeType,
            sizeBytes = total,
            fileName = "staging/$transactionId/$id",
            createdAtEpochMillis = System.currentTimeMillis(),
          )
        )
      } catch (cancelled: CancellationException) {
        staged = false
        throw cancelled
      } catch (_: Exception) {
        staged = false
        AttachmentStageResult.Failure(AttachmentError.ReadFailed)
      } finally {
        part.delete()
        if (!staged) destination.delete()
      }
    }

  override suspend fun commit(
    transactionId: String,
    staged: List<StagedAttachment>,
    removedIds: List<String>,
  ) {
    withContext(Dispatchers.IO) {
    val existingRows = dao.forTransaction(transactionId)
    val removedRows =
      if (removedIds.isEmpty()) emptyList()
      else dao.getByIds(removedIds).filter { it.transactionId == transactionId }
    val removedRowIds = removedRows.map { it.id }
    val remainingExisting = existingRows.size - removedRows.size
    if (remainingExisting + staged.size > AttachmentLimits.MAX_PER_TRANSACTION) {
      throw IllegalStateException("Too many attachments for transaction")
    }

    val finalDir = File(attachmentsRoot, transactionId).apply { mkdirs() }
    val stagingDir = File(attachmentsRoot, "staging/$transactionId")
    val moved = mutableListOf<Pair<File, File>>()
    try {
      staged.forEach { item ->
        val source = resolveInsideRoot(item.fileName) ?: throw IOException("Invalid staged path")
        if (!source.exists()) throw IOException("Staged attachment is missing")
        val destination = File(finalDir, item.id)
        if (!source.renameTo(destination)) {
          source.copyTo(destination, overwrite = true)
          source.delete()
        }
        moved += source to destination
      }
      val entities = staged.map { it.toEntity(transactionId) }
      database.withTransaction {
        if (entities.isNotEmpty()) dao.insertAll(entities)
        if (removedRowIds.isNotEmpty()) dao.deleteByIds(removedRowIds)
      }
      removedRows.forEach { row ->
        resolveInsideRoot(row.storedFileName)?.delete()
      }
      stagingDir.delete()
    } catch (failure: Exception) {
      moved.asReversed().forEach { (source, destination) ->
        if (destination.exists()) {
          source.parentFile?.mkdirs()
          if (!destination.renameTo(source)) {
            runCatching {
              destination.copyTo(source, overwrite = true)
              destination.delete()
            }
          }
        }
      }
      finalDir.delete()
      throw failure
    }
    }
  }

  override suspend fun discardStaged(staged: List<StagedAttachment>) {
    withContext(Dispatchers.IO) {
      val parents = mutableSetOf<File>()
      staged.forEach { item ->
        resolveInsideRoot(item.fileName)?.let { file ->
          file.delete()
          file.parentFile?.let { parents += it }
        }
      }
      parents.forEach { it.delete() }
    }
  }

  override suspend fun discardStaging(transactionId: String) {
    withContext(Dispatchers.IO) {
      val stagingDir = File(attachmentsRoot, "staging/$transactionId")
      if (stagingDir.exists()) stagingDir.deleteRecursively()
      val stagingRoot = File(attachmentsRoot, "staging")
      if (stagingRoot.list().isNullOrEmpty()) stagingRoot.delete()
    }
  }

  override suspend fun deleteForTransaction(transactionId: String) {
    withContext(Dispatchers.IO) {
      val rows = dao.forTransaction(transactionId)
      if (rows.isNotEmpty()) {
        database.withTransaction { dao.deleteForTransaction(transactionId) }
      }
      rows.forEach { row -> resolveInsideRoot(row.storedFileName)?.delete() }
      File(attachmentsRoot, transactionId).delete()
    }
  }

  override suspend fun cleanupOnStart() {
    withContext(Dispatchers.IO) {
      val staging = File(attachmentsRoot, "staging")
      if (staging.exists()) staging.deleteRecursively()

      val rows = dao.getAll()
      val knownTransactionIds = transactionDao.allIds().toSet()
      val orphanRows = rows.filter { it.transactionId !in knownTransactionIds }
      if (orphanRows.isNotEmpty()) {
        dao.deleteByIds(orphanRows.map { it.id })
      }
      val referenced =
        rows
          .filter { it.transactionId in knownTransactionIds }
          .map { it.storedFileName }
          .toSet()

      if (attachmentsRoot.exists()) {
        attachmentsRoot.walkBottomUp().forEach { file ->
          if (file == attachmentsRoot) return@forEach
          val relative = file.relativeTo(attachmentsRoot).path.replace(File.separatorChar, '/')
          if (file.isDirectory) {
            if (file.list().isNullOrEmpty()) file.delete()
          } else if (relative !in referenced) {
            file.delete()
          }
        }
      }
    }
  }

  private fun resolveInsideRoot(relative: String): File? {
    val root = attachmentsRoot.canonicalFile
    val file = File(root, relative).canonicalFile
    val rootPrefix = root.path + File.separator
    return if (file.path.startsWith(rootPrefix)) file else null
  }

  private fun normalizeMimeType(raw: String?, displayName: String): String? {
    val lower = raw?.trim()?.lowercase(Locale.ROOT).orEmpty()
    val normalized =
      when (lower) {
        "image/jpg", "image/pjpeg" -> "image/jpeg"
        else -> lower
      }
    if (normalized.isNotEmpty() && normalized != "application/octet-stream") {
      return normalized
    }
    return when (displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
      "jpg", "jpeg" -> "image/jpeg"
      "png" -> "image/png"
      "webp" -> "image/webp"
      "pdf" -> "application/pdf"
      else -> normalized.ifEmpty { null }
    }
  }
}
