package com.chiu.finance.data.tag

import androidx.room.Entity
import androidx.room.Index

@Entity(
  tableName = "saved_transaction_tags",
  primaryKeys = ["savedTransactionId", "tagId"],
  indices = [Index("tagId")],
)
data class SavedTransactionTagEntity(val savedTransactionId: String, val tagId: String)
