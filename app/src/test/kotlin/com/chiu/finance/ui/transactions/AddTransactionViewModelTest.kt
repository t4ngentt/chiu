package com.chiu.finance.ui.transactions

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddTransactionViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val clock =
    Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC)
  private lateinit var viewModel: AddTransactionViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    accounts.accounts.value = listOf(bank())
    viewModel = AddTransactionViewModel(accounts, transactions, clock)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun open_defaults_to_today_the_first_account_and_an_expense_category() = runTest(dispatcher) {
    advanceUntilIdle()

    viewModel.open()

    val form = viewModel.formState.value!!
    assertEquals(LocalDate.of(2026, 12, 8), form.date)
    assertEquals("bank-1", form.accountId)
    assertEquals(TransactionType.EXPENSE, form.type)
    assertEquals(Categories.Food.id, form.categoryId)
  }

  @Test
  fun switching_to_income_selects_an_income_category() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()

    viewModel.onTypeChange(TransactionType.INCOME)

    assertEquals(Categories.Salary.id, viewModel.formState.value?.categoryId)
  }

  @Test
  fun save_creates_an_expense_for_the_selected_account() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")

    viewModel.save()
    advanceUntilIdle()

    val saved = transactions.saved.single()
    assertEquals("bank-1", saved.accountId)
    assertEquals(Categories.Food.id, saved.categoryId)
    assertEquals(25_000L, saved.amountMinorUnits)
    assertEquals(TransactionType.EXPENSE, saved.type)
    assertEquals(LocalDate.of(2026, 12, 8), saved.date)
    assertNull(viewModel.formState.value)
  }

  @Test
  fun save_rejects_a_blank_or_zero_amount() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()

    viewModel.save()
    assertEquals(AddTransactionError.InvalidAmount, viewModel.formState.value?.error)

    viewModel.onAmountChange("0")
    viewModel.save()
    assertEquals(AddTransactionError.InvalidAmount, viewModel.formState.value?.error)
    assertEquals(0, transactions.saved.size)
  }

  @Test
  fun save_requires_an_account() = runTest(dispatcher) {
    accounts.accounts.value = emptyList()
    viewModel = AddTransactionViewModel(accounts, transactions, clock)
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")
    viewModel.onCategoryChange(Categories.Food.id)

    viewModel.save()

    assertEquals(AddTransactionError.AccountRequired, viewModel.formState.value?.error)
  }

  @Test
  fun merchant_and_note_are_trimmed_and_blank_becomes_null() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")
    viewModel.onMerchantChange("  Cafe  ")
    viewModel.onNoteChange("   ")

    viewModel.save()
    advanceUntilIdle()

    val saved = transactions.saved.single()
    assertEquals("Cafe", saved.merchant)
    assertNull(saved.note)
  }

  private fun bank() =
    Account(
      id = "bank-1",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
    )
}
