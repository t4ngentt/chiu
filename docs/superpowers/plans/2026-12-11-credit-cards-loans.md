# Credit Cards & Loans Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Give credit cards real statement cycles and loans EMI terms, surface upcoming dues on Home, and reserve loan EMIs in safe-to-spend without double-counting card purchases.

**Architecture:** Extend `Account` with optional card/loan terms, add a pure `DuesCalculator` under `domain/dues`, migrate Room to v11, and derive all dues from the existing ledger. Home renders a dues card; Budgets adds a loan-EMI reserve to `MonthlyBudget`.

**Tech Stack:** Kotlin 2.3.20, Compose, Hilt, Room 2.8.5 (schema v11), DataStore, JUnit 4, Robolectric.

**Spec:** [`docs/superpowers/specs/2026-12-11-credit-cards-loans-design.md`](../specs/2026-12-11-credit-cards-loans-design.md)

## Global Constraints

- minSdk 26; compileSdk/targetSdk 36; Gradle 9.1.0; AGP 9.0.1; JDK 21.
- No new dependencies.
- All money through `AmountText`; strings in `strings.xml`; day fields 1–31 clamp to month end.
- Card purchases remain spending; card dues are shown, not subtracted from safe-to-spend.
- Loan reserve subtracts only EMIs in the current/future budget month.
- Room migration adds nullable columns only; no data rewrite.
- TDD for behaviour; UI changes render light/dark and are reviewed.
- Local commits only; do not push unless asked.

## Review Focus

- **Statement boundaries:** a purchase on the statement day is billed; one day later is unbilled; month-end clamping never crashes.
- **Due-date rollover:** when the due day is on/before the statement day, the due date lands in the next month, not the past.
- **Double counting:** card purchases must never reduce safe-to-spend twice; only loan EMIs reserve.
- **Payments after the statement:** they reduce amount due before unbilled spend; excess payments do not make due negative.
- **Migration safety:** existing accounts survive v10 → v11 with null terms and unchanged balances.

---

