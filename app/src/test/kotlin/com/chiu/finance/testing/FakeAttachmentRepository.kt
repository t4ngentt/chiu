package com.chiu.finance.testing

import com.chiu.finance.domain.attachment.AttachmentError
import com.chiu.finance.domain.attachment.AttachmentRepository
import com.chiu.finance.domain.attachment.AttachmentStageResult
import com.chiu.finance.domain.attachment.StagedAttachment
import com.chiu.finance.domain.attachment.TransactionAttachment
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeAttachmentRepository : AttachmentRepository {

  val attachments = MutableStateFlow<Map<String, List<TransactionAttachment>>>(emptyMap())
  val commitCalls = mutableListOf<Triple<String, List<StagedAttachment>, List<String>>>()
  val discarded = mutableListOf<StagedAttachment>()
  val discardedStaging = mutableListOf<String>()
  val deleted = mutableListOf<String>()
  var cleanupCalls = 0
  var failCommit = false
  var stageGate: CompletableDeferred<Unit>? = null
  var nextStageError: AttachmentError? = null
  var nextStaged: StagedAttachment? = null
  private var stageCounter = 0

  override fun observeForTransaction(transactionId: String): Flow<List<TransactionAttachment>> =
    attachments.map { it[transactionId].orEmpty() }

  override suspend fun stage(transactionId: String, uri: String): AttachmentStageResult {
    stageGate?.await()
    nextStageError?.let { error ->
      nextStageError = null
      return AttachmentStageResult.Failure(error)
    }
    nextStaged?.let { staged ->
      nextStaged = null
      return AttachmentStageResult.Success(staged)
    }
    val id = "staged-${++stageCounter}"
    val name = uri.substringAfterLast('/').ifBlank { "file" }
    return AttachmentStageResult.Success(
      StagedAttachment(
        id = id,
        displayName = name,
        mimeType = "image/jpeg",
        sizeBytes = 10L,
        fileName = "staging/$transactionId/$id",
        createdAtEpochMillis = stageCounter.toLong(),
      )
    )
  }

  override suspend fun commit(
    transactionId: String,
    staged: List<StagedAttachment>,
    removedIds: List<String>,
  ) {
    if (failCommit) throw IllegalStateException("Simulated attachment commit failure")
    commitCalls += Triple(transactionId, staged, removedIds)
  }

  override suspend fun discardStaged(staged: List<StagedAttachment>) {
    discarded += staged
  }

  override suspend fun discardStaging(transactionId: String) {
    discardedStaging += transactionId
  }

  override suspend fun deleteForTransaction(transactionId: String) {
    deleted += transactionId
  }

  override suspend fun cleanupOnStart() {
    cleanupCalls++
  }
}
