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
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.domain.tag.TagPalette
import com.chiu.finance.domain.tag.TagRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AddTransactionViewModel
@Inject
constructor(
  private val accountRepository: AccountRepository,
  private val transactionRepository: TransactionRepository,
  private val categoryRepository: CategoryRepository,
  private val tagRepository: TagRepository,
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

  val tags: StateFlow<List<Tag>> =
    tagRepository
      .observeAll()
      .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  val recentMerchants: StateFlow<List<String>> =
    transactionRepository
      .observeRecentMerchants()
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
        tagIds = saved.tagIds,
      )
  }

  private val _formState = MutableStateFlow<AddTransactionForm?>(null)
  val formState: StateFlow<AddTransactionForm?> = _formState.asStateFlow()

  private val _lastDeleted = MutableStateFlow<Transaction?>(null)
  val lastDeleted: StateFlow<Transaction?> = _lastDeleted.asStateFlow()
  private val pendingDeleted = MutableStateFlow<Map<String, Transaction>>(emptyMap())
  private val _deletedEvents = Channel<Transaction>(Channel.UNLIMITED)
  val deletedEvents = _deletedEvents.receiveAsFlow()
  private val _undoFailure = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
  val undoFailure = _undoFailure.asSharedFlow()

  private val _lastSaved = MutableStateFlow<Transaction?>(null)
  val lastSaved: StateFlow<Transaction?> = _lastSaved.asStateFlow()

  private val _quickAddNoAccounts = MutableStateFlow(false)
  val quickAddNoAccounts: StateFlow<Boolean> = _quickAddNoAccounts.asStateFlow()

  private val _saved = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
  val saved = _saved.asSharedFlow()

  fun open() {
    openForAccount(accounts.value.firstOrNull()?.id)
  }

  fun openQuickAdd() {
    _quickAddNoAccounts.value = false
    viewModelScope.launch {
      val loaded = accountRepository.observeActiveAccounts().first()
      if (loaded.isEmpty()) {
        _quickAddNoAccounts.value = true
      } else if (_formState.value == null) {
        openForAccount(loaded.first().id)
      }
    }
  }

  fun openForAccount(accountId: String?) {
    val selected = accounts.value.firstOrNull { it.id == accountId } ?: accounts.value.firstOrNull()
    _lastSaved.value = null
    _formState.value =
      AddTransactionForm(
        accountId = selected?.id,
        categoryId = null,
        date = LocalDate.now(clock),
      )
  }

  fun openEdit(transaction: Transaction) {
    if (transaction.isTransferLeg) return
    val account = accounts.value.firstOrNull { it.id == transaction.accountId } ?: return
    _lastSaved.value = null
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
        tagIds = transaction.tagIds,
        spendClass = transaction.spendClass,
      )
  }

  fun close() {
    if (_formState.value?.isSaving == true) return
    _formState.value = null
  }

  fun onAmountChange(value: String) = update { it.copy(amountInput = value, error = null) }

  fun onTypeChange(type: TransactionType) = update { form ->
    val kind = if (type == TransactionType.INCOME) CategoryKind.INCOME else CategoryKind.EXPENSE
    val selectedKind =
      form.categoryId?.let { id -> categories.value.firstOrNull { it.id == id }?.kind }
    form.copy(
      type = type,
      spendClass = SpendClass.SPEND,
      isTransfer = false,
      destinationAccountId = null,
      categoryId = form.categoryId.takeIf { selectedKind == kind },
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

  fun onCategoryChange(categoryId: String?) =
    update { it.copy(categoryId = categoryId, error = null) }

  fun onDateChange(date: LocalDate) = update { it.copy(date = date, error = null) }

  fun onMerchantChange(value: String) = update { it.copy(merchant = value, error = null) }

  fun onNoteChange(value: String) = update { it.copy(note = value, error = null) }

  fun onTagToggle(tagId: String) = update { form ->
    form.copy(
      tagIds = if (tagId in form.tagIds) form.tagIds - tagId else form.tagIds + tagId,
      error = null,
    )
  }

  fun createCategory(name: String) {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return
    val form = _formState.value ?: return
    val kind = if (form.type == TransactionType.INCOME) CategoryKind.INCOME else CategoryKind.EXPENSE
    val existing =
      categories.value.firstOrNull {
        it.kind == kind && it.name.equals(trimmed, ignoreCase = true)
      }
    if (existing != null) {
      update { current -> current.copy(categoryId = existing.id) }
      return
    }
    update { current -> current.copy(isCreatingCategory = true, error = null) }
    viewModelScope.launch {
      try {
        val sameKind = categories.value.filter { it.kind == kind }
        val category =
          Category(
            id = UuidV7.generate(),
            name = trimmed,
            kind = kind,
            color = TagPalette.colorAt(sameKind.size),
            sortOrder = (sameKind.maxOfOrNull { it.sortOrder } ?: -1) + 1,
          )
        categoryRepository.save(category)
        update { current ->
          current.copy(categoryId = category.id, isCreatingCategory = false)
        }
      } catch (_: Exception) {
        update { current -> current.copy(isCreatingCategory = false) }
        setError(AddTransactionError.SaveFailed)
      }
    }
  }

  fun createTag(name: String, icon: String?, color: String) {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return
    val existing = tags.value.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
    if (existing != null) {
      update { form -> form.copy(tagIds = (form.tagIds + existing.id).distinct()) }
      return
    }
    viewModelScope.launch {
      try {
        val tag =
          Tag(
            id = UuidV7.generate(),
            name = trimmed,
            icon = icon,
            color = color,
          )
        tagRepository.save(tag)
        update { form -> form.copy(tagIds = (form.tagIds + tag.id).distinct()) }
      } catch (_: Exception) {
        setError(AddTransactionError.SaveFailed)
      }
    }
  }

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
        pendingDeleted.update { it + (existing.id to existing) }
        _lastDeleted.value = existing
        _formState.value = null
        _deletedEvents.trySend(existing)
      } catch (_: Exception) {
        setError(AddTransactionError.SaveFailed)
      }
    }
  }

  fun undoDelete(transactionId: String? = null) {
    val transaction =
      transactionId?.let { pendingDeleted.value[it] } ?: _lastDeleted.value ?: return
    viewModelScope.launch {
      try {
        transactionRepository.save(transaction)
        pendingDeleted.update { it - transaction.id }
        if (_lastDeleted.value?.id == transaction.id) _lastDeleted.value = null
      } catch (_: Exception) {
        // Keep the pending transaction so Undo can be retried and report the failure.
        _undoFailure.tryEmit(Unit)
      }
    }
  }

  fun clearLastDeleted(transactionId: String? = null) {
    if (transactionId == null) {
      pendingDeleted.value = emptyMap()
      _lastDeleted.value = null
    } else {
      pendingDeleted.update { it - transactionId }
      if (_lastDeleted.value?.id == transactionId) _lastDeleted.value = null
    }
  }

  suspend fun undoLastSaved(): Boolean {
    val transaction = _lastSaved.value ?: return false
    return try {
      transactionRepository.delete(transaction.id)
      _lastSaved.value = null
      true
    } catch (_: Exception) {
      _undoFailure.tryEmit(Unit)
      false
    }
  }

  fun save() {
    val form = _formState.value ?: return
    if (form.isCreatingCategory) return
    if (form.isTransfer) {
      saveTransfer(form)
      return
    }
    val account =
      form.accountId?.let { id -> accounts.value.firstOrNull { it.id == id } }
        ?: return setError(AddTransactionError.AccountRequired)
    val categoryId = form.categoryId
    val amount = MoneyParser.parse(form.amountInput, account.currency)
    if (amount == null || amount <= 0L) return setError(AddTransactionError.InvalidAmount)

    _formState.update { it?.copy(isSaving = true, error = null) }
    viewModelScope.launch {
      try {
        val transaction =
          Transaction(
            id = form.transactionId ?: UuidV7.generate(),
            accountId = account.id,
            categoryId = categoryId,
            amountMinorUnits = amount,
            type = form.type,
            date = form.date,
            merchant = form.merchant.trim().takeIf { it.isNotEmpty() },
            note = form.note.trim().takeIf { it.isNotEmpty() },
            tagIds = form.tagIds,
            spendClass = form.spendClass,
          )
        transactionRepository.save(transaction)
        _lastSaved.value = transaction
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
              tagIds = form.tagIds,
            )
          )
        }
        _formState.value = null
        _saved.tryEmit(Unit)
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
        TransferOutcome.Success -> {
          _formState.value = null
          _saved.tryEmit(Unit)
        }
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

  private fun setError(error: AddTransactionError) {
    _formState.update { it?.copy(error = error) }
  }

  private inline fun update(transform: (AddTransactionForm) -> AddTransactionForm) {
    _formState.update { form -> form?.let(transform) }
  }
}
