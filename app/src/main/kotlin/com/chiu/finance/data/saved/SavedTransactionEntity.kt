package com.chiu.finance.data.saved

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_transactions")
data class SavedTransactionEntity(
  @PrimaryKey val id: String,
  val label: String,
  val accountId: String,
  val categoryId: String,
  val amountMinorUnits: Long,
  val type: String,
  val merchant: String?,
  val note: String?,
  val sortOrder: Int,
  val tagsCsv: String = "",
)
