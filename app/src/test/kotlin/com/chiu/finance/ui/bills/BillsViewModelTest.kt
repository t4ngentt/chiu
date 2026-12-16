package com.chiu.finance.ui.bills

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.recurring.RecurringCadence
import com.chiu.finance.domain.recurring.RecurringOccurrenceStatus
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeRecurringBillRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BillsViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val accounts = FakeAccountRepository()
  private val categories = FakeCategoryRepository()
  private val recurring = FakeRecurringBillRepository()
  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private lateinit var viewModel: BillsViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    accounts.accounts.value = listOf(bank())
    viewModel = BillsViewModel(accounts, categories, recurring, clock, dispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun saving_a_bill_generates_occurrences() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startAdd()
    viewModel.onNameChange("Rent")
    viewModel.onAmountChange("1000")
    viewModel.onDayOfMonthChange("1")
    viewModel.save()
    advanceUntilIdle()

    assertEquals(1, recurring.saved.size)
    assertEquals("Rent", recurring.saved.single().name)
    assertEquals(RecurringCadence.MONTHLY, recurring.saved.single().cadence)
    assertTrue(recurring.occurrences.value.isNotEmpty())
  }

  @Test
  fun applying_a_preset_prefills_the_name_cadence_and_day() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startAdd()

    viewModel.applyPreset("Rent", RecurringCadence.MONTHLY, 1)

    val form = viewModel.sheet.value as BillSheetState.Form
    assertEquals("Rent", form.name)
    assertEquals(RecurringCadence.MONTHLY, form.cadence)
    assertEquals("1", form.dayOfMonthInput)
    assertEquals("", form.monthOfYearInput)
  }

  @Test
  fun marking_paid_creates_a_transaction_and_closes_the_occurrence() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startAdd()
    viewModel.onNameChange("Rent")
    viewModel.onAmountChange("1000")
    viewModel.onDayOfMonthChange("1")
    viewModel.save()
    advanceUntilIdle()

    val row = content().occurrences.first()
    viewModel.markPaid(row)
    advanceUntilIdle()

    assertEquals(1, recurring.paidTransactions.size)
    assertEquals(1_00_000L, recurring.paidTransactions.single().amountMinorUnits)
    assertEquals(row.occurrence.effectiveDueDate, recurring.paidTransactions.single().date)
    assertEquals(
      RecurringOccurrenceStatus.PAID,
      recurring.occurrences.value.first { it.id == row.occurrence.id }.status,
    )
  }

  @Test
  fun undoing_mark_paid_reopens_the_occurrence_and_removes_the_transaction() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startAdd()
    viewModel.onNameChange("Rent")
    viewModel.onAmountChange("1000")
    viewModel.onDayOfMonthChange("1")
    viewModel.save()
    advanceUntilIdle()

    val row = content().occurrences.first()
    viewModel.markPaid(row)
    advanceUntilIdle()
    assertEquals(RecurringOccurrenceStatus.PAID, content().occurrences.first().occurrence.status)

    viewModel.unmarkPaid(row.occurrence.id)
    advanceUntilIdle()

    val reopened = content().occurrences.first { it.occurrence.id == row.occurrence.id }
    assertEquals(RecurringOccurrenceStatus.DUE, reopened.occurrence.status)
    assertTrue(recurring.paidTransactions.isEmpty())
  }

  @Test
  fun skip_and_snooze_update_only_the_selected_occurrence() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startAdd()
    viewModel.onNameChange("Rent")
    viewModel.onAmountChange("1000")
    viewModel.onDayOfMonthChange("1")
    viewModel.save()
    advanceUntilIdle()

    val rows = content().occurrences
    viewModel.skip(rows[0])
    viewModel.snooze(rows[1], days = 3)
    advanceUntilIdle()

    assertEquals(
      RecurringOccurrenceStatus.SKIPPED,
      recurring.occurrences.value.first { it.id == rows[0].occurrence.id }.status,
    )
    val snoozed = recurring.occurrences.value.first { it.id == rows[1].occurrence.id }
    assertEquals(RecurringOccurrenceStatus.SNOOZED, snoozed.status)
    assertEquals(LocalDate.of(2026, 12, 12), snoozed.snoozedUntil)
  }

  @Test
  fun pause_and_delete_update_the_series() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startAdd()
    viewModel.onNameChange("Rent")
    viewModel.onAmountChange("1000")
    viewModel.onDayOfMonthChange("1")
    viewModel.save()
    advanceUntilIdle()

    val bill = content().bills.single()
    viewModel.toggleActive(bill)
    advanceUntilIdle()
    assertTrue(!content().bills.single().active)

    viewModel.delete(content().bills.single())
    advanceUntilIdle()
    assertTrue(recurring.bills.value.isEmpty())
  }

  @Test
  fun an_invalid_amount_shows_an_error() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startAdd()
    viewModel.onNameChange("Rent")
    viewModel.onAmountChange("not money")
    viewModel.save()
    advanceUntilIdle()

    val form = viewModel.sheet.value as BillSheetState.Form
    assertEquals(BillFormError.InvalidAmount, form.error)
    assertTrue(recurring.saved.isEmpty())
  }

  private suspend fun content(): BillsUiState.Content =
    viewModel.uiState.first { it is BillsUiState.Content } as BillsUiState.Content

  private fun bank() =
    Account(
      id = "bank",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
    )
  @Test
  fun skipping_an_occurrence_can_be_undone() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startAdd()
    viewModel.onNameChange("Rent")
    viewModel.onAmountChange("1000")
    viewModel.onDayOfMonthChange("1")
    viewModel.save()
    advanceUntilIdle()

    val row = content().occurrences.first()
    viewModel.skip(row)
    advanceUntilIdle()
    assertEquals(
      RecurringOccurrenceStatus.SKIPPED,
      recurring.occurrences.value.first { it.id == row.occurrence.id }.status,
    )

    viewModel.undoSkip(row.occurrence.id)
    advanceUntilIdle()
    assertEquals(
      RecurringOccurrenceStatus.DUE,
      recurring.occurrences.value.first { it.id == row.occurrence.id }.status,
    )
  }

}
