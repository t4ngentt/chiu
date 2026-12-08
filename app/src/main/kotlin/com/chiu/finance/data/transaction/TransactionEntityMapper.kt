package com.chiu.finance.data.transaction

import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import java.time.LocalDate

fun TransactionEntity.toDomain(): Transaction =
  Transaction(
    id = id,
    accountId = accountId,
    categoryId = categoryId,
    amountMinorUnits = amountMinorUnits,
    type = TransactionType.valueOf(type),
    date = LocalDate.ofEpochDay(dateEpochDay),
    note = note,
    merchant = merchant,
    transferGroupId = transferGroupId,
  )

fun Transaction.toEntity(): TransactionEntity =
  TransactionEntity(
    id = id,
    accountId = accountId,
    categoryId = categoryId,
    amountMinorUnits = amountMinorUnits,
    type = type.name,
    dateEpochDay = date.toEpochDay(),
    note = note,
    merchant = merchant,
    transferGroupId = transferGroupId,
  )
