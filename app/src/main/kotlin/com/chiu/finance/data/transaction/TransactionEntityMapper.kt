package com.chiu.finance.data.transaction

import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import java.time.LocalDate

private const val TAG_SEPARATOR = "|"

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
    tags = tagsCsv.split(TAG_SEPARATOR).filter { it.isNotBlank() },
    spendClass = SpendClass.valueOf(spendClass),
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
    tagsCsv = tags.joinToString(TAG_SEPARATOR),
    spendClass = spendClass.name,
  )
