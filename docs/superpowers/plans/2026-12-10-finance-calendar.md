# Finance Calendar Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the Calendar placeholder with a spending month grid whose day totals match the ledger and whose day sheet shows every transaction.

**Architecture:** A pure `CalendarCalculator` buckets transactions into a `CalendarMonth`; a Hilt `CalendarViewModel` combines repositories, month state, and the default currency; a single Compose screen renders the grid, states, and a `ModalBottomSheet`. Navigation3 carries an optional year/month from the dock or Home's month pill.

**Tech Stack:** Kotlin 2.3.20, Compose (BOM 2026.03.01), Material3, Hilt, Navigation3, `java.time`, Robolectric Compose tests, JUnit 4.

**Spec:** [`docs/superpowers/specs/2026-12-10-finance-calendar-design.md`](../specs/2026-12-10-finance-calendar-design.md)

## Global Constraints

- minSdk 26; compileSdk/targetSdk 36; Gradle 9.1.0; AGP 9.0.1; JDK 21.
- No new dependencies — the calendar is Compose + `java.time`.
- All user-facing strings in `app/src/main/res/values/strings.xml`.
- Money only through `AmountText`; grouping follows `LocalGrouping`.
- Quiet Ledger tokens only: IBM Plex, 20dp cards, white-on-paper / deep-ink surfaces, emerald accent.
- Day targets at least 48dp; every day cell has a spoken content description.
- New directories get a `README.md`.
- TDD: failing test → verify red → minimal code → verify green → commit.
- Conventional Commits, one logical change per commit. **Do not push.**

## Review Focus

- **Week alignment:** a month must start under the locale's real first weekday; an off-by-one offset makes every heat cell land on the wrong date.
- **Leap day and month boundaries:** 29 February 2028 is a real bucket; 1 March must never appear in February's report.
- **P2P and transfer legs:** they must count as events in the sheet but contribute **zero** to heat and month spend.
- **Currency isolation:** transactions on USD accounts must never appear in, or inflate, an INR calendar.
- **Large text:** at 200% font scale and 360dp width, day numbers, the legend, and sheet rows must remain legible and tappable.

---

### Task 1: Calendar domain model and calculator

**Files:**
- Create: `app/src/main/kotlin/com/chiu/finance/domain/calendar/CalendarModels.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/domain/calendar/CalendarCalculator.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/domain/calendar/README.md`
- Test: `app/src/test/kotlin/com/chiu/finance/domain/calendar/CalendarCalculatorTest.kt`

**Interfaces:**
- Consumes: `Account`, `Transaction`, `SpendingCalculator.isSpending`, `Currency`.
- Produces:
  - `data class CalendarDay(val date: LocalDate, val spendMinorUnits: Long, val eventCount: Int)`
  - `data class CalendarMonth(val yearMonth: YearMonth, val currency: Currency, val days: List<CalendarDay>, val monthSpendMinorUnits: Long, val maxDaySpendMinorUnits: Long)`
  - `CalendarCalculator.build(yearMonth: YearMonth, currency: Currency, accounts: List<Account>, transactions: List<Transaction>): CalendarMonth`
  - `CalendarCalculator.leadingBlanks(yearMonth: YearMonth, firstDayOfWeek: DayOfWeek): Int`

- [ ] **Step 1: Write the failing tests**

