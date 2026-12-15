package com.chiu.finance.ui.budgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.id.UuidV7
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.core.money.MoneyParser
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.budget.BudgetCalculator
import com.chiu.finance.di.ComputationDispatcher
import com.chiu.finance.domain.budget.BudgetPlan
import com.chiu.finance.domain.budget.BudgetRepository
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.budget.GoalContribution
import com.chiu.finance.domain.budget.GoalRepository
import com.chiu.finance.domain.budget.SavingsGoal
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.dues.DuesCalculator
import com.chiu.finance.domain.preferences.PreferencesRepository
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringBillRepository
import com.chiu.finance.domain.recurring.RecurringOccurrence
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BudgetsViewModel
@Inject
constructor(
  accountRepository: AccountRepository,
  transactionRepository: TransactionRepository,
  categoryRepository: CategoryRepository,
  private val budgetRepository: BudgetRepository,
  private val goalRepository: GoalRepository,
  private val recurringBillRepository: RecurringBillRepository,
  preferencesRepository: PreferencesRepository,
  private val clock: Clock,
  @ComputationDispatcher private val computationDispatcher: CoroutineDispatcher,
) : ViewModel() {

  private val month = MutableStateFlow(YearMonth.now(clock))
  private val currencyCode = MutableStateFlow<String?>(null)
  private val retryTrigger = MutableStateFlow(0)

  init {
    viewModelScope.launch {
      preferencesRepository.preferences.collect { preferences ->
        if (currencyCode.value == null) currencyCode.value = preferences.defaultCurrency.code
      }
    }
  }

  private data class Data(
    val accounts: List<Account>,
    val transactions: List<Transaction>,
    val categories: List<Category>,
    val budgets: List<CategoryBudget>,
    val plans: List<BudgetPlan>,
  )

  private data class GoalData(
    val goals: List<SavingsGoal>,
    val contributions: List<GoalContribution>,
  )

  private data class RecurringData(
    val bills: List<RecurringBill>,
    val occurrences: List<RecurringOccurrence>,
  )

  private val recurringData =
    combine(
      recurringBillRepository.observeBills(),
      recurringBillRepository.observeOccurrences(),
    ) { bills, occurrences ->
      RecurringData(bills, occurrences)
    }

  private val data =
    combine(
      accountRepository.observeAllAccounts(),
      transactionRepository.observeAll(),
      categoryRepository.observeAll(),
      budgetRepository.observeCategoryBudgets(),
      budgetRepository.observePlans(),
    ) { accounts, transactions, categories, budgets, plans ->
      Data(accounts, transactions, categories, budgets, plans)
    }

  private val goalData =
    combine(goalRepository.observeGoals(), goalRepository.observeContributions()) {
      goals,
      contributions ->
      GoalData(goals, contributions)
    }

  val uiState: StateFlow<BudgetsUiState> =
    retryTrigger
      .flatMapLatest {
    combine(data, recurringData, goalData, month, currencyCode) { data, recurring, goalData, month, code ->
      if (data.accounts.isEmpty()) {
        BudgetsUiState.Empty
      } else {
        val currencies = data.accounts.map { it.currency }.distinct().sortedBy { it.code }
        val selected = currencies.firstOrNull { it.code == code } ?: currencies.first()
        val plan = data.plans.firstOrNull { it.currency == selected } ?: BudgetPlan.empty(selected)
        val today = LocalDate.now(clock)
        val dues =
          DuesCalculator.loanReserve(
            month = month,
            today = today,
            currency = selected,
            accounts = data.accounts,
            transactions = data.transactions,
          )
        val accountIds = data.accounts.filter { it.currency == selected }.map { it.id }.toSet()
        val billsById = recurring.bills.associateBy { it.id }
        val upcomingBills =
          recurring.occurrences
            .filter { occurrence ->
              val bill = billsById[occurrence.billId]
              bill != null &&
                bill.active &&
                bill.type == com.chiu.finance.domain.account.TransactionType.EXPENSE &&
                occurrence.isOpen &&
                bill.accountId in accountIds &&
                YearMonth.from(occurrence.effectiveDueDate) == month
            }
            .sumOf { it.amountMinorUnits }
        val monthly =
          BudgetCalculator.month(
            month = month,
            currency = selected,
            accounts = data.accounts,
            transactions = data.transactions,
            budgets = data.budgets,
            plan = plan,
            categories = data.categories,
            upcomingDuesMinorUnits = dues,
            upcomingBillsMinorUnits = upcomingBills,
          )
        val goals =
          goalData.goals
            .filter { !it.archived && it.currency == selected }
            .map { BudgetCalculator.goalProgress(it, goalData.contributions, today) }
            .sortedBy { it.goal.sortOrder }
        BudgetsUiState.Content(
          month = month,
          currency = selected,
          currencies = currencies,
          monthly = monthly,
          goals = goals,
          categories = data.categories.filterNot { it.archived },
        )
      }
    }
      .catch { emit(BudgetsUiState.Error) }
      }
      .flowOn(computationDispatcher)
      .stateIn(viewModelScope, SharingStarted.Eagerly, BudgetsUiState.Loading)

  fun retry() {
    retryTrigger.value = retryTrigger.value + 1
  }

  private val _sheet = MutableStateFlow<BudgetSheetState?>(null)
  val sheet: StateFlow<BudgetSheetState?> = _sheet.asStateFlow()

  fun selectCurrency(code: String) {
    currencyCode.value = code
  }

  fun nextMonth() {
    month.update { it.plusMonths(1) }
  }

  fun previousMonth() {
    month.update { it.minusMonths(1) }
  }

  fun startCategoryBudget(categoryId: String? = null) {
    val content = contentOrNull() ?: return
    val existing =
      categoryId?.let { id ->
        content.monthly.categories.firstOrNull { it.budget.categoryId == id }?.budget
      }
    _sheet.value =
      BudgetSheetState.CategoryBudgetForm(
        budgetId = existing?.id,
        categoryId = categoryId ?: existing?.categoryId,
        limitInput =
          existing?.let { MoneyFormatter.forInput(it.monthlyLimitMinorUnits, it.currency) }
            .orEmpty(),
      )
  }

  fun startPlan() {
    val content = contentOrNull() ?: return
    _sheet.value =
      BudgetSheetState.PlanForm(
        capInput = MoneyFormatter.forInput(content.monthly.capMinorUnits, content.currency),
        committedInput =
          MoneyFormatter.forInput(content.monthly.committedRecurringMinorUnits, content.currency),
      )
  }

  fun startGoal(goal: SavingsGoal? = null) {
    _sheet.value =
      BudgetSheetState.GoalForm(
        goalId = goal?.id,
        name = goal?.name.orEmpty(),
        targetInput =
          goal?.let { MoneyFormatter.forInput(it.targetMinorUnits, it.currency) }.orEmpty(),
        targetDate = goal?.targetDate,
      )
  }

  fun startContribution(goal: SavingsGoal) {
    _sheet.value =
      BudgetSheetState.ContributionForm(
        goalId = goal.id,
        goalName = goal.name,
        date = LocalDate.now(clock),
      )
  }

  fun dismissSheet() {
    _sheet.value = null
  }

  fun onCategoryChange(categoryId: String) = updateCategory { it.copy(categoryId = categoryId, error = null) }

  fun onLimitChange(value: String) = updateCategory { it.copy(limitInput = value, error = null) }

  fun onCapChange(value: String) = updatePlan { it.copy(capInput = value, error = null) }

  fun onCommittedChange(value: String) = updatePlan { it.copy(committedInput = value, error = null) }

  fun onGoalNameChange(value: String) = updateGoal { it.copy(name = value, error = null) }

  fun onGoalTargetChange(value: String) = updateGoal { it.copy(targetInput = value, error = null) }

  fun onGoalDateChange(value: LocalDate?) = updateGoal { it.copy(targetDate = value, error = null) }

  fun onContributionAmountChange(value: String) =
    updateContribution { it.copy(amountInput = value, error = null) }

  fun onContributionDateChange(value: LocalDate) =
    updateContribution { it.copy(date = value, error = null) }

  fun saveSheet() {
    when (val sheet = _sheet.value) {
      is BudgetSheetState.CategoryBudgetForm -> saveCategoryBudget(sheet)
      is BudgetSheetState.PlanForm -> savePlan(sheet)
      is BudgetSheetState.GoalForm -> saveGoal(sheet)
      is BudgetSheetState.ContributionForm -> saveContribution(sheet)
      null -> Unit
    }
  }

  fun deleteCategoryBudget() {
    val sheet = _sheet.value as? BudgetSheetState.CategoryBudgetForm ?: return
    val id = sheet.budgetId ?: return
    viewModelScope.launch {
      try {
        budgetRepository.deleteCategoryBudget(id)
        _sheet.value = null
      } catch (_: Exception) {
        setError(BudgetFormError.SaveFailed)
      }
    }
  }

  fun archiveGoal() {
    val sheet = _sheet.value as? BudgetSheetState.GoalForm ?: return
    val id = sheet.goalId ?: return
    viewModelScope.launch {
      try {
        goalRepository.archiveGoal(id)
        _sheet.value = null
      } catch (_: Exception) {
        setError(BudgetFormError.ArchiveFailed)
      }
    }
  }

  private fun saveCategoryBudget(sheet: BudgetSheetState.CategoryBudgetForm) {
    val content = contentOrNull() ?: return
    val categoryId = sheet.categoryId ?: return setError(BudgetFormError.CategoryRequired)
    val limit =
      MoneyParser.parse(sheet.limitInput, content.currency)
        ?: return setError(BudgetFormError.InvalidAmount)
    if (limit <= 0) return setError(BudgetFormError.InvalidAmount)

    _sheet.update { current ->
      (current as? BudgetSheetState.CategoryBudgetForm)?.copy(isSaving = true, error = null)
    }
    viewModelScope.launch {
      try {
        budgetRepository.saveCategoryBudget(
          CategoryBudget(
            id = sheet.budgetId ?: "budget:${content.currency.code}:$categoryId",
            categoryId = categoryId,
            currency = content.currency,
            monthlyLimitMinorUnits = limit,
          )
        )
        _sheet.value = null
      } catch (_: Exception) {
        setError(BudgetFormError.SaveFailed)
      }
    }
  }

  private fun savePlan(sheet: BudgetSheetState.PlanForm) {
    val content = contentOrNull() ?: return
    val cap = parseOptional(sheet.capInput, content.currency) ?: return setError(BudgetFormError.InvalidAmount)
    val committed =
      parseOptional(sheet.committedInput, content.currency)
        ?: return setError(BudgetFormError.InvalidAmount)
    if (cap < 0 || committed < 0) return setError(BudgetFormError.InvalidAmount)

    _sheet.update { current ->
      (current as? BudgetSheetState.PlanForm)?.copy(isSaving = true, error = null)
    }
    viewModelScope.launch {
      try {
        budgetRepository.savePlan(
          BudgetPlan(content.currency, cap, committed)
        )
        _sheet.value = null
      } catch (_: Exception) {
        setError(BudgetFormError.SaveFailed)
      }
    }
  }

  private fun saveGoal(sheet: BudgetSheetState.GoalForm) {
    val content = contentOrNull() ?: return
    val name = sheet.name.trim()
    if (name.isEmpty()) return setError(BudgetFormError.NameRequired)
    val target =
      MoneyParser.parse(sheet.targetInput, content.currency)
        ?: return setError(BudgetFormError.InvalidAmount)
    if (target <= 0) return setError(BudgetFormError.InvalidAmount)

    _sheet.update { current ->
      (current as? BudgetSheetState.GoalForm)?.copy(isSaving = true, error = null)
    }
    viewModelScope.launch {
      try {
        val existing = sheet.goalId?.let { id -> content.goals.firstOrNull { it.goal.id == id }?.goal }
        goalRepository.saveGoal(
          SavingsGoal(
            id = sheet.goalId ?: UuidV7.generate(),
            name = name,
            currency = content.currency,
            targetMinorUnits = target,
            targetDate = sheet.targetDate,
            sortOrder = existing?.sortOrder ?: content.goals.size,
          )
        )
        _sheet.value = null
      } catch (_: Exception) {
        setError(BudgetFormError.SaveFailed)
      }
    }
  }

  private fun saveContribution(sheet: BudgetSheetState.ContributionForm) {
    val content = contentOrNull() ?: return
    val goal = content.goals.firstOrNull { it.goal.id == sheet.goalId }?.goal ?: return
    val amount =
      MoneyParser.parse(sheet.amountInput, goal.currency)
        ?: return setError(BudgetFormError.InvalidAmount)
    if (amount <= 0) return setError(BudgetFormError.InvalidAmount)

    _sheet.update { current ->
      (current as? BudgetSheetState.ContributionForm)?.copy(isSaving = true, error = null)
    }
    viewModelScope.launch {
      try {
        goalRepository.saveContribution(
          GoalContribution(
            id = UuidV7.generate(),
            goalId = goal.id,
            amountMinorUnits = amount,
            date = sheet.date,
          )
        )
        _sheet.value = null
      } catch (_: Exception) {
        setError(BudgetFormError.SaveFailed)
      }
    }
  }

  private fun parseOptional(input: String, currency: Currency): Long? =
    if (input.isBlank()) 0L else MoneyParser.parse(input, currency)

  private fun contentOrNull(): BudgetsUiState.Content? = uiState.value as? BudgetsUiState.Content

  private fun setError(error: BudgetFormError) {
    _sheet.update { current ->
      when (current) {
        is BudgetSheetState.CategoryBudgetForm -> current.copy(isSaving = false, error = error)
        is BudgetSheetState.PlanForm -> current.copy(isSaving = false, error = error)
        is BudgetSheetState.GoalForm -> current.copy(isSaving = false, error = error)
        is BudgetSheetState.ContributionForm -> current.copy(isSaving = false, error = error)
        null -> null
      }
    }
  }

  private inline fun updateCategory(
    transform: (BudgetSheetState.CategoryBudgetForm) -> BudgetSheetState.CategoryBudgetForm
  ) {
    _sheet.update { (it as? BudgetSheetState.CategoryBudgetForm)?.let(transform) }
  }

  private inline fun updatePlan(
    transform: (BudgetSheetState.PlanForm) -> BudgetSheetState.PlanForm
  ) {
    _sheet.update { (it as? BudgetSheetState.PlanForm)?.let(transform) }
  }

  private inline fun updateGoal(transform: (BudgetSheetState.GoalForm) -> BudgetSheetState.GoalForm) {
    _sheet.update { (it as? BudgetSheetState.GoalForm)?.let(transform) }
  }

  private inline fun updateContribution(
    transform: (BudgetSheetState.ContributionForm) -> BudgetSheetState.ContributionForm
  ) {
    _sheet.update { (it as? BudgetSheetState.ContributionForm)?.let(transform) }
  }
}