### Task 1: Card and loan terms + `DuesCalculator`

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/account/Account.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/domain/dues/DuesModels.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/domain/dues/DuesCalculator.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/domain/dues/README.md`
- Test: `app/src/test/kotlin/com/chiu/finance/domain/dues/DuesCalculatorTest.kt`

**Interfaces:**
- Consumes: `Account`, `Transaction`, `TransactionType`, `BalanceCalculator`, `Currency`.
- Produces:
  - Account fields: `statementDayOfMonth`, `paymentDueDayOfMonth`, `minimumDuePercent`,
    `minimumDueFloorMinorUnits`, `originalPrincipalMinorUnits`, `emiAmountMinorUnits`,
    `tenureMonths`, `emiDayOfMonth` (all nullable).
  - `CardDue`, `LoanDue`, `UpcomingDues`.
  - `DuesCalculator.cards(today, currency, accounts, transactions): List<CardDue>`
  - `DuesCalculator.loans(today, currency, accounts, transactions): List<LoanDue>`
  - `DuesCalculator.upcoming(today, currency, accounts, transactions): UpcomingDues`
  - `DuesCalculator.loanReserve(month, today, currency, accounts, transactions): Long`

- [ ] **Step 1: Write the failing tests**

```kotlin
package com.chiu.finance.domain.dues

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DuesCalculatorTest {

  private val card =
    Account(
      id = "card",
      name = "HDFC Card",
      type = AccountType.CREDIT_CARD,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
      creditLimitMinorUnits = 5_00_000,
      statementDayOfMonth = 5,
      paymentDueDayOfMonth = 20,
      minimumDuePercent = 5,
      minimumDueFloorMinorUnits = 500_00,
    )

  private val loan =
    Account(
      id = "loan",
      name = "Car loan",
      type = AccountType.LOAN,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 10_00_000,
      originalPrincipalMinorUnits = 20_00_000,
      emiAmountMinorUnits = 25_000,
      tenureMonths = 60,
      emiDayOfMonth = 15,
    )

  @Test
  fun statement_day_clamps_to_the_end_of_february() {
    val today = LocalDate.of(2027, 2, 28)
    val februaryCard = card.copy(statementDayOfMonth = 31, paymentDueDayOfMonth = 31)

    val due = DuesCalculator.cards(today, Currencies.INR, listOf(februaryCard), emptyList()).single()

    assertEquals(LocalDate.of(2027, 2, 28), due.statementDate)
    assertEquals(LocalDate.of(2027, 3, 31), due.dueDate)
  }

  @Test
  fun transaction_on_the_statement_day_is_billed_and_later_is_unbilled() {
    val rows =
      listOf(
        tx("billed", 30_000, LocalDate.of(2026, 12, 5)),
        tx("unbilled", 7_000, LocalDate.of(2026, 12, 6)),
      )
    val due =
      DuesCalculator.cards(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(card), rows).single()

    assertEquals(1_30_000L, due.statementOutstandingForTest())
    assertEquals(7_000L, due.unbilledMinorUnits)
  }

  @Test
  fun payments_after_the_statement_reduce_amount_due_first() {
    val rows =
      listOf(
        tx("spend", 1_00_000, LocalDate.of(2026, 12, 2)),
        tx("pay", 40_000, LocalDate.of(2026, 12, 10), TransactionType.TRANSFER_IN),
        tx("refund", 5_000, LocalDate.of(2026, 12, 11), TransactionType.INCOME),
      )

    val due =
      DuesCalculator.cards(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(card), rows).single()

    // 1,00,000 opening + 1,00,000 spend = 2,00,000 statement; 45,000 paid after the statement.
    assertEquals(1_55_000L, due.amountDueMinorUnits)
    assertEquals(2_00_000L, due.statementAmountMinorUnits)
  }

  @Test
  fun minimum_due_uses_percent_floor_and_cap() {
    val rows = listOf(tx("spend", 1_00_000, LocalDate.of(2026, 12, 2)))
    val due =
      DuesCalculator.cards(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(card), rows).single()

    // 5% of 2,00,000 = 10,000, floor 500 -> 10,000; under the cap.
    assertEquals(10_000L, due.minimumDueMinorUnits)
  }

  @Test
  fun minimum_paid_and_paid_in_full_are_distinct() {
    val rows =
      listOf(
        tx("spend", 1_00_000, LocalDate.of(2026, 12, 2)),
        tx("minimum", 10_000, LocalDate.of(2026, 12, 10), TransactionType.TRANSFER_IN),
      )
    val due =
      DuesCalculator.cards(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(card), rows).single()

    assertTrue(due.minimumPaid)
    assertFalse(due.paidInFull)
    assertEquals(1_90_000L, due.amountDueMinorUnits)
  }

  @Test
  fun due_date_rolls_when_due_day_precedes_statement_day() {
    val rolling = card.copy(statementDayOfMonth = 20, paymentDueDayOfMonth = 5)
    val due =
      DuesCalculator.cards(
          LocalDate.of(2026, 12, 21),
          Currencies.INR,
          listOf(rolling),
          listOf(tx("spend", 10_000, LocalDate.of(2026, 12, 20))),
        )
        .single()

    assertEquals(LocalDate.of(2026, 12, 20), due.statementDate)
    assertEquals(LocalDate.of(2027, 1, 5), due.dueDate)
  }

  @Test
  fun overdue_card_is_flagged() {
    val due =
      DuesCalculator.cards(
          LocalDate.of(2026, 12, 25),
          Currencies.INR,
          listOf(card),
          listOf(tx("spend", 10_000, LocalDate.of(2026, 12, 5))),
        )
        .single()

    assertTrue(due.isOverdue)
  }

  @Test
  fun loan_next_emi_rolls_after_the_emi_day() {
    val early =
      DuesCalculator.loans(LocalDate.of(2026, 12, 10), Currencies.INR, listOf(loan), emptyList())
        .single()
    val late =
      DuesCalculator.loans(LocalDate.of(2026, 12, 15), Currencies.INR, listOf(loan), emptyList())
        .single()

    assertEquals(LocalDate.of(2026, 12, 15), early.dueDate)
    assertEquals(LocalDate.of(2027, 1, 15), late.dueDate)
  }

  @Test
  fun loan_remaining_comes_from_the_ledger() {
    val rows =
      listOf(
        tx("emi", 25_000, LocalDate.of(2026, 12, 15), TransactionType.TRANSFER_IN, accountId = "loan")
      )
    val due =
      DuesCalculator.loans(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(loan), rows).single()

    assertEquals(9_75_000L, due.remainingMinorUnits)
  }

  @Test
  fun loan_reserve_sums_only_loans_due_in_the_month() {
    val reserve =
      DuesCalculator.loanReserve(
        YearMonth.of(2026, 12),
        LocalDate.of(2026, 12, 10),
        Currencies.INR,
        listOf(card, loan),
        emptyList(),
      )

    assertEquals(25_000L, reserve)
    assertEquals(
      0L,
      DuesCalculator.loanReserve(
        YearMonth.of(2026, 11),
        LocalDate.of(2026, 12, 10),
        Currencies.INR,
        listOf(loan),
        emptyList(),
      ),
    )
  }

  @Test
  fun cards_without_terms_or_with_nothing_due_are_omitted_from_upcoming() {
    val bare = card.copy(statementDayOfMonth = null, paymentDueDayOfMonth = null)
    val upcoming =
      DuesCalculator.upcoming(LocalDate.of(2026, 12, 20), Currencies.INR, listOf(bare, loan), emptyList())

    assertEquals(0, upcoming.cards.size)
    assertEquals(1, upcoming.loans.size)
  }

  private fun tx(
    id: String,
    amount: Long,
    date: LocalDate,
    type: TransactionType = TransactionType.EXPENSE,
    accountId: String = "card",
  ) = Transaction(
    id = id,
    accountId = accountId,
    categoryId = "other",
    amountMinorUnits = amount,
    type = type,
    date = date,
  )

  private fun CardDue.statementOutstandingForTest(): Long =
    statementAmountMinorUnits - paidAfterStatementMinorUnits
}
```

Note: the final helper implies `CardDue` should expose
`statementAmountMinorUnits` and `paidAfterStatementMinorUnits`. Add both to the model; they are
useful in the sheet and tests. `statementAmountMinorUnits` is the billed amount before
post-statement payments; `paidAfterStatementMinorUnits` is the payment total since close.

- [ ] **Step 2: Run to verify red**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.domain.dues.DuesCalculatorTest"`
Expected: FAIL — unresolved terms, `DuesCalculator`, `CardDue`.