```kotlin
package com.chiu.finance.domain.calendar

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.SpendingCalculator
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarCalculatorTest {

  private val bank = Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0)
  private val usd = Account("usd", "US", AccountType.BANK, Currencies.USD, 0)
  private val december = YearMonth.of(2026, 12)

  @Test
  fun transaction_is_placed_on_its_correct_day() {
    val report =
      CalendarCalculator.build(
        december,
        Currencies.INR,
        listOf(bank),
        listOf(tx("rent", 15_00_000, LocalDate.of(2026, 12, 5))),
      )

    assertEquals(15_00_000L, report.days.first { it.date.dayOfMonth == 5 }.spendMinorUnits)
    assertEquals(0L, report.days.first { it.date.dayOfMonth == 4 }.spendMinorUnits)
  }

  @Test
  fun same_day_spending_is_summed() {
    val report =
      CalendarCalculator.build(
        december,
        Currencies.INR,
        listOf(bank),
        listOf(
          tx("food", 25_000, LocalDate.of(2026, 12, 2)),
          tx("cab", 15_000, LocalDate.of(2026, 12, 2)),
        ),
      )

    val day = report.days.first { it.date.dayOfMonth == 2 }
    assertEquals(40_000L, day.spendMinorUnits)
    assertEquals(2, day.eventCount)
  }

  @Test
  fun calendar_day_total_matches_the_ledger() {
    val rows =
      listOf(
        tx("a", 30_000, LocalDate.of(2026, 12, 2)),
        tx("b", 20_000, LocalDate.of(2026, 12, 2)),
        tx("c", 10_000, LocalDate.of(2026, 12, 20)),
        tx("p2p", 99_000, LocalDate.of(2026, 12, 3), spendClass = SpendClass.P2P),
        tx("salary", 1_00_000, LocalDate.of(2026, 12, 1), type = TransactionType.INCOME, categoryId = "salary"),
      )

    val report = CalendarCalculator.build(december, Currencies.INR, listOf(bank), rows)

    assertEquals(60_000L, report.monthSpendMinorUnits)
    assertEquals(SpendingCalculator.total(rows, Currencies.INR), report.monthSpendMinorUnits)
  }

  @Test
  fun p2p_and_income_are_excluded_from_spend_but_count_as_events() {
    val report =
      CalendarCalculator.build(
        december,
        Currencies.INR,
        listOf(bank),
        listOf(
          tx("food", 10_000, LocalDate.of(2026, 12, 2)),
          tx("p2p", 5_000, LocalDate.of(2026, 12, 2), spendClass = SpendClass.P2P),
          tx("salary", 50_000, LocalDate.of(2026, 12, 2), type = TransactionType.INCOME, categoryId = "salary"),
        ),
      )

    val day = report.days.first { it.date.dayOfMonth == 2 }
    assertEquals(10_000L, day.spendMinorUnits)
    assertEquals(3, day.eventCount)
    assertEquals(10_000L, report.monthSpendMinorUnits)
  }

  @Test
  fun transfers_count_as_events_without_spend() {
    val report =
      CalendarCalculator.build(
        december,
        Currencies.INR,
        listOf(bank),
        listOf(
          tx(
            "out",
            20_000,
            LocalDate.of(2026, 12, 4),
            type = TransactionType.TRANSFER_OUT,
            categoryId = "transfer",
            transferGroupId = "group-1",
          ),
          tx(
            "in",
            20_000,
            LocalDate.of(2026, 12, 4),
            type = TransactionType.TRANSFER_IN,
            categoryId = "transfer",
            transferGroupId = "group-1",
          ),
        ),
      )

    val day = report.days.first { it.date.dayOfMonth == 4 }
    assertEquals(0L, day.spendMinorUnits)
    assertEquals(2, day.eventCount)
    assertEquals(0L, report.monthSpendMinorUnits)
  }

  @Test
  fun other_currency_accounts_are_excluded() {
    val rows =
      listOf(
        tx("inr", 30_000, LocalDate.of(2026, 12, 2)),
        tx("usd", 2_000, LocalDate.of(2026, 12, 2), accountId = "usd"),
      )

    val inr = CalendarCalculator.build(december, Currencies.INR, listOf(bank, usd), rows)
    val reportUsd = CalendarCalculator.build(december, Currencies.USD, listOf(bank, usd), rows)

    assertEquals(30_000L, inr.monthSpendMinorUnits)
    assertEquals(1, inr.days.first { it.date.dayOfMonth == 2 }.eventCount)
    assertEquals(2_000L, reportUsd.monthSpendMinorUnits)
    assertEquals(1, reportUsd.days.first { it.date.dayOfMonth == 2 }.eventCount)
  }

  @Test
  fun month_boundaries_and_leap_day_are_handled() {
    val leap =
      CalendarCalculator.build(
        YearMonth.of(2028, 2),
        Currencies.INR,
        listOf(bank),
        listOf(
          tx("leap", 10_000, LocalDate.of(2028, 2, 29)),
          tx("first", 5_000, LocalDate.of(2028, 2, 1)),
          tx("march", 7_000, LocalDate.of(2028, 3, 1)),
        ),
      )

    assertEquals(29, leap.days.size)
    assertEquals(10_000L, leap.days.last().spendMinorUnits)
    assertEquals(15_000L, leap.monthSpendMinorUnits)

    val normal = CalendarCalculator.build(YearMonth.of(2027, 2), Currencies.INR, listOf(bank), emptyList())
    assertEquals(28, normal.days.size)
  }

  @Test
  fun empty_month_returns_every_day_with_zero_spend() {
    val report = CalendarCalculator.build(december, Currencies.INR, listOf(bank), emptyList())

    assertEquals(31, report.days.size)
    assertTrue(report.days.all { it.spendMinorUnits == 0L && it.eventCount == 0 })
    assertEquals(0L, report.monthSpendMinorUnits)
    assertEquals(0L, report.maxDaySpendMinorUnits)
  }

  @Test
  fun leading_blanks_follow_the_locale_week_start() {
    val february2027 = YearMonth.of(2027, 2) // 1 February 2027 is a Monday
    assertEquals(0, CalendarCalculator.leadingBlanks(february2027, DayOfWeek.MONDAY))
    assertEquals(1, CalendarCalculator.leadingBlanks(february2027, DayOfWeek.SUNDAY))
    assertEquals(6, CalendarCalculator.leadingBlanks(YearMonth.of(2026, 3), DayOfWeek.MONDAY))
  }

  private fun tx(
    id: String,
    amount: Long,
    date: LocalDate,
    type: TransactionType = TransactionType.EXPENSE,
    categoryId: String = "food",
    accountId: String = "bank",
    spendClass: SpendClass = SpendClass.SPEND,
    transferGroupId: String? = null,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = type,
      date = date,
      transferGroupId = transferGroupId,
      spendClass = spendClass,
    )
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `source scripts/dev-env.sh && ./gradlew testDebugUnitTest --tests "com.chiu.finance.domain.calendar.CalendarCalculatorTest"`
Expected: FAIL — unresolved references to `CalendarCalculator`, `CalendarMonth`.

- [ ] **Step 3: Implement the models and calculator**

`CalendarModels.kt`:

```kotlin
package com.chiu.finance.domain.calendar

