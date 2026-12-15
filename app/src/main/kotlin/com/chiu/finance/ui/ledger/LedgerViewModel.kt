package com.chiu.finance.ui.ledger

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.di.ComputationDispatcher
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.BalanceCalculator
import com.chiu.finance.domain.account.LedgerCalculator
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.tag.TagRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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

/**
 * One ledger screen, selected by [open]. The ViewModel is activity-scoped like the other
 * screens in this app, so a navigation argument enters through [open] rather than a new
 * instance.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LedgerViewModel
@Inject
constructor(
  private val accountRepository: AccountRepository,
  private val transactionRepository: TransactionRepository,
  private val categoryRepository: CategoryRepository,
  private val tagRepository: TagRepository,
  @ComputationDispatcher private val computationDispatcher: CoroutineDispatcher,
) : ViewModel() {

  private val accountId = MutableStateFlow<String?>(null)
  private val retryTrigger = MutableStateFlow(0)

  fun open(id: String) {
    accountId.value = id
  }

  val uiState: StateFlow<LedgerUiState> =
    retryTrigger
      .flatMapLatest {
    combine(
        accountId,
        accountRepository.observeAllAccounts(),
        transactionRepository.observeAll(),
        categoryRepository.observeAll(),
        tagRepository.observeAll(),
      ) { id, accounts, transactions, categories, tags ->
        if (id == null) return@combine LedgerUiState.Loading
        val account = accounts.firstOrNull { it.id == id } ?: return@combine LedgerUiState.Error
        val categoriesById = categories.associateBy { it.id }
        val tagsById = tags.associateBy { it.id }
        val relevant = transactions.filter { it.accountId == id }
        val balance = BalanceCalculator.balance(account, relevant)
        if (relevant.isEmpty()) {
          LedgerUiState.Empty(account, balance)
        } else {
          val days =
            LedgerCalculator.entries(account, relevant)
              .map {
                LedgerRowUi(
                  transaction = it.transaction,
                  category = it.transaction.categoryId?.let(categoriesById::get),
                  currency = account.currency,
                  balanceMinorUnits = it.balanceMinorUnits,
                  tags = it.transaction.tagIds.mapNotNull(tagsById::get),
                )
              }
              .groupBy { it.transaction.date }
              .entries
              .sortedByDescending { it.key }
              .map { (date, rows) -> LedgerDayUi(date, rows) }
          LedgerUiState.Content(account, balance, days)
        }
      }
          .catch { emit(LedgerUiState.Error) }
      }
      .flowOn(computationDispatcher)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LedgerUiState.Loading)

  fun retry() {
    retryTrigger.value = retryTrigger.value + 1
  }
}
