package com.chiu.finance.ui.compare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.money.Currency
import com.chiu.finance.di.ComputationDispatcher
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.report.ComparisonCalculator
import com.chiu.finance.domain.report.ComparisonMode
import com.chiu.finance.domain.report.ComparisonReport
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.domain.tag.TagRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

sealed interface ComparisonUiState {
  data object Loading : ComparisonUiState

  data object Empty : ComparisonUiState

  data object Error : ComparisonUiState

  data class Content(
    val report: ComparisonReport,
    val availableCurrencies: List<Currency>,
    val anchorMonth: YearMonth,
  ) : ComparisonUiState
}

private data class ComparisonData(
  val accounts: List<Account>,
  val transactions: List<Transaction>,
  val categories: List<Category>,
  val tags: List<Tag>,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ComparisonViewModel
@Inject
constructor(
  accountRepository: AccountRepository,
  transactionRepository: TransactionRepository,
  categoryRepository: CategoryRepository,
  tagRepository: TagRepository,
  private val clock: Clock,
  @ComputationDispatcher private val computationDispatcher: CoroutineDispatcher,
) : ViewModel() {

  private val mode = MutableStateFlow(ComparisonMode.MONTH_OVER_MONTH)
  private val anchorMonth = MutableStateFlow(YearMonth.now(clock))
  private val currencyCode = MutableStateFlow<String?>(null)
  private val retryTrigger = MutableStateFlow(0)

  private val data: Flow<ComparisonData> =
    combine(
      accountRepository.observeAllAccounts(),
      transactionRepository.observeAll(),
      categoryRepository.observeAll(),
      tagRepository.observeAll(),
    ) { accounts, transactions, categories, tags ->
      ComparisonData(accounts, transactions, categories, tags)
    }

  val uiState: StateFlow<ComparisonUiState> =
    retryTrigger
      .flatMapLatest {
        combine(data, mode, anchorMonth, currencyCode) { source, selectedMode, anchor, code ->
          if (source.accounts.isEmpty()) {
            ComparisonUiState.Empty
          } else {
            val currencies = source.accounts.map { it.currency }.distinct().sortedBy { it.code }
            val selected = currencies.firstOrNull { it.code == code } ?: currencies.first()
            val ranges =
              ComparisonCalculator.ranges(selectedMode, anchor, LocalDate.now(clock))
            ComparisonUiState.Content(
              report =
                ComparisonCalculator.build(
                  ranges = ranges,
                  currency = selected,
                  accounts = source.accounts,
                  transactions = source.transactions,
                  categories = source.categories,
                  tags = source.tags,
                ),
              availableCurrencies = currencies,
              anchorMonth = anchor,
            )
          }
        }
          .catch { emit(ComparisonUiState.Error) }
      }
      .flowOn(computationDispatcher)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ComparisonUiState.Loading)

  fun selectMode(value: ComparisonMode) {
    mode.value = value
  }

  fun selectCurrency(code: String) {
    currencyCode.value = code
  }

  fun previous() {
    anchorMonth.update { current ->
      when (mode.value) {
        ComparisonMode.MONTH_OVER_MONTH, ComparisonMode.SAME_MONTH_LAST_YEAR ->
          current.minusMonths(1)
        ComparisonMode.YEAR_OVER_YEAR, ComparisonMode.YEAR_TO_DATE -> current.minusYears(1)
      }
    }
  }

  fun next() {
    anchorMonth.update { current ->
      when (mode.value) {
        ComparisonMode.MONTH_OVER_MONTH, ComparisonMode.SAME_MONTH_LAST_YEAR ->
          current.plusMonths(1)
        ComparisonMode.YEAR_OVER_YEAR, ComparisonMode.YEAR_TO_DATE -> current.plusYears(1)
      }
    }
  }

  fun retry() {
    retryTrigger.update { it + 1 }
  }
}
