package com.chiu.finance.testing

import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringBillRepository
import com.chiu.finance.domain.recurring.RecurringOccurrence
import com.chiu.finance.domain.recurring.RecurringOccurrenceStatus
import com.chiu.finance.domain.recurring.RecurringSchedule
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeRecurringBillRepository : RecurringBillRepository {

  val bills = MutableStateFlow<List<RecurringBill>>(emptyList())
  val occurrences = MutableStateFlow<List<RecurringOccurrence>>(emptyList())
  val saved = mutableListOf<RecurringBill>()
  val deleted = mutableListOf<String>()
  val paidTransactions = mutableListOf<Transaction>()

  override fun observeBills(): Flow<List<RecurringBill>> = bills

  override fun observeOccurrences(): Flow<List<RecurringOccurrence>> = occurrences

  override suspend fun save(bill: RecurringBill) {
    saved += bill
    bills.value = bills.value.filterNot { it.id == bill.id } + bill
    val existingPaid = occurrences.value.filter { it.billId == bill.id && it.status == RecurringOccurrenceStatus.PAID }
    val paidIds = existingPaid.map { it.id }.toSet()
    val generated =
      RecurringSchedule.generate(bill)
        .map { dueDate ->
          RecurringOccurrence(
            id = "${bill.id}-${dueDate.toEpochDay()}",
            billId = bill.id,
            dueDate = dueDate,
            amountMinorUnits = bill.amountMinorUnits,
          )
        }
        .filterNot { it.id in paidIds }
    occurrences.value =
      occurrences.value.filterNot { it.billId == bill.id } + existingPaid + generated
  }

  override suspend fun delete(id: String) {
    deleted += id
    bills.value = bills.value.filterNot { it.id == id }
    occurrences.value = occurrences.value.filterNot { it.billId == id }
  }

  override suspend fun setActive(id: String, active: Boolean) {
    bills.value = bills.value.map { if (it.id == id) it.copy(active = active) else it }
  }

  override suspend fun markPaid(occurrenceId: String, transaction: Transaction) {
    paidTransactions += transaction
    occurrences.value =
      occurrences.value.map {
        if (it.id == occurrenceId) {
          it.copy(
            status = RecurringOccurrenceStatus.PAID,
            paidTransactionId = transaction.id,
            snoozedUntil = null,
          )
        } else {
          it
        }
      }
  }

  override suspend fun unmarkPaid(occurrenceId: String) {
    val target = occurrences.value.firstOrNull { it.id == occurrenceId } ?: return
    target.paidTransactionId?.let { paidId ->
      paidTransactions.removeAll { it.id == paidId }
    }
    occurrences.value =
      occurrences.value.map {
        if (it.id == occurrenceId) {
          it.copy(
            status = RecurringOccurrenceStatus.DUE,
            paidTransactionId = null,
            snoozedUntil = null,
          )
        } else {
          it
        }
      }
  }

  override suspend fun skip(occurrenceId: String) {
    occurrences.value =
      occurrences.value.map {
        if (it.id == occurrenceId) {
          it.copy(
            status = RecurringOccurrenceStatus.SKIPPED,
            paidTransactionId = null,
            snoozedUntil = null,
          )
        } else {
          it
        }
      }
  }

  override suspend fun undoSkip(occurrenceId: String) {
    occurrences.value =
      occurrences.value.map {
        if (it.id == occurrenceId &&
            it.status == RecurringOccurrenceStatus.SKIPPED) {
          it.copy(
            status = RecurringOccurrenceStatus.DUE,
            paidTransactionId = null,
            snoozedUntil = null,
          )
        } else {
          it
        }
      }
  }

  override suspend fun snooze(occurrenceId: String, until: LocalDate) {
    occurrences.value =
      occurrences.value.map {
        if (it.id == occurrenceId) {
          it.copy(
            status = RecurringOccurrenceStatus.SNOOZED,
            paidTransactionId = null,
            snoozedUntil = until,
          )
        } else {
          it
        }
      }
  }
}
