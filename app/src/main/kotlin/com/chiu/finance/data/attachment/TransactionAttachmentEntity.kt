package com.chiu.finance.data.attachment

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "transaction_attachments",
  indices = [Index("transactionId")],
)
data class TransactionAttachmentEntity(
  @PrimaryKey val id: String,
  val transactionId: String,
  val displayName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val storedFileName: String,
  val createdAtEpochMillis: Long,
)