import com.chiu.finance.core.money.Currency
import java.time.LocalDate
import java.time.YearMonth

data class CalendarDay(
  val date: LocalDate,
  val spendMinorUnits: Long,
  val eventCount: Int,
)

data class CalendarMonth(
  val yearMonth: YearMonth,
  val currency: Currency,
  val days: List<CalendarDay>,
  val monthSpendMinorUnits: Long,
  val maxDaySpendMinorUnits: Long,
)
```

`CalendarCalculator.kt` uses `SpendingCalculator.isSpending`, filters to accounts whose
`currency == currency`, buckets by `date`, and emits every day of the month via
`yearMonth.lengthOfMonth()`. `monthSpendMinorUnits` is the sum of day spend;
`maxDaySpendMinorUnits` is `days.maxOfOrNull { it.spendMinorUnits } ?: 0L`.
`leadingBlanks` returns `(yearMonth.atDay(1).dayOfWeek.value - firstDayOfWeek.value + 7) % 7`.

Add `domain/calendar/README.md` describing the two questions the module answers: spending
per day (P2P excluded) and events per day (all transaction legs), plus the no-Android rule.

- [ ] **Step 4: Run tests to verify they pass**

Run: `source scripts/dev-env.sh && ./gradlew testDebugUnitTest --tests "com.chiu.finance.domain.calendar.CalendarCalculatorTest"`
Expected: PASS, 9 tests.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/domain/calendar app/src/test/kotlin/com/chiu/finance/domain/calendar
git commit -m "feat(calendar): add day spend calculator"
```

---

### Task 2: Calendar view model

