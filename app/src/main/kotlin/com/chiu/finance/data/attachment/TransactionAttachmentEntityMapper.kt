package com.chiu.finance.data.attachment

import com.chiu.finance.domain.attachment.StagedAttachment
import com.chiu.finance.domain.attachment.TransactionAttachment

fun TransactionAttachmentEntity.toDomain(): TransactionAttachment =
  TransactionAttachment(
    id = id,
    transactionId = transactionId,
    displayName = displayName,
    mimeType = mimeType,
    sizeBytes = sizeBytes,
    storedFileName = storedFileName,
    createdAtEpochMillis = createdAtEpochMillis,
  )

fun StagedAttachment.toEntity(transactionId: String): TransactionAttachmentEntity =
  TransactionAttachmentEntity(
    id = id,
    transactionId = transactionId,
    displayName = displayName,
    mimeType = mimeType,
    sizeBytes = sizeBytes,
    storedFileName = "$transactionId/$id",
    createdAtEpochMillis = createdAtEpochMillis,
  )
