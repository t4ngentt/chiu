package com.chiu.finance.data.saved

import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.saved.SavedTransaction

fun SavedTransactionEntity.toDomain(tagIds: List<String> = emptyList()): SavedTransaction =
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
    tagIds = tagIds,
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
  )
