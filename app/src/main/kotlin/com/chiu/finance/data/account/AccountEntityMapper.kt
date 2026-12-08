package com.chiu.finance.data.account

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType

fun AccountEntity.toDomain(): Account =
  Account(
    id = id,
    name = name,
    type = AccountType.valueOf(type),
    currency =
      requireNotNull(Currencies.byCode(currencyCode)) {
        "Unknown currency code '$currencyCode' for account '$id'"
      },
    openingBalanceMinorUnits = openingBalanceMinorUnits,
    creditLimitMinorUnits = creditLimitMinorUnits,
    archived = archived,
    adjustmentMinorUnits = adjustmentMinorUnits,
  )

fun Account.toEntity(): AccountEntity =
  AccountEntity(
    id = id,
    name = name,
    type = type.name,
    currencyCode = currency.code,
    openingBalanceMinorUnits = openingBalanceMinorUnits,
    creditLimitMinorUnits = creditLimitMinorUnits,
    archived = archived,
    adjustmentMinorUnits = adjustmentMinorUnits,
  )