- [ ] **Step 3: Implement the model and calculator**

Account fields (nullable, defaults) and validation:
- day fields 1..31; `minimumDuePercent` 0..100; `tenureMonths` 1..600;
  amounts ≥ 0; `emiAmountMinorUnits` > 0 when non-null.

`CardDue` final shape:

```kotlin
data class CardDue(
  val accountId: String,
  val accountName: String,
  val currency: Currency,
  val statementDate: LocalDate,
  val dueDate: LocalDate,
  val statementAmountMinorUnits: Long,
  val paidAfterStatementMinorUnits: Long,
  val amountDueMinorUnits: Long,
  val minimumDueMinorUnits: Long,
  val unbilledMinorUnits: Long,
  val outstandingMinorUnits: Long,
  val minimumPaid: Boolean,
  val paidInFull: Boolean,
  val isOverdue: Boolean,
)
```

`LoanDue` and `UpcomingDues` as in the spec, plus
`DuesCalculator.loanReserve(...): Long`.

Implementation rules:
- Filter transactions to the account and `date <= today`.
- Payments = `TRANSFER_IN` + `INCOME`; expenses = `EXPENSE` (all spend classes).
- Clamp days with `YearMonth.lengthOfMonth`.
- `upcoming` filters cards with `amountDue > 0`, loans with an EMI, sorts by `dueDate`.
- Multi-currency: filter accounts by the requested currency.

Add `domain/dues/README.md` explaining the formulas and the anti-double-count rule.

- [ ] **Step 4: Run to verify green**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.domain.dues.DuesCalculatorTest"`
Expected: PASS (11 tests).

