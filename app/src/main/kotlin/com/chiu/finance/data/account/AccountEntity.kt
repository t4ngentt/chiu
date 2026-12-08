package com.chiu.finance.data.account

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "accounts", indices = [Index("archived")])
data class AccountEntity(
  @PrimaryKey val id: String,
  val name: String,
  val type: String,
  val currencyCode: String,
  val openingBalanceMinorUnits: Long,
  val creditLimitMinorUnits: Long?,
  val archived: Boolean,
  val adjustmentMinorUnits: Long = 0,
)
