package com.chiu.finance.data.saved

import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.saved.SavedTransaction

private const val TAG_SEPARATOR = "|"

fun SavedTransactionEntity.toDomain(): SavedTransaction =
  SavedTransaction(
    id = id,
    label = label,
    accountId = accountId,
    categoryId = categoryId,
    amountMinorUnits = amountMinorUnits,
    type = TransactionType.valueOf(type),
    merchant = merchant,
    note = note,
    sortOrder = sortOrder,
    tags = tagsCsv.split(TAG_SEPARATOR).filter { it.isNotBlank() },
  )

fun SavedTransaction.toEntity(): SavedTransactionEntity =
  SavedTransactionEntity(
    id = id,
    label = label,
    accountId = accountId,
    categoryId = categoryId,
    amountMinorUnits = amountMinorUnits,
    type = type.name,
    merchant = merchant,
    note = note,
    sortOrder = sortOrder,
    tagsCsv = tags.joinToString(TAG_SEPARATOR),
  )