**Files:**
- Create: `app/src/main/kotlin/com/chiu/finance/ui/calendar/CalendarViewModel.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/calendar/README.md`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/calendar/CalendarViewModelTest.kt`

**Interfaces:**
- Consumes: Task 1 models and calculator; `AccountRepository`, `TransactionRepository`,
  `CategoryRepository`, `PreferencesRepository`; `Clock`.
- Produces:
  - `sealed interface CalendarUiState` with `Loading`, `Error`,
    `data class Empty(val currency: Currency)`, and
    `data class Content(val month: CalendarMonth, val rowsByDay: Map<LocalDate, List<CalendarRow>>, val isCurrentMonth: Boolean, val today: LocalDate)`
  - `data class CalendarRow(val transaction: Transaction, val account: Account, val category: Category?)`
  - `@HiltViewModel class CalendarViewModel @Inject constructor(accountRepository, transactionRepository, categoryRepository, preferencesRepository, clock)`
  - `fun openMonthOnce(yearMonth: YearMonth)`, `fun previous()`, `fun next()`, `fun today()`

- [ ] **Step 1: Write the failing tests**

```kotlin
package com.chiu.finance.ui.calendar

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val categories = FakeCategoryRepository()
  private val preferences = FakePreferencesRepository()
  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private lateinit var viewModel: CalendarViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    accounts.accounts.value =
      listOf(
        Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0),
        Account("usd", "US", AccountType.BANK, Currencies.USD, 0),
      )
    transactions.transactions.value =
      listOf(
        tx("food", 30_000, TransactionType.EXPENSE, "food", LocalDate.of(2026, 12, 2), "bank"),
        tx("usd", 2_000, TransactionType.EXPENSE, "food", LocalDate.of(2026, 12, 2), "usd"),
        tx("p2p", 10_000, TransactionType.EXPENSE, "other", LocalDate.of(2026, 12, 3), "bank", SpendClass.P2P),
      )
    viewModel = CalendarViewModel(accounts, transactions, categories, preferences, clock)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun content_uses_the_default_currency_and_builds_day_rows() = runTest(dispatcher) {
    val state = content()

    assertEquals(YearMonth.of(2026, 12), state.month.yearMonth)
    assertEquals(Currencies.INR, state.month.currency)
    assertEquals(30_000L, state.month.days.first { it.date.dayOfMonth == 2 }.spendMinorUnits)
    assertEquals(1, state.rowsByDay.getValue(LocalDate.of(2026, 12, 2)).size)
    assertEquals(1, state.rowsByDay.getValue(LocalDate.of(2026, 12, 3)).size)
  }

  @Test
  fun previous_next_and_today_move_the_month() = runTest(dispatcher) {
    viewModel.next()
    advanceUntilIdle()
    assertEquals(YearMonth.of(2027, 1), content().month.yearMonth)

    viewModel.previous()
    advanceUntilIdle()
    assertEquals(YearMonth.of(2026, 12), content().month.yearMonth)

    viewModel.next()
    viewModel.next()
    viewModel.today()
    advanceUntilIdle()
    assertEquals(YearMonth.of(2026, 12), content().month.yearMonth)
  }

  @Test
  fun open_month_once_applies_only_the_first_initial_month() = runTest(dispatcher) {
    viewModel.openMonthOnce(YearMonth.of(2026, 10))
    advanceUntilIdle()
    assertEquals(YearMonth.of(2026, 10), content().month.yearMonth)

    viewModel.openMonthOnce(YearMonth.of(2026, 1))
    advanceUntilIdle()
    assertEquals(YearMonth.of(2026, 10), content().month.yearMonth)

    viewModel.next()
    advanceUntilIdle()
    assertEquals(YearMonth.of(2026, 11), content().month.yearMonth)
  }

  @Test
  fun preferences_choose_a_non_default_currency() = runTest(dispatcher) {
    viewModel = CalendarViewModel(
      accounts,
      transactions,
      categories,
      FakePreferencesRepository(UserPreferences(defaultCurrency = Currencies.USD)),
      clock,
    )

    val state = content()
    assertEquals(Currencies.USD, state.month.currency)
    assertEquals(2_000L, state.month.monthSpendMinorUnits)
  }

  @Test
  fun empty_when_no_account_matches_the_currency() = runTest(dispatcher) {
    accounts.accounts.value =
      listOf(Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0))
    viewModel = CalendarViewModel(
      accounts,
      transactions,
      categories,
      FakePreferencesRepository(UserPreferences(defaultCurrency = Currencies.USD)),
      clock,
    )

    val state = viewModel.uiState.first { it is CalendarUiState.Empty } as CalendarUiState.Empty
    assertEquals(Currencies.USD, state.currency)
  }

  private suspend fun content(): CalendarUiState.Content =
    viewModel.uiState.first { it is CalendarUiState.Content } as CalendarUiState.Content

  private fun tx(
    id: String,
    amount: Long,
    type: TransactionType,
    categoryId: String,
    date: LocalDate,
    accountId: String,
    spendClass: SpendClass = SpendClass.SPEND,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = type,
      date = date,
      spendClass = spendClass,
    )
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `source scripts/dev-env.sh && ./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.calendar.CalendarViewModelTest"`
Expected: FAIL — unresolved `CalendarViewModel`.

