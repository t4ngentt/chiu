package com.chiu.finance.data.transaction

import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionEntityMapperTest {

  @Test
  fun transaction_round_trips_through_its_entity() {
    assertEquals(transaction(), transaction().toEntity().toDomain())
  }

  @Test
  fun type_is_persisted_by_name_not_ordinal() {
    assertEquals("EXPENSE", transaction().toEntity().type)
  }

  @Test
  fun a_transfer_group_round_trips_through_its_entity() {
    val leg = transaction().copy(type = TransactionType.TRANSFER_OUT, transferGroupId = "group-1")

    assertEquals(leg, leg.toEntity().toDomain())
    assertEquals("group-1", leg.toEntity().transferGroupId)
  }

  @Test
  fun tags_round_trip_as_a_single_column() {
    val tagged = transaction().copy(tags = listOf("work", "reimbursable"))

    assertEquals(tagged, tagged.toEntity().toDomain())
    assertEquals("work|reimbursable", tagged.toEntity().tagsCsv)
  }

  @Test
  fun spend_classification_round_trips_through_its_entity() {
    val p2p = transaction().copy(spendClass = com.chiu.finance.domain.account.SpendClass.P2P)

    assertEquals(p2p, p2p.toEntity().toDomain())
    assertEquals("P2P", p2p.toEntity().spendClass)
  }

  @Test
  fun date_round_trips_as_an_epoch_day() {
    val entity = transaction(date = LocalDate.of(2026, 1, 31)).toEntity()

    assertEquals(LocalDate.of(2026, 1, 31), entity.toDomain().date)
    assertEquals(LocalDate.of(2026, 1, 31).toEpochDay(), entity.dateEpochDay)
  }

  private fun transaction(date: LocalDate = LocalDate.of(2026, 12, 8)) =
    Transaction(
      id = "tx",
      accountId = "account",
      categoryId = "food",
      amountMinorUnits = 25_000,
      type = TransactionType.EXPENSE,
      date = date,
      note = "Lunch",
      merchant = "Cafe",
    )
}
