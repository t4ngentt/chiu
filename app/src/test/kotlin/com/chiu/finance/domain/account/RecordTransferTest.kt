package com.chiu.finance.domain.account

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordTransferTest {

  private val clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC)
  private val repository = FakeTransactionRepository()
  private val recordTransfer = RecordTransfer(repository, clock)
  private val source = account("bank", "Bank")
  private val destination = account("cash", "Cash")

  @Test
  fun a_transfer_creates_two_linked_legs() = runTest {
    val outcome =
      recordTransfer.execute(
        source = source,
        destination = destination,
        amountMinorUnits = 25_000,
        date = LocalDate.of(2026, 12, 8),
      )

    assertEquals(TransferOutcome.Success, outcome)
    val legs = repository.saved
    assertEquals(2, legs.size)
    assertEquals(setOf("bank", "cash"), legs.map { it.accountId }.toSet())
    assertEquals(
      setOf(TransactionType.TRANSFER_OUT, TransactionType.TRANSFER_IN),
      legs.map { it.type }.toSet(),
    )
    val groupId = legs.first().transferGroupId
    assertNotNull(groupId)
    assertEquals(groupId, legs.last().transferGroupId)
    assertTrue(legs.all { it.amountMinorUnits == 25_000L })
  }

  @Test
  fun the_source_balance_decreases_and_the_destination_increases() = runTest {
    recordTransfer.execute(source, destination, 25_000, LocalDate.of(2026, 12, 8))

    val legs = repository.saved
    val sourceBalance = BalanceCalculator.balance(source, legs)
    val destinationBalance = BalanceCalculator.balance(destination, legs)

    assertEquals(75_000L, sourceBalance.netMinorUnits)
    assertEquals(1_25_000L, destinationBalance.netMinorUnits)
  }

  @Test
  fun a_transfer_does_not_count_as_spending() = runTest {
    recordTransfer.execute(source, destination, 25_000, LocalDate.of(2026, 12, 8))

    val spending =
      repository.saved
        .filter { it.type == TransactionType.EXPENSE }
        .sumOf { it.amountMinorUnits }

    assertEquals(0L, spending)
  }

  @Test
  fun transferring_to_the_same_account_is_rejected_without_writing() = runTest {
    val outcome =
      recordTransfer.execute(source, source, 25_000, LocalDate.of(2026, 12, 8))

    assertEquals(TransferOutcome.Failure(TransferError.SameAccount), outcome)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun transferring_between_currencies_is_rejected_without_writing() = runTest {
    val usd = account("usd", "US", Currencies.USD)

    val outcome = recordTransfer.execute(source, usd, 25_000, LocalDate.of(2026, 12, 8))

    assertEquals(TransferOutcome.Failure(TransferError.CurrencyMismatch), outcome)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun an_archived_account_cannot_transfer() = runTest {
    val archived = source.copy(archived = true)

    val outcome = recordTransfer.execute(archived, destination, 25_000, LocalDate.of(2026, 12, 8))

    assertEquals(TransferOutcome.Failure(TransferError.ArchivedAccount), outcome)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun a_non_positive_amount_is_rejected_without_writing() = runTest {
    val outcome = recordTransfer.execute(source, destination, 0, LocalDate.of(2026, 12, 8))

    assertEquals(TransferOutcome.Failure(TransferError.InvalidAmount), outcome)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun a_failed_write_leaves_neither_leg_behind() = runTest {
    repository.failSaveTransfer = true

    val outcome =
      recordTransfer.execute(source, destination, 25_000, LocalDate.of(2026, 12, 8))

    assertEquals(TransferOutcome.Failure(TransferError.SaveFailed), outcome)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun transfer_legs_require_a_group_id() {
    val leg =
      Transaction(
        id = "leg",
        accountId = "bank",
        categoryId = "transfer",
        amountMinorUnits = 10_000,
        type = TransactionType.TRANSFER_OUT,
        date = LocalDate.of(2026, 12, 8),
        transferGroupId = "group",
      )

    assertEquals("group", leg.transferGroupId)
    assertTrue(runCatching { leg.copy(transferGroupId = null) }.exceptionOrNull() != null)
  }

  private fun account(id: String, name: String, currency: com.chiu.finance.core.money.Currency = Currencies.INR) =
    Account(
      id = id,
      name = name,
      type = AccountType.BANK,
      currency = currency,
      openingBalanceMinorUnits = 1_00_000,
    )
}