- [ ] **Step 3: Implement the view model**

- `month = MutableStateFlow(YearMonth.now(clock))`.
- `currency = MutableStateFlow<Currency?>(null)`; collect `preferencesRepository.preferences`
  in `init` and set it once from `defaultCurrency`.
- Combine accounts, transactions, categories, month, currency.
  - null currency → `Loading`.
  - no account in that currency → `Empty(currency)`.
  - else build `CalendarCalculator.build(...)`, an `accountById` map for that currency, and
    `rowsByDay = transactions.filter { accountId in map && YearMonth.from(date) == month }.groupBy { it.date }.mapValues { rows -> rows.map { CalendarRow(it, accountById.getValue(it.accountId), categoriesById[it.categoryId]) } }`.
  - `isCurrentMonth = month == YearMonth.now(clock)`; `today = LocalDate.now(clock)`.
- `.catch { emit(Error) }.stateIn(viewModelScope, WhileSubscribed(5_000), Loading)`.
- `openMonthOnce` guards with a `private var initialMonthApplied = false`.
- `previous`/`next` use `minusMonths`/`plusMonths`; `today` sets `YearMonth.now(clock)`.
- Add `ui/calendar/README.md` describing state ownership and the "spend vs events" split.

- [ ] **Step 4: Run tests to verify they pass**

Run: `source scripts/dev-env.sh && ./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.calendar.CalendarViewModelTest"`
Expected: PASS, 5 tests.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/calendar app/src/test/kotlin/com/chiu/finance/ui/calendar
git commit -m "feat(calendar): add calendar view model"
```

---

### Task 3: Calendar screen, grid, and day sheet

**Files:**
- Create: `app/src/main/kotlin/com/chiu/finance/ui/calendar/CalendarScreen.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/calendar/README.md`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/calendar/CalendarScreenTest.kt`

**Interfaces:**
- Consumes: `CalendarViewModel`, `CalendarUiState.Content`, `CalendarRow`, `ChiuEmptyState`,
  `AmountText`, `ChiuIcons`, `effectiveGrouping`/`LocalGrouping`.
- Produces:
  - `@Composable fun CalendarScreen(viewModel: CalendarViewModel, initialMonth: YearMonth? = null, onOpenAccounts: () -> Unit, modifier: Modifier = Modifier)`
  - Private `CalendarContent`, day cells tagged `calendar-day-<LocalDate>`, month pill text
    `MMMM yyyy`, arrows reusing `previous_period`/`next_period`.

- [ ] **Step 1: Write the failing UI tests**

