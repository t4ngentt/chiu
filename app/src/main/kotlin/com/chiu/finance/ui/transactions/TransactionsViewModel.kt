package com.chiu.finance.ui.transactions

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.SpendingCalculator
import com.chiu.finance.domain.account.SpendingTotal
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.di.ComputationDispatcher
import com.chiu.finance.domain.tag.TagRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionsViewModel
@Inject
constructor(
  accountRepository: AccountRepository,
  transactionRepository: TransactionRepository,
  private val categoryRepository: CategoryRepository,
  tagRepository: TagRepository,
  clock: Clock,
  @ComputationDispatcher private val computationDispatcher: CoroutineDispatcher,
  private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

  private val restoredFilters = restoreFilters(savedStateHandle)
  private val _query = MutableStateFlow(savedStateHandle.get<String>(KEY_QUERY).orEmpty())
  val query: StateFlow<String> = _query.asStateFlow()

  private val _filter =
    MutableStateFlow(
      savedStateHandle.get<String>(KEY_FILTER)
        ?.let { name -> TransactionFilter.entries.firstOrNull { it.name == name } }
        ?: TransactionFilter.ALL
    )
  val filter: StateFlow<TransactionFilter> = _filter.asStateFlow()

  private val _tagFilter = MutableStateFlow(restoredFilters.tagId)
  val tagFilter: StateFlow<String?> = _tagFilter.asStateFlow()

  private val _filters = MutableStateFlow(restoredFilters)
  val filters: StateFlow<TransactionFilters> = _filters.asStateFlow()

  val availableAccounts =
    accountRepository
      .observeAllAccounts()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val availableCategories =
    categoryRepository
      .observeAll()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  /** One Room subscription shared by the list, spending total, and tag filter. */
  private val transactionFeed =
    transactionRepository
      .observeAll()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  /** True spending for the current month; P2P, income, and transfers are excluded. */
  val spendingThisMonth: StateFlow<List<SpendingTotal>> =
    combine(
        transactionFeed,
        accountRepository.observeAllAccounts(),
      ) { transactions, accounts ->
        val month = YearMonth.now(clock)
        SpendingCalculator.byCurrency(
          transactions.filter { YearMonth.from(it.date) == month },
          accounts,
        )
      }
      .flowOn(computationDispatcher)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val availableTags: StateFlow<List<Tag>> =
    combine(
        transactionFeed,
        tagRepository.observeAll(),
      ) { transactions, catalog ->
        val usedIds = transactions.flatMap { it.tagIds }.toSet()
        catalog.filter { it.id in usedIds }.sortedBy { it.name.lowercase() }
      }
      .flowOn(computationDispatcher)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
  val selectedIds: StateFlow<Set<String>> = _selectedIds.asStateFlow()

  private val _bulkEvents = MutableSharedFlow<BulkCategorizeEvent>(extraBufferCapacity = 4)
  val bulkEvents = _bulkEvents.asSharedFlow()

  private val repository = transactionRepository
  private val retryTrigger = MutableStateFlow(0)

  private data class Criteria(
    val query: String,
    val filter: TransactionFilter,
    val filters: TransactionFilters,
  )

  @OptIn(FlowPreview::class)
  private val criteria =
    combine(_query.debounce(150), _filter, _filters) { query, filter, filters ->
      Criteria(query, filter, filters)
    }

  val uiState: StateFlow<TransactionsUiState> =
    retryTrigger
      .flatMapLatest {
    combine(
        accountRepository.observeAllAccounts(),
        transactionFeed,
        categoryRepository.observeAll(),
        tagRepository.observeAll(),
        criteria,
      ) { accounts, transactions, categories, tags, criteria ->
        val accountsById = accounts.associateBy { it.id }
        val categoriesById = categories.associateBy { it.id }
        val tagsById = tags.associateBy { it.id }
        val rows =
          transactions
            .mapNotNull { transaction ->
              val account = accountsById[transaction.accountId] ?: return@mapNotNull null
              TransactionRowUi(
                transaction = transaction,
                account = account,
                category = transaction.categoryId?.let(categoriesById::get),
                tags = transaction.tagIds.mapNotNull(tagsById::get),
              )
            }
            .filter { it.matches(criteria) }

        if (rows.isEmpty()) {
          if (transactions.isEmpty()) TransactionsUiState.Empty
          else TransactionsUiState.NoMatches
        } else {
          TransactionsUiState.Content(
            rows
              .groupBy { it.transaction.date }
              .entries
              .sortedByDescending { it.key }
              .map { (date, dayRows) ->
                TransactionDayUi(
                  date = date,
                  netMinorUnits = dayRows.sumOf(::netMinorUnits),
                  rows = dayRows,
                )
              }
          )
        }
      }
          .catch { emit(TransactionsUiState.Error) }
      }
      .flowOn(computationDispatcher)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TransactionsUiState.Loading)

  fun retry() {
    retryTrigger.value = retryTrigger.value + 1
  }

  fun onQueryChange(value: String) {
    _query.value = value
    savedStateHandle[KEY_QUERY] = value
  }

  fun onFilterChange(value: TransactionFilter) {
    _filter.value = value
    savedStateHandle[KEY_FILTER] = value.name
    _selectedIds.value = emptySet()
  }

  fun onTagFilterChange(tag: String?) {
    _tagFilter.value = tag
    setFilters(_filters.value.copy(tagId = tag))
    _selectedIds.value = emptySet()
  }

  fun onFiltersChange(filters: TransactionFilters) {
    setFilters(filters)
  }

  fun clearFilters() {
    setFilters(TransactionFilters())
    _selectedIds.value = emptySet()
  }

  private fun setFilters(filters: TransactionFilters) {
    _filters.value = filters
    _tagFilter.value = filters.tagId
    savedStateHandle[KEY_FILTER_ACCOUNT] = filters.accountId
    savedStateHandle[KEY_FILTER_CATEGORY] = filters.categoryId
    savedStateHandle[KEY_FILTER_TAG] = filters.tagId
    savedStateHandle[KEY_FILTER_START] = filters.startDate?.toEpochDay()
    savedStateHandle[KEY_FILTER_END] = filters.endDate?.toEpochDay()
    savedStateHandle[KEY_FILTER_MIN] = filters.minAmountMinorUnits
    savedStateHandle[KEY_FILTER_MAX] = filters.maxAmountMinorUnits
    savedStateHandle[KEY_FILTER_MERCHANT] = filters.merchant
    savedStateHandle[KEY_FILTER_SPEND_CLASS] = filters.spendClass?.name
    savedStateHandle[KEY_FILTER_CURRENCY] = filters.currencyCode
    _selectedIds.value = emptySet()
  }

  fun toggleSelection(id: String) {
    _selectedIds.update { current ->
      if (id in current) current - id else current + id
    }
  }

  fun clearSelection() {
    _selectedIds.value = emptySet()
  }

  fun bulkCategorize(categoryId: String) {
    val ids = _selectedIds.value.toList()
    if (ids.isEmpty()) return
    viewModelScope.launch {
      try {
        val category = categoryRepository.getById(categoryId) ?: return@launch
        val selected =
          transactionFeed.value
            .filter { it.id in ids }
            .ifEmpty { repository.observeAll().first().filter { it.id in ids } }
        if (selected.size != ids.size) return@launch
        val income = category.kind == CategoryKind.INCOME
        if (selected.any { (it.type == TransactionType.INCOME) != income }) return@launch
        val items = selected.map { CategorizedTransaction(it.id, it.categoryId) }
        repository.categorize(ids, categoryId)
        _selectedIds.value = emptySet()
        _bulkEvents.tryEmit(
          BulkCategorizeEvent.Success(ids.size, category.name, items)
        )
      } catch (_: Exception) {
        // Keep the selection so the user can retry.
        _bulkEvents.tryEmit(BulkCategorizeEvent.Failed())
      }
    }
  }

  fun undoBulkCategorize(items: List<CategorizedTransaction>) {
    if (items.isEmpty()) return
    viewModelScope.launch {
      try {
        val current =
          transactionFeed.value.ifEmpty { repository.observeAll().first() }.associateBy { it.id }
        items.forEach { item ->
          val transaction =
            current[item.transactionId] ?: repository.getById(item.transactionId) ?: return@forEach
          repository.save(transaction.copy(categoryId = item.previousCategoryId))
        }
        _bulkEvents.tryEmit(BulkCategorizeEvent.Undone(items.size))
      } catch (_: Exception) {
        _bulkEvents.tryEmit(BulkCategorizeEvent.Failed(undoing = true))
      }
    }
  }

  private fun netMinorUnits(row: TransactionRowUi): Long =
    when (row.transaction.type) {
      TransactionType.INCOME, TransactionType.TRANSFER_IN -> row.transaction.amountMinorUnits
      TransactionType.EXPENSE, TransactionType.TRANSFER_OUT -> -row.transaction.amountMinorUnits
      TransactionType.TRANSFER -> 0
    }

  private fun TransactionRowUi.matches(criteria: Criteria): Boolean {
    val typeMatches =
      when (criteria.filter) {
        TransactionFilter.ALL -> true
        TransactionFilter.EXPENSE -> transaction.type == TransactionType.EXPENSE
        TransactionFilter.INCOME -> transaction.type == TransactionType.INCOME
      }
    if (!typeMatches) return false
    val filters = criteria.filters
    if (filters.accountId != null && transaction.accountId != filters.accountId) return false
    if (filters.categoryId != null && transaction.categoryId != filters.categoryId) return false
    if (filters.tagId != null && filters.tagId !in transaction.tagIds) return false
    if (filters.startDate != null && transaction.date.isBefore(filters.startDate)) return false
    if (filters.endDate != null && transaction.date.isAfter(filters.endDate)) return false
    if (filters.minAmountMinorUnits != null && transaction.amountMinorUnits < filters.minAmountMinorUnits) {
      return false
    }
    if (filters.maxAmountMinorUnits != null && transaction.amountMinorUnits > filters.maxAmountMinorUnits) {
      return false
    }
    if (filters.merchant != null && transaction.merchant?.trim() != filters.merchant) return false
    if (filters.spendClass != null && transaction.spendClass != filters.spendClass) return false
    if (filters.currencyCode != null && account.currency.code != filters.currencyCode) return false

    val term = criteria.query.trim()
    if (term.isEmpty()) return true

    val haystack =
      listOfNotNull(
          transaction.merchant,
          transaction.note,
          category?.name,
          account.name,
          tags.joinToString(" ") { it.name },
        )
        .joinToString(" ")
    return haystack.contains(term, ignoreCase = true)
  }

  private companion object {
    const val KEY_QUERY = "transactions_query"
    const val KEY_FILTER = "transactions_filter"
    const val KEY_FILTER_ACCOUNT = "transactions_filter_account"
    const val KEY_FILTER_CATEGORY = "transactions_filter_category"
    const val KEY_FILTER_TAG = "transactions_filter_tag"
    const val KEY_FILTER_START = "transactions_filter_start"
    const val KEY_FILTER_END = "transactions_filter_end"
    const val KEY_FILTER_MIN = "transactions_filter_min"
    const val KEY_FILTER_MAX = "transactions_filter_max"
    const val KEY_FILTER_MERCHANT = "transactions_filter_merchant"
    const val KEY_FILTER_SPEND_CLASS = "transactions_filter_spend_class"
    const val KEY_FILTER_CURRENCY = "transactions_filter_currency"

    fun restoreFilters(handle: SavedStateHandle): TransactionFilters =
      TransactionFilters(
        accountId = handle.get<String>(KEY_FILTER_ACCOUNT),
        categoryId = handle.get<String>(KEY_FILTER_CATEGORY),
        tagId = handle.get<String>(KEY_FILTER_TAG),
        startDate = handle.get<Long>(KEY_FILTER_START)?.let(LocalDate::ofEpochDay),
        endDate = handle.get<Long>(KEY_FILTER_END)?.let(LocalDate::ofEpochDay),
        minAmountMinorUnits = handle.get<Long>(KEY_FILTER_MIN),
        maxAmountMinorUnits = handle.get<Long>(KEY_FILTER_MAX),
        merchant = handle.get<String>(KEY_FILTER_MERCHANT),
        spendClass =
          handle.get<String>(KEY_FILTER_SPEND_CLASS)?.let { name ->
            SpendClass.entries.firstOrNull { it.name == name }
          },
        currencyCode = handle.get<String>(KEY_FILTER_CURRENCY),
      )
  }
}
