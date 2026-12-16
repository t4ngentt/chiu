package com.chiu.finance.domain.recurring

import com.chiu.finance.domain.account.Transaction
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface RecurringBillRepository {

  fun observeBills(): Flow<List<RecurringBill>>

  fun observeOccurrences(): Flow<List<RecurringOccurrence>>

  /** Writes the series and regenerates its unpaid future occurrences. Paid history is kept. */
  suspend fun save(bill: RecurringBill)

  suspend fun delete(id: String)

  suspend fun setActive(id: String, active: Boolean)

  /** Creates the ledger transaction and links the occurrence in one Room transaction. */
  suspend fun markPaid(occurrenceId: String, transaction: Transaction)

  /** Removes the linked transaction and reopens the occurrence in one Room transaction. */
  suspend fun unmarkPaid(occurrenceId: String)

  suspend fun skip(occurrenceId: String)

  suspend fun undoSkip(occurrenceId: String)

  suspend fun snooze(occurrenceId: String, until: LocalDate)
}