```kotlin
package com.chiu.finance.ui.calendar

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakePreferencesRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.theme.ChiuTheme
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CalendarScreenTest {

  @get:Rule val compose = createComposeRule()

  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
  private lateinit var viewModel: CalendarViewModel

  @Before
  fun setUp() {
    accounts.accounts.value =
      listOf(Account("bank", "HDFC Savings", AccountType.BANK, Currencies.INR, 0))
    transactions.transactions.value =
      listOf(
        tx("food", "Cafe Coffee Day", 30_000, LocalDate.of(2026, 12, 2)),
        tx("p2p", "Asha", 10_000, LocalDate.of(2026, 12, 2), spendClass = SpendClass.P2P),
        tx("salary", "Salary", 1_00_000, LocalDate.of(2026, 12, 2), type = TransactionType.INCOME, categoryId = "salary"),
        tx("usd", "US coffee", 2_000, LocalDate.of(2026, 12, 2), accountId = "usd"),
      )
    viewModel = CalendarViewModel(accounts, transactions, FakeCategoryRepository(), FakePreferencesRepository(), clock)
  }

  @Test
  fun tapping_a_day_opens_that_days_transactions() {
    setScreen()
    compose.onNodeWithTag("calendar-day-2026-12-02").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Cafe Coffee Day").fetchSemanticsNodes().isNotEmpty()
    }

    compose.onNodeWithText("Cafe Coffee Day").assertExists()
    compose.onNodeWithText("Asha").assertExists()
    compose.onNodeWithText("Spent").assertExists()
    compose.onNodeWithText("Net").assertExists()
  }

  @Test
  fun empty_day_sheet_says_no_transactions() {
    setScreen()
    compose.onNodeWithTag("calendar-day-2026-12-15").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("No transactions on this day.").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("No transactions on this day.").assertExists()
  }

  @Test
  fun month_arrows_change_the_visible_month() {
    setScreen()
    compose.onNodeWithContentDescription("Next period").performClick()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("January 2027").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithText("January 2027").assertExists()
  }

  @Test
  fun day_cells_expose_spoken_descriptions() {
    setScreen()
    compose.waitUntil(5_000) {
      compose.onAllNodesWithContentDescription("2 December", substring = true)
        .fetchSemanticsNodes().isNotEmpty()
    }
  }

  @Test
  fun grid_survives_200_percent_font_scale() {
    compose.setContent {
      val base = LocalDensity.current
      CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
        ChiuTheme { CalendarScreen(viewModel, onOpenAccounts = {}) }
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("December 2026").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("calendar-day-2026-12-02").assertIsDisplayed()
  }

  private fun setScreen() {
    compose.setContent { ChiuTheme { CalendarScreen(viewModel, onOpenAccounts = {}) } }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("December 2026").fetchSemanticsNodes().isNotEmpty()
    }
  }

  private fun tx(
    id: String,
    merchant: String,
    amount: Long,
    date: LocalDate,
    type: TransactionType = TransactionType.EXPENSE,
    categoryId: String = "food",
    accountId: String = "bank",
    spendClass: SpendClass = SpendClass.SPEND,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = amount,
      type = type,
      date = date,
      merchant = merchant,
      spendClass = spendClass,
    )
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `source scripts/dev-env.sh && ./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.calendar.CalendarScreenTest"`
Expected: FAIL — unresolved `CalendarScreen`.

- [ ] **Step 3: Implement the screen and strings**

Add to `strings.xml`:

```xml
<string name="calendar_spent_in">Spent in %1$s</string>
<string name="calendar_no_spending">No spending recorded in %1$s.</string>
<string name="calendar_less">Less</string>
<string name="calendar_more">More</string>
<string name="calendar_today">Today</string>
<string name="calendar_spent">Spent</string>
<string name="calendar_net">Net</string>
<string name="calendar_no_transactions">No transactions on this day.</string>
<string name="calendar_empty_title">No accounts in %1$s</string>
<string name="calendar_empty_body">Add an account to see its days here.</string>
<string name="calendar_day_with_spend">%1$s: spent %2$s</string>
<string name="calendar_day_no_spend">%1$s: no spending</string>
<plurals name="calendar_day_event_count">
  <item quantity="one">%1$d transaction</item>
  <item quantity="other">%1$d transactions</item>
</plurals>
```

Implementation notes:

- `Scaffold` with `TopAppBar(title = dock_calendar)` and `containerColor = background`.
- Loading/Error follow the other screens; Empty uses
  `ChiuEmptyState(icon = ChiuIcons.calendar, title = stringResource(R.string.calendar_empty_title, state.currency.code), body = stringResource(R.string.calendar_empty_body), actionLabel = stringResource(R.string.add_account), onAction = onOpenAccounts)`.
- Content: scrollable `Column`. Month row = previous `IconButton`, pill `Surface` with
  `Text(month.yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)))`, next
  `IconButton`, and a `Today` `TextButton` when `!isCurrentMonth`.
- Summary + legend row; then a `Card` holding weekday labels and week rows.
- Week start = `WeekFields.of(Locale.getDefault()).firstDayOfWeek`; offset from
  `CalendarCalculator.leadingBlanks(...)`; pad the cell list to a multiple of 7.
- `heatLevel(day, max) = if (day.spend == 0L || max == 0L) 0 else ceil(4.0 * day.spend / max).toInt().coerceIn(1, 4)`.
  Cell background `primary.copy(alpha = 0.08f + 0.06f * heat)` for heat > 0.
- Cell modifier: `weight(1f).aspectRatio(1f).padding(2.dp).clip(RoundedCornerShape(12.dp))`,
  today border 1.5dp primary, `clickable { selectedDay = day.date }`,
  `testTag("calendar-day-${day.date}")`, and `semantics(mergeDescendants = true)` with the
  spoken description built from `calendar_day_with_spend`/`calendar_day_no_spend` plus the
  `calendar_day_event_count` plural.