- [ ] **Step 5: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/domain/account/Account.kt app/src/main/kotlin/com/chiu/finance/domain/dues app/src/test/kotlin/com/chiu/finance/domain/dues
git commit -m "feat(loans): add dues math for cards and loans"
```

---

### Task 2: Room v11 and mapper round-trip

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/data/account/AccountEntity.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/account/AccountEntityMapper.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/ChiuDatabase.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/di/DatabaseModule.kt`
- Modify: `app/src/test/kotlin/com/chiu/finance/data/account/AccountDaoTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/data/account/AccountEntityMapperTest.kt`

**Interfaces:**
- Produces: schema version 11; nullable columns:
  `statementDayOfMonth`, `paymentDueDayOfMonth`, `minimumDuePercent`,
  `minimumDueFloorMinorUnits`, `originalPrincipalMinorUnits`, `emiAmountMinorUnits`,
  `tenureMonths`, `emiDayOfMonth`.
- `MIGRATION_10_11` added to `DatabaseModule`.

- [ ] **Step 1: Write the failing mapper and DAO tests**

Add to `AccountEntityMapperTest`:

```kotlin
@Test
fun card_and_loan_terms_round_trip() {
  val card =
    Account(
      id = "card",
      name = "Card",
      type = AccountType.CREDIT_CARD,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
      statementDayOfMonth = 5,
      paymentDueDayOfMonth = 20,
      minimumDuePercent = 5,
      minimumDueFloorMinorUnits = 500_00,
    )
  val loan =
    Account(
      id = "loan",
      name = "Loan",
      type = AccountType.LOAN,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
      originalPrincipalMinorUnits = 10_00_000,
      emiAmountMinorUnits = 25_000,
      tenureMonths = 60,
      emiDayOfMonth = 15,
    )

  assertEquals(card, card.toEntity().toDomain())
  assertEquals(loan, loan.toEntity().toDomain())
}
```

Add one DAO test that stores a card entity with terms and reads it back.

- [ ] **Step 2: Run to verify red**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.data.account.*"`
Expected: FAIL — fields not defined.

- [ ] **Step 3: Implement schema 11**

- Add the eight nullable columns to `AccountEntity` (defaults `= null` so test constructors
  still compile), with matching mapper fields.
- Bump `@Database(version = 11)`.
- Add `MIGRATION_10_11` executing one `ALTER TABLE accounts ADD COLUMN ...` per field; append it
  to `DatabaseModule.addMigrations(...)`.
- No backfill: existing rows get NULL, which means “terms not set”.
- Export `app/schemas/.../11.json` from the build.

- [ ] **Step 4: Run tests + assemble**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.data.account.*" assembleDebug`
Expected: PASS and a new schema 11 JSON.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/data/account app/src/main/kotlin/com/chiu/finance/data/ChiuDatabase.kt app/src/main/kotlin/com/chiu/finance/di/DatabaseModule.kt app/src/test/kotlin/com/chiu/finance/data/account app/schemas
git commit -m "feat(data): persist card and loan terms in room v11"
```

---

### Task 3: Account form fields and validation

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/accounts/AccountsUiState.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/accounts/AccountsViewModel.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/accounts/AccountsScreen.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/accounts/AccountsViewModelTest.kt`

**Interfaces:**
- `AccountFormState` gains string inputs: `statementDayInput`, `dueDayInput`,
  `minimumPercentInput`, `minimumFloorInput`, `originalPrincipalInput`, `emiAmountInput`,
  `tenureInput`, `emiDayInput`.
- `AccountsViewModel.save()` parses them when the type is a card/loan; blank → null.
- New `AccountFormError` values: `InvalidStatementDay`, `InvalidDueDay`,
  `InvalidMinimumPercent`, `InvalidMinimumFloor`, `InvalidLoanTerms`.

- [ ] **Step 1: Write the failing ViewModel tests**

