package com.chiu.finance.data.recurring

import androidx.room.withTransaction
import com.chiu.finance.data.ChiuDatabase
import com.chiu.finance.data.transaction.TransactionDao
import com.chiu.finance.data.transaction.toEntity
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringBillRepository
import com.chiu.finance.domain.recurring.RecurringOccurrence
import com.chiu.finance.domain.recurring.RecurringSchedule
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomRecurringBillRepository
@Inject
constructor(
  private val database: ChiuDatabase,
  private val dao: RecurringBillDao,
  private val transactionDao: TransactionDao,
) : RecurringBillRepository {

  override fun observeBills(): Flow<List<RecurringBill>> =
    dao.observeBills().map { entities -> entities.map(RecurringBillEntity::toDomain) }

  override fun observeOccurrences(): Flow<List<RecurringOccurrence>> =
    dao.observeOccurrences().map { entities -> entities.map(RecurringOccurrenceEntity::toDomain) }

  override suspend fun save(bill: RecurringBill) {
    database.withTransaction {
      dao.upsertBill(bill.toEntity())
      dao.deleteUnpaidOccurrences(bill.id)
      val occurrences =
        RecurringSchedule.generate(bill).map { dueDate ->
          RecurringOccurrence(
            id = occurrenceId(bill.id, dueDate),
            billId = bill.id,
            dueDate = dueDate,
            amountMinorUnits = bill.amountMinorUnits,
          )
        }
      if (occurrences.isNotEmpty()) {
        dao.insertOccurrences(occurrences.map(RecurringOccurrence::toEntity))
      }
    }
  }

  override suspend fun delete(id: String) {
    database.withTransaction {
      dao.deleteOccurrences(id)
      dao.deleteBill(id)
    }
  }

  override suspend fun setActive(id: String, active: Boolean) {
    dao.setActive(id, active)
  }

  override suspend fun markPaid(occurrenceId: String, transaction: Transaction) {
    database.withTransaction {
      val occurrence = dao.getOccurrence(occurrenceId) ?: return@withTransaction
      if (occurrence.status == "PAID") return@withTransaction
      transactionDao.upsert(transaction.toEntity())
      dao.markPaid(occurrenceId, transaction.id)
    }
  }

  override suspend fun unmarkPaid(occurrenceId: String) {
    database.withTransaction {
      val occurrence = dao.getOccurrence(occurrenceId) ?: return@withTransaction
      if (occurrence.status != "PAID") return@withTransaction
      occurrence.paidTransactionId?.let { transactionDao.deleteById(it) }
      dao.reopenPaid(occurrenceId)
    }
  }

  override suspend fun skip(occurrenceId: String) {
    dao.skip(occurrenceId)
  }

  override suspend fun undoSkip(occurrenceId: String) {
    dao.reopenSkipped(occurrenceId)
  }

  override suspend fun snooze(occurrenceId: String, until: LocalDate) {
    dao.snooze(occurrenceId, until.toEpochDay())
  }

  companion object {
    fun occurrenceId(billId: String, dueDate: LocalDate): String =
      "$billId-${dueDate.toEpochDay()}"
  }
}