- Activity dot (4dp primary circle) when `eventCount > 0 && spend == 0`.
- Sheet: `ModalBottomSheet(onDismissRequest = { selectedDay = null })`; extract
  `internal fun DaySheetContent(date, day, rows, currency)` so a preview can render it.
  Header date via `DateTimeFormatter.ofPattern("d MMMM yyyy", locale)`, Spent + Net stats,
  divider, then rows. Row label = `merchant ?: if (isTransfer) transfer else category?.name ?: uncategorized`;
  supporting line = account name + transfer direction (or category, P2P short). Signed
  amount: expense/transfer-out negative, income/transfer-in positive, legacy transfer 0.
  Empty day shows `calendar_no_transactions`.
- Previews: `CalendarContentPreview` (light + dark) with a hand-built `CalendarMonth` for
  December 2026, and `CalendarDaySheetPreview` for the sheet body. Wrap in
  `ChiuTheme { Surface(color = MaterialTheme.colorScheme.background) { ... } }` so dark
  previews are truthful.
- Update `ui/calendar/README.md` with the screen's responsibilities and preview FQNs.

- [ ] **Step 4: Run tests to verify they pass**

Run: `source scripts/dev-env.sh && ./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.calendar.CalendarScreenTest"`
Expected: PASS, 5 tests.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/calendar app/src/main/res/values/strings.xml app/src/test/kotlin/com/chiu/finance/ui/calendar
git commit -m "feat(calendar): add month grid and day sheet"
```

---

### Task 4: Navigation, Home entry, and placeholder removal

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/NavigationKeys.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/Navigation.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/MainActivity.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/dashboard/DashboardScreen.kt`
- Delete: `app/src/main/kotlin/com/chiu/finance/ui/placeholder/PlaceholderScreen.kt`
- Modify: `app/src/main/res/values/strings.xml` (remove `calendar_placeholder`)
- Test: `app/src/test/kotlin/com/chiu/finance/ui/dashboard/DashboardCalendarEntryTest.kt`

**Interfaces:**
- Consumes: `CalendarScreen`, `CalendarViewModel`, Task 3's screen.
- Produces:
  - `@Serializable data class Calendar(val year: Int? = null, val month: Int? = null) : NavKey`
  - `DashboardScreen(..., onOpenCalendar: (YearMonth) -> Unit, ...)`
  - month pill test tag `dashboard-month-pill`

- [ ] **Step 1: Write the failing Home entry test**

```kotlin
package com.chiu.finance.ui.dashboard

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.RecordTransfer
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeSavedTransactionRepository
import com.chiu.finance.testing.FakeTransactionRepository
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import java.time.Clock
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DashboardCalendarEntryTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun tapping_the_month_pill_opens_that_month() {
    val clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC)
    val accounts = FakeAccountRepository().apply {
      accounts.value =
        listOf(Account("bank", "Bank", AccountType.BANK, Currencies.INR, 0))
    }
    val transactions = FakeTransactionRepository()
    val categories = FakeCategoryRepository()
    val dashboard = DashboardViewModel(accounts, transactions, categories, clock)
    val addTransaction =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        RecordTransfer(transactions, clock),
        clock,
        FakeSavedTransactionRepository(),
      )
    var opened: YearMonth? = null

    compose.setContent {
      ChiuTheme {
        DashboardScreen(
          viewModel = dashboard,
          addTransactionViewModel = addTransaction,
          onOpenAccounts = {},
          onAddAccount = {},
          onOpenLedger = {},
          onOpenFlow = {},
          onOpenCalendar = { opened = it },
          onOpenSettings = {},
        )
      }
    }
    compose.waitUntil(5_000) {
      compose.onAllNodesWithText("Dec 2026").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("dashboard-month-pill").performClick()

    assertEquals(YearMonth.of(2026, 12), opened)
  }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `source scripts/dev-env.sh && ./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.dashboard.DashboardCalendarEntryTest"`
Expected: FAIL — no `onOpenCalendar` parameter / no tag.

- [ ] **Step 3: Wire navigation and the Home pill**