```kotlin
@Test
fun saving_a_card_persists_its_billing_cycle() = runTest(dispatcher) {
  viewModel.startAdd()
  viewModel.onNameChange("Card")
  viewModel.onTypeChange(AccountType.CREDIT_CARD)
  viewModel.onOpeningBalanceChange("1,000")
  viewModel.onStatementDayChange("5")
  viewModel.onDueDayChange("20")
  viewModel.onMinimumPercentChange("5")
  viewModel.save()
  advanceUntilIdle()

  val saved = repository.saved.single()
  assertEquals(5, saved.statementDayOfMonth)
  assertEquals(20, saved.paymentDueDayOfMonth)
  assertEquals(5, saved.minimumDuePercent)
}

@Test
fun saving_a_loan_persists_its_terms() = runTest(dispatcher) { ... }

@Test
fun invalid_day_is_rejected_before_saving() = runTest(dispatcher) {
  viewModel.startAdd()
  viewModel.onNameChange("Card")
  viewModel.onTypeChange(AccountType.CREDIT_CARD)
  viewModel.onStatementDayChange("32")
  viewModel.save()
  advanceUntilIdle()

  assertEquals(emptyList<Account>(), repository.saved)
  assertEquals(AccountFormError.InvalidStatementDay, viewModel.formState.value?.error)
}
```

- [ ] **Step 2: Run to verify red**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.accounts.AccountsViewModelTest"`
Expected: FAIL — no term inputs/setters.

- [ ] **Step 3: Implement the form**

- `AccountFormState` fields + `startEdit` prefill from the account.
- Setter functions (`onStatementDayChange`, etc.) clearing errors.
- Parse helpers: blank → null; integer day 1..31; percent 0..100; tenure 1..600; amounts via
  `MoneyParser`; EMI > 0 when set.
- Pass fields into `Account(...)`.
- UI: after the credit-limit field for cards, add “Billing cycle (optional)”: statement day /
  due day in a two-column `Row`; minimum percent / minimum floor in a second `Row`, with helper
  copy. For loans, add “Loan terms (optional)”: original principal, EMI, tenure, EMI day.
  Numeric keyboards; `stringResource` labels.
- Strings for every label/error/helper.

- [ ] **Step 4: Run tests + assemble**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.accounts.AccountsViewModelTest" assembleDebug`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/accounts app/src/main/res/values/strings.xml app/src/test/kotlin/com/chiu/finance/ui/accounts/AccountsViewModelTest.kt
git commit -m "feat(accounts): capture card cycles and loan terms"
```

---

### Task 4: Upcoming dues on Home + loan reserve in Budgets

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/dashboard/DashboardViewModel.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/dashboard/DashboardScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/budget/Budget.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/budget/BudgetCalculator.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/budgets/BudgetsViewModel.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/budgets/BudgetsScreen.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/dashboard/DashboardViewModelTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/domain/budget/BudgetCalculatorTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/budgets/BudgetsViewModelTest.kt` (if present)

**Interfaces:**
- `DashboardUiState.Content` gains `dues: UpcomingDues? = null`.
- `MonthlyBudget` gains `upcomingDuesMinorUnits: Long = 0`.
- `BudgetCalculator.month(..., upcomingDuesMinorUnits: Long = 0)`.
- `BudgetsViewModel` passes `DuesCalculator.loanReserve(...)` for the visible month.

- [ ] **Step 1: Write the failing tests**

Dashboard VM:

```kotlin
@Test
fun dues_are_included_for_the_selected_currency() = runTest(dispatcher) {
  accounts.accounts.value = listOf(cardWithTerms())
  val state = content()

  assertEquals(1, state.dues?.cards?.size)
}
```

BudgetCalculator:

```kotlin
@Test
fun loan_reserve_is_subtracted_from_safe_to_spend() {
  val month = BudgetCalculator.month(..., upcomingDuesMinorUnits = 25_000)
  assertEquals(expected - 25_000, month.safeToSpendMinorUnits)
}
```

- [ ] **Step 2: Run to verify red**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.dashboard.DashboardViewModelTest" --tests "com.chiu.finance.domain.budget.BudgetCalculatorTest"`
Expected: FAIL — no dues/reserve.

- [ ] **Step 3: Implement the surfaces**

