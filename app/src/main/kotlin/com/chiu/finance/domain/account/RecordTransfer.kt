package com.chiu.finance.domain.account

import com.chiu.finance.core.id.UuidV7
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/** Why a transfer could not be recorded. Values, not exceptions. */
enum class TransferError {
  SameAccount,
  CurrencyMismatch,
  ArchivedAccount,
  InvalidAmount,
  SaveFailed,
}

sealed interface TransferOutcome {
  data object Success : TransferOutcome

  data class Failure(val error: TransferError) : TransferOutcome
}

/**
 * Records a transfer as two linked legs in one atomic write.
 *
 * A transfer is not spending: the legs are [TransactionType.TRANSFER_OUT] and
 * [TransactionType.TRANSFER_IN], and creating them is all-or-nothing.
 */
class RecordTransfer
@Inject
constructor(
  private val repository: TransactionRepository,
  private val clock: Clock,
) {

  suspend fun execute(
    source: Account,
    destination: Account,
    amountMinorUnits: Long,
    date: LocalDate,
    note: String? = null,
  ): TransferOutcome {
    if (source.id == destination.id) return TransferOutcome.Failure(TransferError.SameAccount)
    if (source.currency != destination.currency) {
      return TransferOutcome.Failure(TransferError.CurrencyMismatch)
    }
    if (source.archived || destination.archived) {
      return TransferOutcome.Failure(TransferError.ArchivedAccount)
    }
    if (amountMinorUnits <= 0L) return TransferOutcome.Failure(TransferError.InvalidAmount)

    val groupId = UuidV7.generate(clock)
    val trimmedNote = note?.trim()?.takeIf { it.isNotEmpty() }
    val out =
      Transaction(
        id = UuidV7.generate(clock),
        accountId = source.id,
        categoryId = TRANSFER_CATEGORY_ID,
        amountMinorUnits = amountMinorUnits,
        type = TransactionType.TRANSFER_OUT,
        date = date,
        note = trimmedNote,
        transferGroupId = groupId,
      )
    val incoming =
      Transaction(
        id = UuidV7.generate(clock),
        accountId = destination.id,
        categoryId = TRANSFER_CATEGORY_ID,
        amountMinorUnits = amountMinorUnits,
        type = TransactionType.TRANSFER_IN,
        date = date,
        note = trimmedNote,
        transferGroupId = groupId,
      )

    return try {
      repository.saveTransfer(out, incoming)
      TransferOutcome.Success
    } catch (_: Exception) {
      TransferOutcome.Failure(TransferError.SaveFailed)
    }
  }

  companion object {
    /** Stable category id for transfer legs; it is not part of the spending catalog. */
    const val TRANSFER_CATEGORY_ID = "transfer"
  }
}
