package com.chiu.finance.ui.transactions

import androidx.lifecycle.SavedStateHandle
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
import com.chiu.finance.domain.attachment.AttachmentError
import com.chiu.finance.domain.attachment.AttachmentLimits
import com.chiu.finance.domain.attachment.AttachmentRepository
import com.chiu.finance.domain.attachment.AttachmentStageResult
import com.chiu.finance.domain.attachment.TransactionAttachment
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.merchant.MerchantCandidate
import com.chiu.finance.domain.saved.SavedTransaction
import com.chiu.finance.domain.saved.SavedTransactionRepository
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.domain.tag.TagPalette
import com.chiu.finance.domain.tag.TagRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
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
  private val attachmentRepository: AttachmentRepository,
  private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

  val accounts: StateFlow<List<Account>> =
    accountRepository
      .observeAllAccounts()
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

  val merchantCandidates: StateFlow<List<MerchantCandidate>> =
    transactionRepository
      .observeMerchantDirectory()
      .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  val allTransactions: StateFlow<List<Transaction>> =
    transactionRepository
      .observeAll()
      .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  val savedTransactions: StateFlow<List<SavedTransaction>> =
    savedRepository.observeAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  fun useSaved(saved: SavedTransaction) {
    val account = accounts.value.firstOrNull { it.id == saved.accountId } ?: return
    setForm(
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
    )
  }

  private val _formState = MutableStateFlow(restoreForm(savedStateHandle))
  val formState: StateFlow<AddTransactionForm?> = _formState.asStateFlow()

  private val _attachmentState = MutableStateFlow(AttachmentEditState())
  val attachmentState: StateFlow<AttachmentEditState> = _attachmentState.asStateFlow()

  private var attachmentJob: Job? = null

  val attachments: StateFlow<List<TransactionAttachment>> =
    _formState
      .flatMapLatest { form ->
        val id = form?.takeIf { it.isEditing }?.transactionId
        if (id == null) flowOf(emptyList())
        else attachmentRepository.observeForTransaction(id)
      }
      .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  private val _lastDeleted = MutableStateFlow<Transaction?>(null)
  val lastDeleted: StateFlow<Transaction?> = _lastDeleted.asStateFlow()
  private val pendingDeleted = MutableStateFlow<Map<String, Transaction>>(emptyMap())
  private val _deletedEvents = Channel<Transaction>(Channel.UNLIMITED)
  val deletedEvents = _deletedEvents.receiveAsFlow()
  private val _undoFailure = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
  val undoFailure = _undoFailure.asSharedFlow()
  private val _actionFailure = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
  val actionFailure = _actionFailure.asSharedFlow()

  private val _lastSaved = MutableStateFlow<Transaction?>(null)
  val lastSaved: StateFlow<Transaction?> = _lastSaved.asStateFlow()

  private val _quickAddNoAccounts = MutableStateFlow(false)
  val quickAddNoAccounts: StateFlow<Boolean> = _quickAddNoAccounts.asStateFlow()

  private val _saved = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
  val saved = _saved.asSharedFlow()

  fun open() {
    openForAccount(null)
  }

  fun openQuickAdd() {
    _quickAddNoAccounts.value = false
    viewModelScope.launch {
      val loaded = accountRepository.observeActiveAccounts().first()
      if (loaded.isEmpty()) {
        _quickAddNoAccounts.value = true
      } else if (_formState.value == null) {
        val selected = chooseAccount(loaded, requestedId = null)
        openNew(selected?.id, LocalDate.now(clock), loaded)
      }
    }
  }

  fun openForAccount(accountId: String?) {
    openNew(accountId, LocalDate.now(clock), accounts.value)
  }

  /** Calendar day-sheet entry: opens a fresh entry on the selected date. */
  fun openForDate(date: LocalDate) {
    openNew(null, date, accounts.value)
  }

  private fun openNew(accountId: String?, date: LocalDate, availableAccounts: List<Account>) {
    resetAttachmentEditing()
    val selected = chooseAccount(availableAccounts, accountId)
    _lastSaved.value = null
    setForm(
      AddTransactionForm(
        accountId = selected?.id,
        categoryId = null,
        date = date,
      )
    )
  }

  private fun chooseAccount(availableAccounts: List<Account>, requestedId: String?): Account? {
    val active = availableAccounts.filterNot { it.archived }.ifEmpty { availableAccounts }
    active.firstOrNull { it.id == requestedId }?.let { return it }
    val recentId =
      allTransactions.value
        .maxWithOrNull(compareBy<Transaction> { it.date }.thenBy { it.id })
        ?.accountId
    return active.firstOrNull { it.id == recentId } ?: active.firstOrNull()
  }

  fun openEdit(transaction: Transaction) {
    if (transaction.isTransferLeg) return
    val account = accounts.value.firstOrNull { it.id == transaction.accountId } ?: return
    resetAttachmentEditing()
    _lastSaved.value = null
    setForm(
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
    )
  }

  fun close() {
    if (_formState.value?.isSaving == true) return
    resetAttachmentEditing()
    setForm(null)
  }

  fun stageAttachment(uri: String) {
    val form = _formState.value ?: return
    val transactionId = form.transactionId ?: return
    if (!form.isEditing || form.isTransfer) return
    val state = _attachmentState.value
    if (state.busy) return
    val currentCount =
      attachments.value.count { it.id !in state.removedIds } + state.staged.size
    if (currentCount >= AttachmentLimits.MAX_PER_TRANSACTION) {
      _attachmentState.update { it.copy(error = AttachmentError.LimitReached) }
      return
    }
    _attachmentState.update { it.copy(busy = true, error = null) }
    attachmentJob?.cancel()
    attachmentJob =
      viewModelScope.launch {
        try {
          when (val result = attachmentRepository.stage(transactionId, uri)) {
            is AttachmentStageResult.Success -> {
              val stillEditing =
                _formState.value?.takeIf { it.isEditing }?.transactionId == transactionId
              if (stillEditing) {
                _attachmentState.update {
                  it.copy(staged = it.staged + result.attachment, busy = false)
                }
              } else {
                attachmentRepository.discardStaged(listOf(result.attachment))
                _attachmentState.update { it.copy(busy = false) }
              }
            }
            is AttachmentStageResult.Failure -> {
              _attachmentState.update { it.copy(busy = false, error = result.error) }
            }
          }
        } catch (cancelled: CancellationException) {
          throw cancelled
        } catch (_: Exception) {
          _attachmentState.update { it.copy(busy = false, error = AttachmentError.SaveFailed) }
        }
      }
  }

  fun removeStagedAttachment(id: String) {
    val state = _attachmentState.value
    if (state.busy) return
    val staged = state.staged.firstOrNull { it.id == id } ?: return
    _attachmentState.update {
      it.copy(staged = it.staged.filterNot { item -> item.id == id }, error = null)
    }
    viewModelScope.launch { runCatching { attachmentRepository.discardStaged(listOf(staged)) } }
  }

  fun removeAttachment(id: String) {
    if (_attachmentState.value.busy) return
    if (_attachmentState.value.staged.any { it.id == id }) {
      removeStagedAttachment(id)
      return
    }
    _attachmentState.update { it.copy(removedIds = it.removedIds + id, error = null) }
  }

  private fun resetAttachmentEditing() {
    val oldJob = attachmentJob
    attachmentJob = null
    val staged = _attachmentState.value.staged
    val transactionId = _formState.value?.transactionId
    _attachmentState.value = AttachmentEditState()
    if (oldJob != null || staged.isNotEmpty() || transactionId != null) {
      viewModelScope.launch {
        oldJob?.cancelAndJoin()
        if (transactionId != null) {
          runCatching { attachmentRepository.discardStaging(transactionId) }
        }
        if (staged.isNotEmpty()) {
          runCatching { attachmentRepository.discardStaged(staged) }
        }
      }
    }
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
        resetAttachmentEditing()
        pendingDeleted.update { it + (existing.id to existing) }
        _lastDeleted.value = existing
        setForm(null)
        _deletedEvents.trySend(existing)
      } catch (_: Exception) {
        setError(AddTransactionError.SaveFailed)
      }
    }
  }

  /** Deletes both legs of a transfer atomically and exposes them to the shared Undo snackbar. */
  fun deleteTransfer(groupId: String) {
    viewModelScope.launch {
      try {
        val transactions =
          allTransactions.value.ifEmpty { transactionRepository.observeAll().first() }
        val legs = transactions.filter { it.transferGroupId == groupId && it.isTransferLeg }
        val outLeg = legs.firstOrNull { it.type == TransactionType.TRANSFER_OUT } ?: return@launch
        val inLeg = legs.firstOrNull { it.type == TransactionType.TRANSFER_IN } ?: return@launch
        transactionRepository.deleteTransfer(groupId)
        pendingDeleted.update { it + (outLeg.id to outLeg) + (inLeg.id to inLeg) }
        _lastDeleted.value = outLeg
        _deletedEvents.trySend(outLeg)
      } catch (_: Exception) {
        _actionFailure.tryEmit(Unit)
      }
    }
  }

  fun undoDelete(transactionId: String? = null) {
    val transaction =
      transactionId?.let { pendingDeleted.value[it] } ?: _lastDeleted.value ?: return
    viewModelScope.launch {
      try {
        if (transaction.isTransferLeg) {
          val groupId = transaction.transferGroupId ?: return@launch
          val legs =
            pendingDeleted.value.values.filter {
              it.transferGroupId == groupId && it.isTransferLeg
            }
          val outLeg = legs.firstOrNull { it.type == TransactionType.TRANSFER_OUT } ?: return@launch
          val inLeg = legs.firstOrNull { it.type == TransactionType.TRANSFER_IN } ?: return@launch
          transactionRepository.saveTransfer(outLeg, inLeg)
          pendingDeleted.update { it - outLeg.id - inLeg.id }
          if (_lastDeleted.value?.id == transaction.id) _lastDeleted.value = null
        } else {
          transactionRepository.save(transaction)
          pendingDeleted.update { it - transaction.id }
          if (_lastDeleted.value?.id == transaction.id) _lastDeleted.value = null
        }
      } catch (_: Exception) {
        // Keep the pending transaction(s) so Undo can be retried and report the failure.
        _undoFailure.tryEmit(Unit)
      }
    }
  }

  fun clearLastDeleted(transactionId: String? = null) {
    if (transactionId == null) {
      pendingDeleted.value = emptyMap()
      _lastDeleted.value = null
    } else {
      val target = pendingDeleted.value[transactionId]
      val groupId = target?.takeIf { it.isTransferLeg }?.transferGroupId
      pendingDeleted.update { current ->
        if (groupId == null) {
          current - transactionId
        } else {
          current.filterValues { it.transferGroupId != groupId }
        }
      }
      if (_lastDeleted.value?.id == transactionId) _lastDeleted.value = null
      if (target != null && !target.isTransferLeg) {
        viewModelScope.launch {
          runCatching { attachmentRepository.deleteForTransaction(transactionId) }
        }
      }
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

  fun save() = saveInternal(andAnother = false)

  fun saveAndAnother() {
    val form = _formState.value ?: return
    if (form.isEditing || form.isTransfer) return
    saveInternal(andAnother = true)
  }

  private fun saveInternal(andAnother: Boolean) {
    val form = _formState.value ?: return
    if (form.isCreatingCategory || form.isSaving) return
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

    update { it.copy(isSaving = true, error = null) }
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
        if (form.isEditing) {
          val attachmentState = _attachmentState.value
          if (attachmentState.staged.isNotEmpty() || attachmentState.removedIds.isNotEmpty()) {
            attachmentRepository.commit(
              transaction.id,
              attachmentState.staged,
              attachmentState.removedIds.toList(),
            )
          }
          _attachmentState.value = AttachmentEditState()
        }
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
        if (andAnother) {
          setForm(
            AddTransactionForm(
              type = form.type,
              spendClass = form.spendClass,
              accountId = account.id,
              categoryId = categoryId,
              date = form.date,
              entryGeneration = form.entryGeneration + 1,
            )
          )
        } else {
          setForm(null)
        }
        _saved.tryEmit(Unit)
      } catch (_: Exception) {
        setForm(_formState.value?.copy(isSaving = false, error = AddTransactionError.SaveFailed))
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

    update { it.copy(isSaving = true, error = null) }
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
          resetAttachmentEditing()
          setForm(null)
          _saved.tryEmit(Unit)
        }
        is TransferOutcome.Failure ->
          setForm(_formState.value?.copy(isSaving = false, error = outcome.error.toUiError()))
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
    setForm(_formState.value?.copy(error = error))
  }

  private fun update(transform: (AddTransactionForm) -> AddTransactionForm) {
    val current = _formState.value ?: return
    setForm(transform(current))
  }

  private fun setForm(form: AddTransactionForm?) {
    _formState.value = form
    if (form == null) {
      clearSavedForm()
    } else {
      saveForm(form)
    }
  }

  private fun saveForm(form: AddTransactionForm) {
    savedStateHandle[KEY_FORM_OPEN] = true
    savedStateHandle[KEY_TRANSACTION_ID] = form.transactionId
    savedStateHandle[KEY_AMOUNT] = form.amountInput
    savedStateHandle[KEY_TYPE] = form.type.name
    savedStateHandle[KEY_SPEND_CLASS] = form.spendClass.name
    savedStateHandle[KEY_ACCOUNT_ID] = form.accountId
    savedStateHandle[KEY_CATEGORY_ID] = form.categoryId
    savedStateHandle[KEY_DATE] = form.date.toEpochDay()
    savedStateHandle[KEY_MERCHANT] = form.merchant
    savedStateHandle[KEY_NOTE] = form.note
    savedStateHandle[KEY_TAG_IDS] = ArrayList(form.tagIds)
    savedStateHandle[KEY_IS_TRANSFER] = form.isTransfer
    savedStateHandle[KEY_DESTINATION_ACCOUNT_ID] = form.destinationAccountId
    savedStateHandle[KEY_SAVE_FAVOURITE] = form.saveAsFavourite
    savedStateHandle[KEY_FAVOURITE_LABEL] = form.favouriteLabel
    savedStateHandle[KEY_ENTRY_GENERATION] = form.entryGeneration
  }

  private fun clearSavedForm() {
    listOf(
        KEY_FORM_OPEN,
        KEY_TRANSACTION_ID,
        KEY_AMOUNT,
        KEY_TYPE,
        KEY_SPEND_CLASS,
        KEY_ACCOUNT_ID,
        KEY_CATEGORY_ID,
        KEY_DATE,
        KEY_MERCHANT,
        KEY_NOTE,
        KEY_TAG_IDS,
        KEY_IS_TRANSFER,
        KEY_DESTINATION_ACCOUNT_ID,
        KEY_SAVE_FAVOURITE,
        KEY_FAVOURITE_LABEL,
        KEY_ENTRY_GENERATION,
      )
      .forEach { key -> savedStateHandle.remove<Any?>(key) }
  }

  private companion object {
    const val KEY_FORM_OPEN = "add_tx_open"
    const val KEY_TRANSACTION_ID = "add_tx_transaction_id"
    const val KEY_AMOUNT = "add_tx_amount"
    const val KEY_TYPE = "add_tx_type"
    const val KEY_SPEND_CLASS = "add_tx_spend_class"
    const val KEY_ACCOUNT_ID = "add_tx_account_id"
    const val KEY_CATEGORY_ID = "add_tx_category_id"
    const val KEY_DATE = "add_tx_date"
    const val KEY_MERCHANT = "add_tx_merchant"
    const val KEY_NOTE = "add_tx_note"
    const val KEY_TAG_IDS = "add_tx_tag_ids"
    const val KEY_IS_TRANSFER = "add_tx_is_transfer"
    const val KEY_DESTINATION_ACCOUNT_ID = "add_tx_destination_account_id"
    const val KEY_SAVE_FAVOURITE = "add_tx_save_favourite"
    const val KEY_FAVOURITE_LABEL = "add_tx_favourite_label"
    const val KEY_ENTRY_GENERATION = "add_tx_entry_generation"

    fun restoreForm(handle: SavedStateHandle): AddTransactionForm? {
      if (handle.get<Boolean>(KEY_FORM_OPEN) != true) return null
      val type =
        TransactionType.entries.firstOrNull { it.name == handle.get<String>(KEY_TYPE) }
          ?: TransactionType.EXPENSE
      val spendClass =
        SpendClass.entries.firstOrNull { it.name == handle.get<String>(KEY_SPEND_CLASS) }
          ?: SpendClass.SPEND
      return AddTransactionForm(
        transactionId = handle.get<String>(KEY_TRANSACTION_ID),
        amountInput = handle.get<String>(KEY_AMOUNT).orEmpty(),
        type = type,
        spendClass = spendClass,
        accountId = handle.get<String>(KEY_ACCOUNT_ID),
        categoryId = handle.get<String>(KEY_CATEGORY_ID),
        date = java.time.LocalDate.ofEpochDay(handle.get<Long>(KEY_DATE) ?: 0L),
        merchant = handle.get<String>(KEY_MERCHANT).orEmpty(),
        note = handle.get<String>(KEY_NOTE).orEmpty(),
        tagIds = handle.get<ArrayList<String>>(KEY_TAG_IDS).orEmpty(),
        isTransfer = handle.get<Boolean>(KEY_IS_TRANSFER) ?: false,
        destinationAccountId = handle.get<String>(KEY_DESTINATION_ACCOUNT_ID),
        saveAsFavourite = handle.get<Boolean>(KEY_SAVE_FAVOURITE) ?: false,
        favouriteLabel = handle.get<String>(KEY_FAVOURITE_LABEL).orEmpty(),
        entryGeneration = handle.get<Int>(KEY_ENTRY_GENERATION) ?: 0,
      )
    }
  }
}
