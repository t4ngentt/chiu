package com.chiu.finance.data.recurring

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringBillDao {

  @Query("SELECT * FROM recurring_bills ORDER BY active DESC, name COLLATE NOCASE ASC")
  fun observeBills(): Flow<List<RecurringBillEntity>>

  @Query(
    "SELECT * FROM recurring_occurrences ORDER BY dueEpochDay ASC, id ASC"
  )
  fun observeOccurrences(): Flow<List<RecurringOccurrenceEntity>>

  @Query("SELECT * FROM recurring_occurrences WHERE id = :id LIMIT 1")
  suspend fun getOccurrence(id: String): RecurringOccurrenceEntity?

  @Upsert suspend fun upsertBill(entity: RecurringBillEntity)

  /** Paid history is kept; a regenerated occurrence must never overwrite it. */
  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertOccurrences(entities: List<RecurringOccurrenceEntity>)

  @Query("DELETE FROM recurring_bills WHERE id = :id")
  suspend fun deleteBill(id: String)

  @Query("DELETE FROM recurring_occurrences WHERE billId = :billId AND status != 'PAID'")
  suspend fun deleteUnpaidOccurrences(billId: String)

  @Query("DELETE FROM recurring_occurrences WHERE billId = :billId")
  suspend fun deleteOccurrences(billId: String)

  @Query("UPDATE recurring_bills SET active = :active WHERE id = :id")
  suspend fun setActive(id: String, active: Boolean)

  @Query(
    "UPDATE recurring_occurrences SET status = 'PAID', paidTransactionId = :transactionId, " +
      "snoozedUntilEpochDay = NULL WHERE id = :id"
  )
  suspend fun markPaid(id: String, transactionId: String)

  @Query(
    "UPDATE recurring_occurrences SET status = 'DUE', paidTransactionId = NULL, " +
      "snoozedUntilEpochDay = NULL WHERE id = :id"
  )
  suspend fun reopenPaid(id: String)

  @Query(
    "UPDATE recurring_occurrences SET status = 'SKIPPED', paidTransactionId = NULL, " +
      "snoozedUntilEpochDay = NULL WHERE id = :id"
  )
  suspend fun skip(id: String)

  @Query(
    "UPDATE recurring_occurrences SET status = 'DUE', paidTransactionId = NULL, " +
      "snoozedUntilEpochDay = NULL WHERE id = :id AND status = 'SKIPPED'"
  )
  suspend fun reopenSkipped(id: String)

  @Query(
    "UPDATE recurring_occurrences SET status = 'SNOOZED', paidTransactionId = NULL, " +
      "snoozedUntilEpochDay = :untilEpochDay WHERE id = :id"
  )
  suspend fun snooze(id: String, untilEpochDay: Long)
}
