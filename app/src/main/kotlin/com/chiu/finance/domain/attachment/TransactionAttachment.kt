package com.chiu.finance.domain.attachment

import kotlinx.coroutines.flow.Flow

object AttachmentLimits {
  const val MAX_PER_TRANSACTION = 5
  const val MAX_BYTES = 10L * 1024L * 1024L

  val allowedMimeTypes: Set<String> =
    setOf("image/jpeg", "image/png", "image/webp", "application/pdf")
}

data class TransactionAttachment(
  val id: String,
  val transactionId: String,
  val displayName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val storedFileName: String,
  val createdAtEpochMillis: Long,
)

data class StagedAttachment(
  val id: String,
  val displayName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val fileName: String,
  val createdAtEpochMillis: Long,
)

enum class AttachmentError {
  UnsupportedType,
  TooLarge,
  LimitReached,
  Empty,
  ReadFailed,
  SaveFailed,
}

sealed interface AttachmentStageResult {
  data class Success(val attachment: StagedAttachment) : AttachmentStageResult

  data class Failure(val error: AttachmentError) : AttachmentStageResult
}

interface AttachmentRepository {
  fun observeForTransaction(transactionId: String): Flow<List<TransactionAttachment>>

  suspend fun stage(transactionId: String, uri: String): AttachmentStageResult

  suspend fun commit(
    transactionId: String,
    staged: List<StagedAttachment>,
    removedIds: List<String>,
  )

  suspend fun discardStaged(staged: List<StagedAttachment>)

  suspend fun discardStaging(transactionId: String)

  suspend fun deleteForTransaction(transactionId: String)

  suspend fun cleanupOnStart()
}
