package com.chiu.finance.ui.transactions

import androidx.lifecycle.SavedStateHandle
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.domain.account.SpendClass
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
class TransactionsViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val categories = FakeCategoryRepository()
  private val tags =
    FakeTagRepository(
      listOf(
        Tag("tag-work", "Work"),
        Tag("tag-personal", "Personal"),
        Tag("tag-reimbursable", "Reimbursable"),
      )
    )
  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private lateinit var viewModel: TransactionsViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    accounts.accounts.value = listOf(bank())
    transactions.transactions.value = listOf(expense(), income(), transport())
    viewModel = TransactionsViewModel(accounts, transactions, categories, tags, clock, dispatcher, SavedStateHandle())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun process_death_restores_search_and_active_filters() = runTest(dispatcher) {
    val handle = SavedStateHandle()
    val first = TransactionsViewModel(accounts, transactions, categories, tags, clock, dispatcher, handle)
    advanceUntilIdle()
    first.onQueryChange("cafe")
    first.onFilterChange(TransactionFilter.EXPENSE)
    first.onFiltersChange(
      TransactionFilters(
        accountId = "bank",
        startDate = LocalDate.of(2026, 12, 1),
        endDate = LocalDate.of(2026, 12, 31),
        minAmountMinorUnits = 10_000,
        maxAmountMinorUnits = 50_000,
      )
    )

    val restored =
      TransactionsViewModel(accounts, transactions, categories, tags, clock, dispatcher, handle)
    advanceUntilIdle()

    assertEquals("cafe", restored.query.value)
    assertEquals(TransactionFilter.EXPENSE, restored.filter.value)
    assertEquals(
      TransactionFilters(
        accountId = "bank",
        startDate = LocalDate.of(2026, 12, 1),
        endDate = LocalDate.of(2026, 12, 31),
        minAmountMinorUnits = 10_000,
        maxAmountMinorUnits = 50_000,
      ),
      restored.filters.value,
    )
  }

  @Test
  fun empty_ledger_shows_the_empty_state() = runTest(dispatcher) {
    transactions.transactions.value = emptyList()

    assertEquals(TransactionsUiState.Empty, viewModel.uiState.first { it !is TransactionsUiState.Loading })
  }

  @Test
  fun transactions_are_grouped_by_date_newest_first() = runTest(dispatcher) {
    advanceUntilIdle()
    val state = content()

    assertEquals(
      listOf(LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 7)),
      state.days.map { it.date },
    )
    assertEquals(2, state.days.first().rows.size)
    assertEquals("Cafe", state.days.first().rows.first().transaction.merchant)
    assertEquals(Categories.Food, state.days.first().rows.first().category)
    assertEquals("Bank", state.days.first().rows.first().account.name)
  }

  @Test
  fun each_day_exposes_its_net_total() = runTest(dispatcher) {
    advanceUntilIdle()
    val state = content()

    assertEquals(-30_000L, state.days[0].netMinorUnits)
    assertEquals(1_00_000L, state.days[1].netMinorUnits)
  }

  @Test
  fun search_matches_merchant_note_category_and_account() = runTest(dispatcher) {
    viewModel.onQueryChange("cafe")
    advanceUntilIdle()
    assertEquals(1, content().days.sumOf { it.rows.size })

    viewModel.onQueryChange("lunch")
    advanceUntilIdle()
    assertEquals(1, content().days.sumOf { it.rows.size })

    viewModel.onQueryChange("food")
    advanceUntilIdle()
    assertEquals(1, content().days.sumOf { it.rows.size })

    viewModel.onQueryChange("bank")
    advanceUntilIdle()
    assertEquals(3, content().days.sumOf { it.rows.size })
  }

  @Test
  fun expense_filter_hides_income() = runTest(dispatcher) {
    viewModel.onFilterChange(TransactionFilter.EXPENSE)
    advanceUntilIdle()

    val state = content()

    assertEquals(2, state.days.sumOf { it.rows.size })
    assertEquals(1, state.days.size)
  }

  @Test
  fun this_months_spending_excludes_p2p_income_and_other_months() = runTest(dispatcher) {
    transactions.transactions.value =
      listOf(
        expense().copy(id = "spend", amountMinorUnits = 10_000),
        expense().copy(id = "p2p", amountMinorUnits = 50_000, spendClass = SpendClass.P2P),
        income().copy(id = "income", amountMinorUnits = 1_00_000),
        expense().copy(
          id = "old",
          amountMinorUnits = 30_000,
          date = LocalDate.of(2026, 11, 30),
        ),
      )
    advanceUntilIdle()

    val spending = viewModel.spendingThisMonth.first { it.isNotEmpty() }.single()
    assertEquals(10_000L, spending.totalMinorUnits)
    assertEquals(Currencies.INR, spending.currency)
  }

  @Test
  fun tag_filter_combines_with_the_type_filter() = runTest(dispatcher) {
    transactions.transactions.value =
      listOf(
        expense().copy(tagIds = listOf("tag-work")),
        expense().copy(id = "other", tagIds = listOf("tag-personal")),
      )
    advanceUntilIdle()

    viewModel.onTagFilterChange("tag-work")
    advanceUntilIdle()

    val rows = content().days.flatMap { it.rows }
    assertEquals(listOf("expense"), rows.map { it.transaction.id })
  }

  @Test
  fun account_and_category_filters_select_only_matching_rows() = runTest(dispatcher) {
    accounts.accounts.value = listOf(bank(), bank("bank2"))
    transactions.transactions.value =
      listOf(expense(), expense().copy(id = "other", accountId = "bank2", categoryId = "transport"))
    advanceUntilIdle()

    viewModel.onFiltersChange(TransactionFilters(accountId = "bank2"))
    advanceUntilIdle()
    assertEquals(listOf("other"), content().days.flatMap { it.rows }.map { it.transaction.id })

    viewModel.onFiltersChange(TransactionFilters(categoryId = "food"))
    advanceUntilIdle()
    assertEquals(listOf("expense"), content().days.flatMap { it.rows }.map { it.transaction.id })
  }

  @Test
  fun drilldown_filters_match_merchant_spend_class_and_currency_together() = runTest(dispatcher) {
    accounts.accounts.value =
      listOf(
        bank(),
        Account("usd", "USD", AccountType.BANK, Currencies.USD, 0),
      )
    transactions.transactions.value =
      listOf(
        expense().copy(id = "spend", merchant = "Cafe", spendClass = SpendClass.SPEND),
        expense().copy(id = "p2p", merchant = "Cafe", spendClass = SpendClass.P2P),
        expense().copy(id = "usd", accountId = "usd", merchant = "Cafe", spendClass = SpendClass.SPEND),
      )
    advanceUntilIdle()

    viewModel.onFiltersChange(
      TransactionFilters(merchant = "Cafe", spendClass = SpendClass.SPEND, currencyCode = "INR")
    )
    advanceUntilIdle()

    assertEquals(
      listOf("spend"),
      content().days.flatMap { it.rows }.map { it.transaction.id },
    )
  }

  @Test
  fun process_death_restores_drilldown_filter_fields() = runTest(dispatcher) {
    val handle = SavedStateHandle()
    val first =
      TransactionsViewModel(accounts, transactions, categories, tags, clock, dispatcher, handle)
    advanceUntilIdle()
    first.onFiltersChange(
      TransactionFilters(merchant = "Cafe", spendClass = SpendClass.SPEND, currencyCode = "INR")
    )

    val restored =
      TransactionsViewModel(accounts, transactions, categories, tags, clock, dispatcher, handle)

    assertEquals(
      TransactionFilters(merchant = "Cafe", spendClass = SpendClass.SPEND, currencyCode = "INR"),
      restored.filters.value,
    )
  }

  @Test
  fun date_and_amount_filters_are_inclusive() = runTest(dispatcher) {
    advanceUntilIdle()

    viewModel.onFiltersChange(
      TransactionFilters(
        startDate = LocalDate.of(2026, 12, 8),
        endDate = LocalDate.of(2026, 12, 8),
      )
    )
    advanceUntilIdle()
    assertEquals(
      setOf("expense", "transport"),
      content().days.flatMap { it.rows }.map { it.transaction.id }.toSet(),
    )

    viewModel.onFiltersChange(TransactionFilters(minAmountMinorUnits = 25_000))
    advanceUntilIdle()
    assertEquals(
      setOf("expense", "income"),
      content().days.flatMap { it.rows }.map { it.transaction.id }.toSet(),
    )

    viewModel.onFiltersChange(TransactionFilters(maxAmountMinorUnits = 5_000))
    advanceUntilIdle()
    assertEquals(listOf("transport"), content().days.flatMap { it.rows }.map { it.transaction.id })
  }

  @Test
  fun search_matches_tag_names_and_clearing_filters_restores_rows() = runTest(dispatcher) {
    transactions.transactions.value = listOf(expense().copy(tagIds = listOf("tag-work")))
    advanceUntilIdle()

    viewModel.onQueryChange("work")
    advanceUntilIdle()
    assertEquals(listOf("expense"), content().days.flatMap { it.rows }.map { it.transaction.id })

    viewModel.onQueryChange("")
    viewModel.onFiltersChange(TransactionFilters(categoryId = "salary"))
    advanceUntilIdle()
    assertEquals(TransactionsUiState.NoMatches, viewModel.uiState.first { it !is TransactionsUiState.Loading })

    viewModel.clearFilters()
    advanceUntilIdle()
    assertEquals(1, content().days.sumOf { it.rows.size })
  }

  @Test
  fun available_tags_are_only_the_ones_used_by_the_ledger() = runTest(dispatcher) {
    transactions.transactions.value =
      listOf(
        expense().copy(tagIds = listOf("tag-work", "tag-reimbursable")),
        expense().copy(id = "other", tagIds = listOf("tag-work")),
      )
    advanceUntilIdle()

    assertEquals(
      listOf("Reimbursable", "Work"),
      viewModel.availableTags.first { it.isNotEmpty() }.map { it.name },
    )
  }

  @Test
  fun a_history_row_resolves_its_tags() = runTest(dispatcher) {
    transactions.transactions.value = listOf(expense().copy(tagIds = listOf("tag-work")))
    advanceUntilIdle()

    assertEquals(listOf("Work"), content().days.single().rows.single().tags.map { it.name })
  }

  @Test
  fun selection_toggles_and_clears() = runTest(dispatcher) {
    viewModel.toggleSelection("expense")
    viewModel.toggleSelection("income")

    assertEquals(setOf("expense", "income"), viewModel.selectedIds.value)

    viewModel.toggleSelection("expense")
    assertEquals(setOf("income"), viewModel.selectedIds.value)

    viewModel.clearSelection()
    assertEquals(emptySet<String>(), viewModel.selectedIds.value)
  }

  @Test
  fun bulk_categorize_updates_every_selected_transaction_and_clears_the_selection() =
    runTest(dispatcher) {
      viewModel.toggleSelection("expense")
      viewModel.toggleSelection("transport")

      viewModel.bulkCategorize("rent")
      advanceUntilIdle()

      assertEquals(setOf("expense", "transport"), transactions.recategorizedIds.toSet())
      assertEquals("rent", transactions.recategorizedTo)
      assertEquals(emptySet<String>(), viewModel.selectedIds.value)
    }

  @Test
  fun bulk_categorize_emits_confirmation_data_and_undo_restores_original_categories() =
    runTest(dispatcher) {
      val events = mutableListOf<BulkCategorizeEvent>()
      val job =
        launch(UnconfinedTestDispatcher(testScheduler)) {
          viewModel.bulkEvents.collect { events += it }
        }
      viewModel.toggleSelection("expense")
      viewModel.toggleSelection("transport")

      viewModel.bulkCategorize("rent")
      advanceUntilIdle()
      val success = events.filterIsInstance<BulkCategorizeEvent.Success>().single()
      assertEquals(2, success.count)
      assertEquals("Rent", success.categoryName)
      assertEquals(setOf("food", "transport"), success.items.map { it.previousCategoryId }.toSet())

      viewModel.undoBulkCategorize(success.items)
      advanceUntilIdle()

      assertEquals("food", transactions.transactions.value.first { it.id == "expense" }.categoryId)
      assertEquals(
        "transport",
        transactions.transactions.value.first { it.id == "transport" }.categoryId,
      )
      assertTrue(events.any { it is BulkCategorizeEvent.Undone })
      job.cancel()
    }

  @Test
  fun a_custom_category_resolves_its_name() = runTest(dispatcher) {
    categories.categories.value += Category("custom", "Custom", CategoryKind.EXPENSE)
    transactions.transactions.value =
      listOf(
        Transaction(
          id = "custom-tx",
          accountId = "bank",
          categoryId = "custom",
          amountMinorUnits = 5_000,
          type = TransactionType.EXPENSE,
          date = LocalDate.of(2026, 12, 8),
        )
      )
    advanceUntilIdle()

    assertEquals("Custom", content().days.single().rows.single().category?.name)
  }

  @Test
  fun archived_accounts_still_name_their_history() = runTest(dispatcher) {
    accounts.accounts.value = listOf(bank(archived = true))
    advanceUntilIdle()

    val state = content()

    assertEquals("Bank", state.days.first().rows.first().account.name)
  }

  private suspend fun content(): TransactionsUiState.Content =
    viewModel.uiState.first { it is TransactionsUiState.Content } as TransactionsUiState.Content

  private fun bank(id: String = "bank", archived: Boolean = false) =
    Account(
      id = id,
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
      archived = archived,
    )

  private fun expense() =
    Transaction(
      id = "expense",
      accountId = "bank",
      categoryId = "food",
      amountMinorUnits = 25_000,
      type = TransactionType.EXPENSE,
      date = LocalDate.of(2026, 12, 8),
      merchant = "Cafe",
      note = "Lunch",
    )

  private fun income() =
    Transaction(
      id = "income",
      accountId = "bank",
      categoryId = "salary",
      amountMinorUnits = 1_00_000,
      type = TransactionType.INCOME,
      date = LocalDate.of(2026, 12, 7),
      note = "Dec salary",
    )

  private fun transport() =
    Transaction(
      id = "transport",
      accountId = "bank",
      categoryId = "transport",
      amountMinorUnits = 5_000,
      type = TransactionType.EXPENSE,
      date = LocalDate.of(2026, 12, 8),
    )
}