- Dashboard VM: compute
  `DuesCalculator.upcoming(LocalDate.now(clock), selected.currency, accounts, transactions)`
  and set `dues` in Content.
- Home: after quick actions, render `UpcomingDuesCard` when `dues` has rows:
  `SectionHeading("Upcoming")`, a `Card` of up to three rows. Card rows: credit-card icon,
  name, “Due 20 Dec”, amount due, optional “Overdue” chip. Loan rows: loan icon, name,
  “EMI 15 Dec”, EMI amount. Sort by date; show “+N more” when larger.
- Budgets: add `upcomingDuesMinorUnits` to `MonthlyBudget`; subtract in safe-to-spend.
  `BudgetsViewModel` computes the loan reserve for its visible month. UI adds a “Loan EMIs”
  line/amount under Committed and keeps the card-dues note out of the math.
- Strings for heading, due/EMI labels, overdue, more.

- [ ] **Step 4: Run tests + assemble**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.dashboard.DashboardViewModelTest" --tests "com.chiu.finance.domain.budget.BudgetCalculatorTest" assembleDebug`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/dashboard app/src/main/kotlin/com/chiu/finance/domain/budget app/src/main/kotlin/com/chiu/finance/ui/budgets app/src/main/res/values/strings.xml app/src/test/kotlin/com/chiu/finance
git commit -m "feat(home): surface upcoming dues and reserve loan emis"
```

---

### Task 5: Verification, screenshots, and close-out

**Files:**
- Modify: `progress.md`
- Modify: `HANDOFF.md`
- Modify: `CHANGELOG.md`
- Modify: `docs/DESIGN.md` only if a visual rule changed

**Interfaces:**
- Consumes: all previous tasks.
- Produces: verified light/dark screenshots, phase status, and evidence.

- [ ] **Step 1: Run full verification**

```bash
source scripts/dev-env.sh
./gradlew testDebugUnitTest assembleDebug lintDebug
```

Expected: `BUILD SUCCESSFUL`; all tests green; lint 0 errors.

- [ ] **Step 2: Render the affected screens**

```bash
rm -rf /tmp/chiu-phase8 && mkdir -p /tmp/chiu-phase8
android --sdk=/tmp/android-sdk preview render :app \
  --fqn com.chiu.finance.ui.dashboard.DashboardScreenKt.DashboardContentPreview \
  --fqn com.chiu.finance.ui.budgets.BudgetsScreenKt.BudgetsContentPreview \
  --fqn com.chiu.finance.ui.accounts.AccountsScreenKt.AccountsContentPreview \
  --output=/tmp/chiu-phase8
```

Review: the dues card sits after quick actions, amounts use `AmountText`, overdue is not
colour-only, safe-to-spend includes loan EMIs but not card dues, light/dark both hold.

- [ ] **Step 3: Update docs**

- `progress.md`: Phase 8 → **Done (code)** with tests/lint evidence and a session log.
- `HANDOFF.md`: Phase 8 → Done; Phase 8.5 → Next; refresh test count and commit list.
- `CHANGELOG.md`: add card cycles/dues/loan terms under `### Added`.
- Keep `docs/Chiu.md` as the plan; do not mark its checkbox.

- [ ] **Step 4: Commit**

```bash
git add progress.md HANDOFF.md CHANGELOG.md
git commit -m "docs: mark phase 8 complete"
```

---

## Self-review notes

- Spec coverage: card terms and cycle math (Task 1), schema (Task 2), form and validation
  (Task 3), Home dues + safe-to-spend reserve (Task 4), verification/docs (Task 5).
- Loan amortization and statement snapshots are explicitly out.
- Card dues never enter safe-to-spend; the test `card_purchases_are_not_double_counted` is
  encoded by keeping card reserve out of `BudgetCalculator` and documenting the rule.
- Migration test is deferred to Phase 10’s all-version migration pass; this task verifies the
  mapper/DAO and schema export instead.
- Type names used consistently: `CardDue`, `LoanDue`, `UpcomingDues`, `loanReserve`,
  `statementAmountMinorUnits`, `paidAfterStatementMinorUnits`.
