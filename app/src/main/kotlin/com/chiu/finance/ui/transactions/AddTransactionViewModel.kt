package com.chiu.finance.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.id.UuidV7
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.core.money.MoneyParser
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountRepository
import com.chiu.finance.domain.account.RecordTransfer
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionRepository
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.account.TransferError
import com.chiu.finance.domain.account.TransferOutcome
import com.chiu.finance.domain.account.isTransferLeg
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.saved.SavedTransaction
import com.chiu.finance.domain.saved.SavedTransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AddTransactionViewModel
@Inject
constructor(
  private val accountRepository: AccountRepository,
  private val transactionRepository: TransactionRepository,
  categoryRepository: CategoryRepository,
  private val recordTransfer: RecordTransfer,
  private val clock: Clock,
  private val savedRepository: SavedTransactionRepository,
) : ViewModel() {

  val accounts: StateFlow<List<Account>> =
    accountRepository
      .observeActiveAccounts()
      .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  val categories: StateFlow<List<Category>> =
    categoryRepository
      .observeActive()
      .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  val recentMerchants: StateFlow<List<String>> =
    transactionRepository
      .observeRecentMerchants()
      .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  val recentTags: StateFlow<List<String>> =
    transactionRepository
      .observeAll()
      .map { all -> all.flatMap { it.tags }.distinct().sorted() }
      .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  val savedTransactions: StateFlow<List<SavedTransaction>> =
    savedRepository.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  fun useSaved(saved: SavedTransaction) {
    val account = accounts.value.firstOrNull { it.id == saved.accountId } ?: return
    _formState.value =
      AddTransactionForm(
        amountInput = MoneyFormatter.forInput(saved.amountMinorUnits, account.currency),
        type = saved.type,
        accountId = saved.accountId,
        categoryId = saved.categoryId,
        date = LocalDate.now(clock),
        merchant = saved.merchant.orEmpty(),
        note = saved.note.orEmpty(),
      )
  }

  private val _formState = MutableStateFlow<AddTransactionForm?>(null)
  val formState: StateFlow<AddTransactionForm?> = _formState.asStateFlow()

  private val _lastDeleted = MutableStateFlow<Transaction?>(null)
  val lastDeleted: StateFlow<Transaction?> = _lastDeleted.asStateFlow()

  fun open() {
    openForAccount(accounts.value.firstOrNull()?.id)
  }

  fun openForAccount(accountId: String?) {
    val selected = accounts.value.firstOrNull { it.id == accountId } ?: accounts.value.firstOrNull()
    _formState.value =
      AddTransactionForm(
        accountId = selected?.id,
        categoryId = firstCategory(CategoryKind.EXPENSE),
        date = LocalDate.now(clock),
      )
  }

  fun openEdit(transaction: Transaction) {
    if (transaction.isTransferLeg) return
    val account = accounts.value.firstOrNull { it.id == transaction.accountId } ?: return
    _formState.value =
      AddTransactionForm(
        transactionId = transaction.id,
        amountInput = MoneyFormatter.forInput(transaction.amountMinorUnits, account.currency),
        type = transaction.type,
        accountId = transaction.accountId,
        categoryId = transaction.categoryId,
        date = transaction.date,
        merchant = transaction.merchant.orEmpty(),
        note = transaction.note.orEmpty(),
        tagsInput = transaction.tags.joinToString(", "),
        spendClass = transaction.spendClass,
      )
  }

  fun close() {
    _formState.value = null
  }

  fun onAmountChange(value: String) = update { it.copy(amountInput = value, error = null) }

  fun onTypeChange(type: TransactionType) = update { form ->
    val kind = if (type == TransactionType.INCOME) CategoryKind.INCOME else CategoryKind.EXPENSE
    form.copy(
      type = type,
      spendClass = SpendClass.SPEND,
      isTransfer = false,
      destinationAccountId = null,
      categoryId = firstCategory(kind) ?: form.categoryId,
      error = null,
    )
  }

  fun onSpendClassChange(spendClass: SpendClass) =
    update { it.copy(spendClass = spendClass, error = null) }

  fun onTransferChange() = update { form ->
    val destination =
      accounts.value.firstOrNull { it.id != form.accountId && !it.archived }?.id
    form.copy(
      isTransfer = true,
      spendClass = SpendClass.SPEND,
      categoryId = null,
      destinationAccountId = form.destinationAccountId ?: destination,
      error = null,
    )
  }

  fun onAccountChange(accountId: String) = update { form ->
    form.copy(
      accountId = accountId,
      destinationAccountId =
        form.destinationAccountId?.takeIf { it != accountId }
          ?: accounts.value.firstOrNull { it.id != accountId }?.id,
      error = null,
    )
  }

  fun onDestinationChange(accountId: String) =
    update { it.copy(destinationAccountId = accountId, error = null) }

  fun onCategoryChange(categoryId: String) =
    update { it.copy(categoryId = categoryId, error = null) }

  fun onDateChange(date: LocalDate) = update { it.copy(date = date, error = null) }

  fun onMerchantChange(value: String) = update { it.copy(merchant = value, error = null) }

  fun onNoteChange(value: String) = update { it.copy(note = value, error = null) }

  fun onTagsChange(value: String) = update { it.copy(tagsInput = value, error = null) }

  fun onSaveAsFavouriteChange(enabled: Boolean) =
    update { it.copy(saveAsFavourite = enabled, error = null) }

  fun onFavouriteLabelChange(value: String) =
    update { it.copy(favouriteLabel = value, error = null) }

  fun delete() {
    val form = _formState.value ?: return
    val id = form.transactionId ?: return
    viewModelScope.launch {
      try {
        val existing = transactionRepository.getById(id)
        if (existing == null) {
          setError(AddTransactionError.SaveFailed)
          return@launch
        }
        transactionRepository.delete(id)
        _lastDeleted.value = existing
        _formState.value = null
      } catch (_: Exception) {
        setError(AddTransactionError.SaveFailed)
      }
    }
  }

  fun undoDelete() {
    val transaction = _lastDeleted.value ?: return
    viewModelScope.launch {
      try {
        transactionRepository.save(transaction)
        _lastDeleted.value = null
      } catch (_: Exception) {
        // Keep the deleted transaction so Undo can be retried.
      }
    }
  }

  fun clearLastDeleted() {
    _lastDeleted.value = null
  }

  fun save() {
    val form = _formState.value ?: return
    if (form.isTransfer) {
      saveTransfer(form)
      return
    }
    val account =
      form.accountId?.let { id -> accounts.value.firstOrNull { it.id == id } }
        ?: return setError(AddTransactionError.AccountRequired)
    val categoryId = form.categoryId ?: return setError(AddTransactionError.CategoryRequired)
    val amount = MoneyParser.parse(form.amountInput, account.currency)
    if (amount == null || amount <= 0L) return setError(AddTransactionError.InvalidAmount)

    _formState.update { it?.copy(isSaving = true, error = null) }
    viewModelScope.launch {
      try {
        transactionRepository.save(
          Transaction(
            id = form.transactionId ?: UuidV7.generate(),
            accountId = account.id,
            categoryId = categoryId,
            amountMinorUnits = amount,
            type = form.type,
            date = form.date,
            merchant = form.merchant.trim().takeIf { it.isNotEmpty() },
            note = form.note.trim().takeIf { it.isNotEmpty() },
            tags = parseTags(form.tagsInput),
            spendClass = form.spendClass,
          )
        )
        if (form.saveAsFavourite && !form.isEditing && !form.isTransfer) {
          savedRepository.save(
            SavedTransaction(
              id = UuidV7.generate(),
              label =
                form.favouriteLabel.trim().ifEmpty {
                  form.merchant.trim().ifEmpty { "Favourite" }
                },
              accountId = account.id,
              categoryId = categoryId,
              amountMinorUnits = amount,
              type = form.type,
              merchant = form.merchant.trim().takeIf { it.isNotEmpty() },
              note = form.note.trim().takeIf { it.isNotEmpty() },
              sortOrder = savedTransactions.value.size,
              tags = parseTags(form.tagsInput),
            )
          )
        }
        _formState.value = null
      } catch (_: Exception) {
        _formState.update { it?.copy(isSaving = false, error = AddTransactionError.SaveFailed) }
      }
    }
  }

  private fun saveTransfer(form: AddTransactionForm) {
    val source =
      form.accountId?.let { id -> accounts.value.firstOrNull { it.id == id } }
        ?: return setError(AddTransactionError.AccountRequired)
    val destinationId = form.destinationAccountId
    if (destinationId.isNullOrBlank()) return setError(AddTransactionError.DestinationRequired)
    if (destinationId == source.id) return setError(AddTransactionError.SameAccount)
    val destination =
      accounts.value.firstOrNull { it.id == destinationId }
        ?: return setError(AddTransactionError.DestinationRequired)
    val amount = MoneyParser.parse(form.amountInput, source.currency)
    if (amount == null || amount <= 0L) return setError(AddTransactionError.InvalidAmount)

    _formState.update { it?.copy(isSaving = true, error = null) }
    viewModelScope.launch {
      val outcome =
        recordTransfer.execute(
          source = source,
          destination = destination,
          amountMinorUnits = amount,
          date = form.date,
          note = form.note,
        )
      when (outcome) {
        TransferOutcome.Success -> _formState.value = null
        is TransferOutcome.Failure ->
          _formState.update {
            it?.copy(isSaving = false, error = outcome.error.toUiError())
          }
      }
    }
  }

  private fun TransferError.toUiError(): AddTransactionError =
    when (this) {
      TransferError.SameAccount -> AddTransactionError.SameAccount
      TransferError.CurrencyMismatch -> AddTransactionError.CurrencyMismatch
      TransferError.ArchivedAccount -> AddTransactionError.AccountRequired
      TransferError.InvalidAmount -> AddTransactionError.InvalidAmount
      TransferError.SaveFailed -> AddTransactionError.SaveFailed
    }

  private fun parseTags(input: String): List<String> =
    input.split(',').map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(10)

  private fun firstCategory(kind: CategoryKind): String? =
    categories.value.firstOrNull { it.kind == kind && !it.archived }?.id

  private fun setError(error: AddTransactionError) {
    _formState.update { it?.copy(error = error) }
  }

  private inline fun update(transform: (AddTransactionForm) -> AddTransactionForm) {
    _formState.update { form -> form?.let(transform) }
  }
}
