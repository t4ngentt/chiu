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
  val statementDayOfMonth: Int? = null,
  val paymentDueDayOfMonth: Int? = null,
  val minimumDuePercent: Int? = null,
  val minimumDueFloorMinorUnits: Long? = null,
  val originalPrincipalMinorUnits: Long? = null,
  val emiAmountMinorUnits: Long? = null,
  val tenureMonths: Int? = null,
  val emiDayOfMonth: Int? = null,
)
