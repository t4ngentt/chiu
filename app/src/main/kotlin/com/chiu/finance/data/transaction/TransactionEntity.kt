package com.chiu.finance.data.transaction

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "transactions",
  indices = [Index("accountId"), Index("categoryId"), Index("dateEpochDay")],
)
data class TransactionEntity(
  @PrimaryKey val id: String,
  val accountId: String,
  val categoryId: String,
  val amountMinorUnits: Long,
  val type: String,
  val dateEpochDay: Long,
  val note: String?,
  val merchant: String?,
  val transferGroupId: String? = null,
  val tagsCsv: String = "",
  val spendClass: String = "SPEND",
)
