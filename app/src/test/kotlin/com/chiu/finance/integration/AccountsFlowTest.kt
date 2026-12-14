package com.chiu.finance.integration

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.data.ChiuDatabase
import com.chiu.finance.data.account.RoomAccountRepository
import com.chiu.finance.data.transaction.RoomTransactionRepository
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.domain.account.BalanceCalculator
import com.chiu.finance.ui.accounts.AccountUi
import com.chiu.finance.ui.accounts.AccountsUiState
import com.chiu.finance.ui.accounts.AccountsViewModel
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Phase 1 exit criteria, end to end: real Room database, real repository, real ViewModel.
 * Creating a bank, a credit card, and a loan must show the right balances.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@OptIn(ExperimentalCoroutinesApi::class)
class AccountsFlowTest {

  private val dispatcher = StandardTestDispatcher()
  private lateinit var database: ChiuDatabase
  private lateinit var repository: RoomAccountRepository
  private lateinit var transactionRepository: RoomTransactionRepository
  private lateinit var viewModel: AccountsViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    val context = ApplicationProvider.getApplicationContext<Context>()
    database =
      Room.inMemoryDatabaseBuilder(context, ChiuDatabase::class.java)
        .setQueryExecutor(dispatcher.asExecutor())
        .setTransactionExecutor(dispatcher.asExecutor())
        .allowMainThreadQueries()
        .build()
    repository = RoomAccountRepository(database.accountDao())
    transactionRepository = RoomTransactionRepository(database.transactionDao(), database.transactionTagDao(), database)
    viewModel = AccountsViewModel(repository, transactionRepository, FakePreferencesRepository(), Dispatchers.Unconfined)
  }

  @After
  fun tearDown() {
    database.close()
    Dispatchers.resetMain()
  }

  @Test
  fun creating_a_bank_card_and_loan_shows_the_correct_balances() = runTest(dispatcher) {
    repository.save(
      account("bank", "HDFC Savings", AccountType.BANK, opening = 1_00_000)
    )
    repository.save(
      account(
        "card",
        "HDFC Card",
        AccountType.CREDIT_CARD,
        opening = 30_000,
        creditLimit = 5_00_000,
      )
    )
    repository.save(account("loan", "Car Loan", AccountType.LOAN, opening = 5_00_000))
    advanceUntilIdle()

    val state =
      viewModel.uiState.first { it is AccountsUiState.Content } as AccountsUiState.Content
    val byId = state.accounts.associateBy { it.account.id }

    assertEquals(1_00_000L, byId.getValue("bank").balance.netMinorUnits)
    assertEquals(30_000L, byId.getValue("card").balance.owedMinorUnits)
    assertEquals(5_00_000L, byId.getValue("loan").balance.owedMinorUnits)
  }

  @Test
  fun reconciling_a_card_persists_and_updates_the_list() = runTest(dispatcher) {
    repository.save(
      account(
        "card",
        "HDFC Card",
        AccountType.CREDIT_CARD,
        opening = 30_000,
        creditLimit = 5_00_000,
      )
    )
    advanceUntilIdle()
    val card = repository.getAccount("card")!!
    viewModel.startEdit(AccountUi(card, BalanceCalculator.balance(card, emptyList())))
    viewModel.startReconcile()
    viewModel.onReconcileInputChange("200")

    viewModel.confirmReconcile()
    advanceUntilIdle()

    val updated = repository.getAccount("card")!!
    assertEquals(10_000L, updated.adjustmentMinorUnits)
    val state =
      viewModel.uiState.first { it is AccountsUiState.Content } as AccountsUiState.Content
    assertEquals(20_000L, state.accounts.single().balance.owedMinorUnits)
  }

  @Test
  fun an_expense_reduces_the_account_balance() = runTest(dispatcher) {
    repository.save(account("bank", "HDFC Savings", AccountType.BANK, opening = 1_00_000))
    transactionRepository.save(
      Transaction(
        id = "tx",
        accountId = "bank",
        categoryId = "food",
        amountMinorUnits = 25_000,
        type = TransactionType.EXPENSE,
        date = LocalDate.of(2026, 12, 8),
      )
    )
    advanceUntilIdle()

    val state =
      viewModel.uiState.first { it is AccountsUiState.Content } as AccountsUiState.Content

    assertEquals(75_000L, state.accounts.single().balance.netMinorUnits)
  }

  @Test
  fun archiving_the_only_account_returns_the_empty_state() = runTest(dispatcher) {    repository.save(account("cash", "Cash", AccountType.CASH, opening = 5_000))
    advanceUntilIdle()
    val cash = repository.getAccount("cash")!!
    viewModel.startEdit(AccountUi(cash, BalanceCalculator.balance(cash, emptyList())))

    viewModel.archive()
    advanceUntilIdle()

    assertEquals(AccountsUiState.Empty, viewModel.uiState.first { it !is AccountsUiState.Loading })
  }

  private fun account(
    id: String,
    name: String,
    type: AccountType,
    opening: Long,
    creditLimit: Long? = null,
  ) =
    Account(
      id = id,
      name = name,
      type = type,
      currency = Currencies.INR,
      openingBalanceMinorUnits = opening,
      creditLimitMinorUnits = creditLimit,
    )
}
