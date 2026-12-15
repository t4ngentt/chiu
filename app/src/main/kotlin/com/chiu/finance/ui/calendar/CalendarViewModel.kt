package com.chiu.finance.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.money.Currency
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.di.ComputationDispatcher
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.calendar.CalendarCalculator
import com.chiu.finance.domain.calendar.CalendarMonth
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.preferences.PreferencesRepository
import com.chiu.finance.domain.recurring.RecurringBill
import com.chiu.finance.domain.recurring.RecurringBillRepository
import com.chiu.finance.domain.recurring.RecurringOccurrence
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.domain.tag.TagRepository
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
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CalendarUiState {
  data object Loading : CalendarUiState

  data object Error : CalendarUiState

  data class Empty(val currency: Currency) : CalendarUiState

  data class Content(
    val month: CalendarMonth,
    val rowsByDay: Map<LocalDate, List<CalendarRow>>,
    val isCurrentMonth: Boolean,
    val today: LocalDate,
    val dueByDay: Map<LocalDate, List<CalendarDue>> = emptyMap(),
  ) : CalendarUiState
}

data class CalendarDue(
  val occurrence: RecurringOccurrence,
  val bill: RecurringBill,
  val account: Account,
)

/** One transaction as the day sheet needs it, with its account and category resolved. */
data class CalendarRow(
  val transaction: Transaction,
  val account: Account,
  val category: Category?,
  val tags: List<Tag> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel
@Inject
constructor(
  accountRepository: AccountRepository,
  transactionRepository: TransactionRepository,
  categoryRepository: CategoryRepository,
  tagRepository: TagRepository,
  preferencesRepository: PreferencesRepository,
  private val recurringBillRepository: RecurringBillRepository,
  private val clock: Clock,
  @ComputationDispatcher private val computationDispatcher: CoroutineDispatcher,
) : ViewModel() {

  private val month = MutableStateFlow(YearMonth.now(clock))
  private val currency = MutableStateFlow<Currency?>(null)
  private val retryTrigger = MutableStateFlow(0)

  init {
    viewModelScope.launch {
      preferencesRepository.preferences.collect { preferences ->
        if (currency.value == null) currency.value = preferences.defaultCurrency
      }
    }
  }

  private val catalog =
    combine(categoryRepository.observeAll(), tagRepository.observeAll()) { categories, tags ->
      categories to tags
    }

  private val baseData =
    combine(
      accountRepository.observeAllAccounts(),
      transactionRepository.observeAll(),
      catalog,
    ) { accounts, transactions, catalogs -> Triple(accounts, transactions, catalogs) }

  private val recurringData =
    combine(
      recurringBillRepository.observeBills(),
      recurringBillRepository.observeOccurrences(),
    ) { bills, occurrences -> bills to occurrences }

  val uiState: StateFlow<CalendarUiState> =
    retryTrigger
      .flatMapLatest {
        combine(baseData, recurringData, month, currency) { base, recurring, month, currency ->
          val (accounts, transactions, catalogs) = base
          val (bills, occurrences) = recurring
          val (categories, tags) = catalogs
          if (currency == null) {
            CalendarUiState.Loading
          } else {
            val currencyAccounts = accounts.filter { it.currency == currency }
            if (currencyAccounts.isEmpty()) {
              CalendarUiState.Empty(currency)
            } else {
              val accountById = currencyAccounts.associateBy { it.id }
              val categoriesById = categories.associateBy { it.id }
              val tagsById = tags.associateBy { it.id }
              val rowsByDay =
                transactions
                  .filter { it.accountId in accountById && YearMonth.from(it.date) == month }
                  .groupBy { it.date }
                  .mapValues { (_, rows) ->
                    rows.map {
                      CalendarRow(
                        transaction = it,
                        account = accountById.getValue(it.accountId),
                        category = it.categoryId?.let(categoriesById::get),
                        tags = it.tagIds.mapNotNull(tagsById::get),
                      )
                    }
                  }
              val billsById = bills.associateBy { it.id }
              val dueByDay =
                occurrences
                  .mapNotNull { occurrence ->
                    val bill = billsById[occurrence.billId] ?: return@mapNotNull null
                    if (!bill.active || !occurrence.isOpen) return@mapNotNull null
                    val account = accountById[bill.accountId] ?: return@mapNotNull null
                    val dueDate = occurrence.effectiveDueDate
                    if (YearMonth.from(dueDate) != month) return@mapNotNull null
                    dueDate to CalendarDue(occurrence, bill, account)
                  }
                  .groupBy({ it.first }, { it.second })
              CalendarUiState.Content(
                month = CalendarCalculator.build(month, currency, accounts, transactions),
                rowsByDay = rowsByDay,
                isCurrentMonth = month == YearMonth.now(clock),
                today = LocalDate.now(clock),
                dueByDay = dueByDay,
              )
            }
          }
        }
          .catch { emit(CalendarUiState.Error) }
      }
      .flowOn(computationDispatcher)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState.Loading)

  fun retry() {
    retryTrigger.value = retryTrigger.value + 1
  }

  /** Applies the month carried by navigation. New entries may open different months. */
  fun openMonth(yearMonth: YearMonth) {
    month.value = yearMonth
  }

  fun previous() {
    month.update { it.minusMonths(1) }
  }

  fun next() {
    month.update { it.plusMonths(1) }
  }

  fun today() {
    month.value = YearMonth.now(clock)
  }
}
