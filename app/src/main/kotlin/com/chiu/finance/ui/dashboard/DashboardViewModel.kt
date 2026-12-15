package com.chiu.finance.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.dues.DuesCalculator
import com.chiu.finance.domain.report.FlowCalculator
import com.chiu.finance.domain.report.NetWorthCalculator
import com.chiu.finance.domain.report.ReportCalculator
import com.chiu.finance.domain.report.ReportPeriod
import com.chiu.finance.di.ComputationDispatcher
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

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel
@Inject
constructor(
  accountRepository: AccountRepository,
  transactionRepository: TransactionRepository,
  categoryRepository: CategoryRepository,
  private val clock: Clock,
  @ComputationDispatcher private val computationDispatcher: CoroutineDispatcher,
) : ViewModel() {

  private val period = MutableStateFlow<ReportPeriod>(ReportPeriod.Month(YearMonth.now(clock)))
  private val range = MutableStateFlow(DashboardRange.MONTH)
  private val currencyCode = MutableStateFlow<String?>(null)
  private val retryTrigger = MutableStateFlow(0)

  val selectedRange: StateFlow<DashboardRange> = range.asStateFlow()

  val uiState: StateFlow<DashboardUiState> =
    retryTrigger
      .flatMapLatest {
        combine(
            accountRepository.observeAllAccounts(),
            transactionRepository.observeAll(),
            categoryRepository.observeAll(),
            period,
            currencyCode,
          ) { accounts, transactions, categories, period, code ->
            if (accounts.isEmpty()) {
              DashboardUiState.Empty
            } else {
              val report = ReportCalculator.build(period, accounts, transactions, categories)
              val selected =
                report.currencies.firstOrNull { it.currency.code == code }
                  ?: report.currencies.firstOrNull()
              if (selected == null) {
                DashboardUiState.Empty
              } else {
                DashboardUiState.Content(
                  report = report,
                  selected = selected,
                  flow =
                    FlowCalculator.build(
                      period,
                      selected.currency,
                      accounts,
                      transactions,
                      categories,
                    ),
                  dues =
                    DuesCalculator.upcoming(
                      LocalDate.now(clock),
                      selected.currency,
                      accounts,
                      transactions,
                    ),
                  netWorth =
                    NetWorthCalculator.build(
                      accounts = accounts,
                      transactions = transactions,
                      asOf = LocalDate.now(clock),
                    ),
                )
              }
            }
          }
          .catch { emit(DashboardUiState.Error) }
      }
      .flowOn(computationDispatcher)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState.Loading)

  fun retry() {
    retryTrigger.update { it + 1 }
  }

  fun selectCurrency(code: String) {
    currencyCode.value = code
  }

  fun selectRange(selected: DashboardRange) {
    range.value = selected
    period.value =
      when (selected) {
        DashboardRange.MONTH -> ReportPeriod.Month(YearMonth.from(period.value.endInclusive))
        DashboardRange.YEAR -> ReportPeriod.Year(period.value.start.year)
        DashboardRange.CUSTOM -> period.value
      }
  }

  fun setCustomRange(start: LocalDate, endInclusive: LocalDate) {
    if (start.isAfter(endInclusive)) return
    range.value = DashboardRange.CUSTOM
    period.value = ReportPeriod.Custom(start, endInclusive)
  }

  fun previous() {
    period.update { current ->
      when (current) {
        is ReportPeriod.Month -> ReportPeriod.Month(current.yearMonth.minusMonths(1))
        is ReportPeriod.Year -> ReportPeriod.Year(current.year - 1)
        is ReportPeriod.Custom ->
          ReportPeriod.Custom(
            current.start.minusDays(current.endInclusive.toEpochDay() - current.start.toEpochDay() + 1),
            current.start.minusDays(1),
          )
      }
    }
  }

  fun next() {
    period.update { current ->
      when (current) {
        is ReportPeriod.Month -> ReportPeriod.Month(current.yearMonth.plusMonths(1))
        is ReportPeriod.Year -> ReportPeriod.Year(current.year + 1)
        is ReportPeriod.Custom ->
          ReportPeriod.Custom(
            current.endInclusive.plusDays(1),
            current.endInclusive.plusDays(
              current.endInclusive.toEpochDay() - current.start.toEpochDay() + 1
            ),
          )
      }
    }
  }
}