- `NavigationKeys.kt`: change `Calendar` to the data class above.
- `DashboardScreen.kt`: add `onOpenCalendar: (YearMonth) -> Unit`; thread it through
  `DashboardContent` → `PeriodHeader`. In `PeriodHeader`, add
  `onOpenCalendar: (() -> Unit)?`; apply `Modifier.clickable(onClick = onOpenCalendar)` and
  `Modifier.testTag("dashboard-month-pill")` to the pill only when non-null. In
  `DashboardContent`, pass a lambda for `DashboardRange.MONTH` using
  `YearMonth.from(report.period.endInclusive)`; pass null for Year/Custom.
- `MainActivity.kt`: add `private val calendarViewModel: CalendarViewModel by viewModels()`
  and pass it to `MainNavigation`.
- `Navigation.kt`: add the parameter; replace the placeholder entry with
  `entry<Calendar> { key -> CalendarScreen(viewModel = calendarViewModel, initialMonth = if (key.year != null && key.month != null) YearMonth.of(key.year, key.month) else null, onOpenAccounts = { switchTab(Accounts) }) }`.
  Update the dock `when` to `is Calendar`; dock selection becomes `switchTab(Calendar())`;
  Home passes `onOpenCalendar = { ym -> backStack.add(Calendar(ym.year, ym.monthValue)) }`.
  Remove the `PlaceholderScreen` import.
- Delete `ui/placeholder/PlaceholderScreen.kt` (Calendar was its only user) and the
  `calendar_placeholder` string.
- Update the dashboard preview call with `onOpenCalendar = {}`.

- [ ] **Step 4: Run tests and build**

Run: `source scripts/dev-env.sh && ./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.dashboard.DashboardCalendarEntryTest" assembleDebug`
Expected: PASS, build successful.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance app/src/main/res/values/strings.xml app/src/test/kotlin/com/chiu/finance/ui/dashboard
git commit -m "feat(calendar): wire dock and home entry"
```

---

### Task 5: Verify, render, and close Phase 7

**Files:**
- Modify: `progress.md`
- Modify: `HANDOFF.md`
- Modify: `CHANGELOG.md`
- Modify: `docs/UI_AUDIT.md` (only if a finding is discovered)

**Interfaces:**
- Consumes: all previous tasks.
- Produces: phase status with evidence; light/dark screenshots in `/tmp/chiu-calendar/`.

- [ ] **Step 1: Run the full verification**

Run:

```bash
source scripts/dev-env.sh
./gradlew testDebugUnitTest assembleDebug lintDebug
```

Expected: `BUILD SUCCESSFUL`; 245+ tests; lint 0 errors (warnings: dependency updates and
pre-existing unused strings only).

- [ ] **Step 2: Render the calendar previews**

```bash
rm -rf /tmp/chiu-calendar && mkdir -p /tmp/chiu-calendar
android --sdk=/tmp/android-sdk preview render :app \
  --fqn com.chiu.finance.ui.calendar.CalendarScreenKt.CalendarContentPreview \
  --fqn com.chiu.finance.ui.calendar.CalendarScreenKt.CalendarDaySheetPreview \
  --output=/tmp/chiu-calendar
```

Review at least: month label, weekday header alignment, heat levels, today ring, legend,
empty day, sheet stats and signed rows, light and dark. If anything clips at 200% font,
fix before documenting.

- [ ] **Step 3: Update the project docs**

- `progress.md`: Phase 7 row → **Done (code)** with the test/lint evidence and a session-log
  entry (what shipped, what was verified, local-only commits).
- `HANDOFF.md`: Phase 7 → Done; Phase 8 → Next; refresh the commit list and verification
  paragraph; remove the “Calendar placeholder” deferral.
- `CHANGELOG.md`: add the calendar under `### Added`.
- Keep `docs/Chiu.md` as the plan; do not mark its checkbox.

- [ ] **Step 4: Commit**

```bash
git add progress.md HANDOFF.md CHANGELOG.md docs/UI_AUDIT.md
git commit -m "docs: mark phase 7 complete"
```

---

## Self-review notes

- Spec coverage: custom grid (Task 3), spending-only heat (Tasks 1–2), all-transaction sheet
  (Task 3), dock + Home entry (Task 4), states (Task 3), tests (Tasks 1–4), verification
  (Task 5).
- Deferred cleanly: reminders, editing from the sheet, currency switcher, swipe paging.
- Type names used consistently: `CalendarMonth`, `CalendarDay`, `CalendarRow`,
  `CalendarUiState.Content`, `openMonthOnce`, `leadingBlanks`.
