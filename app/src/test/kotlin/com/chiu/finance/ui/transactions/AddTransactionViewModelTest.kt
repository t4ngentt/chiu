package com.chiu.finance.ui.transactions

import com.chiu.finance.testing.FakeAttachmentRepository

import androidx.lifecycle.SavedStateHandle
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.RecordTransfer
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.domain.tag.TagPalette
import com.chiu.finance.testing.FakeAccountRepository
import com.chiu.finance.domain.saved.SavedTransaction
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.testing.FakeSavedTransactionRepository
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddTransactionViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val accounts = FakeAccountRepository()
  private val transactions = FakeTransactionRepository()
  private val categories = FakeCategoryRepository()
  private val tags = FakeTagRepository()
  private val saved = FakeSavedTransactionRepository()
  private val clock =
    Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC)
  private lateinit var viewModel: AddTransactionViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    accounts.accounts.value = listOf(bank())
    viewModel =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        tags,
        RecordTransfer(transactions, clock),
        clock,
        saved,
        FakeAttachmentRepository(),
        SavedStateHandle(),
      )
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun process_death_restores_the_in_progress_transaction_draft() = runTest(dispatcher) {
    val handle = SavedStateHandle()
    val first =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        tags,
        RecordTransfer(transactions, clock),
        clock,
        saved,
        FakeAttachmentRepository(),
        handle,
      )
    advanceUntilIdle()
    first.open()
    first.onAmountChange("250")
    first.onMerchantChange("Cafe")
    first.onNoteChange("Lunch")
    first.onCategoryChange(Categories.Food.id)
    first.onTagToggle("tag-work")
    first.onDateChange(LocalDate.of(2026, 12, 3))
    first.onSaveAsFavouriteChange(true)
    first.onFavouriteLabelChange("Coffee")

    val restored =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        tags,
        RecordTransfer(transactions, clock),
        clock,
        saved,
        FakeAttachmentRepository(),
        handle,
      )
    val form = restored.formState.value!!
    assertEquals("250", form.amountInput)
    assertEquals("Cafe", form.merchant)
    assertEquals("Lunch", form.note)
    assertEquals(Categories.Food.id, form.categoryId)
    assertEquals(listOf("tag-work"), form.tagIds)
    assertEquals(LocalDate.of(2026, 12, 3), form.date)
    assertTrue(form.saveAsFavourite)
    assertEquals("Coffee", form.favouriteLabel)
    assertFalse(form.isSaving)
    assertNull(form.error)
  }

  @Test
  fun open_defaults_to_today_and_the_first_account_without_forcing_a_category() =
    runTest(dispatcher) {
      advanceUntilIdle()

      viewModel.open()

      val form = viewModel.formState.value!!
      assertEquals(LocalDate.of(2026, 12, 8), form.date)
      assertEquals("bank-1", form.accountId)
      assertEquals(TransactionType.EXPENSE, form.type)
      assertNull(form.categoryId)
    }

  @Test
  fun add_sheet_defaults_to_the_most_recently_used_account() = runTest(dispatcher) {
    accounts.accounts.value =
      listOf(
        Account("bank-1", "Bank 1", AccountType.BANK, Currencies.INR, 0),
        Account("bank-2", "Bank 2", AccountType.BANK, Currencies.INR, 0),
      )
    transactions.transactions.value =
      listOf(
        existingTransaction().copy(id = "older", accountId = "bank-1", date = LocalDate.of(2026, 12, 1)),
        existingTransaction().copy(id = "newer", accountId = "bank-2", date = LocalDate.of(2026, 12, 8)),
      )
    advanceUntilIdle()

    viewModel.open()

    assertEquals("bank-2", viewModel.formState.value?.accountId)
  }

  @Test
  fun opening_for_a_calendar_date_keeps_that_date() = runTest(dispatcher) {
    advanceUntilIdle()

    viewModel.openForDate(LocalDate.of(2026, 12, 20))

    assertEquals(LocalDate.of(2026, 12, 20), viewModel.formState.value?.date)
    assertEquals("bank-1", viewModel.formState.value?.accountId)
  }

  @Test
  fun deleting_a_transfer_removes_both_legs_and_undo_restores_them() = runTest(dispatcher) {
    val out =
      existingTransaction().copy(
        id = "out",
        type = TransactionType.TRANSFER_OUT,
        transferGroupId = "group",
        categoryId = null,
      )
    val incoming =
      existingTransaction().copy(
        id = "in",
        type = TransactionType.TRANSFER_IN,
        transferGroupId = "group",
        categoryId = null,
      )
    transactions.transactions.value = listOf(out, incoming)
    advanceUntilIdle()

    viewModel.deleteTransfer("group")
    advanceUntilIdle()
    assertTrue(transactions.transactions.value.isEmpty())
    assertEquals(listOf("group"), transactions.deletedTransferGroups)

    viewModel.undoDelete("out")
    advanceUntilIdle()
    assertEquals(2, transactions.transactions.value.size)
    assertTrue(transactions.transactions.value.all { it.transferGroupId == "group" })
  }

  @Test
  fun switching_type_drops_a_category_of_the_other_kind() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onCategoryChange(Categories.Food.id)

    viewModel.onTypeChange(TransactionType.INCOME)

    assertNull(viewModel.formState.value?.categoryId)
  }

  @Test
  fun a_successful_save_emits_exactly_one_completion_event() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")
    val events = mutableListOf<Unit>()
    val job =
      launch(UnconfinedTestDispatcher(testScheduler)) {
        viewModel.saved.collect { events += it }
      }

    viewModel.save()
    advanceUntilIdle()

    assertEquals(1, events.size)
    job.cancel()
  }

  @Test
  fun save_creates_an_expense_for_the_selected_account() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onCategoryChange(Categories.Food.id)
    viewModel.onAmountChange("250")

    viewModel.save()
    advanceUntilIdle()

    val saved = transactions.saved.single()
    assertEquals("bank-1", saved.accountId)
    assertEquals(Categories.Food.id, saved.categoryId)
    assertEquals(25_000L, saved.amountMinorUnits)
    assertEquals(TransactionType.EXPENSE, saved.type)
    assertEquals(LocalDate.of(2026, 12, 8), saved.date)
    assertNull(viewModel.formState.value)
  }

  @Test
  fun save_works_without_a_category() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")

    viewModel.save()
    advanceUntilIdle()

    assertNull(transactions.saved.single().categoryId)
  }

  @Test
  fun save_rejects_a_blank_or_zero_amount() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()

    viewModel.save()
    assertEquals(AddTransactionError.InvalidAmount, viewModel.formState.value?.error)

    viewModel.onAmountChange("0")
    viewModel.save()
    assertEquals(AddTransactionError.InvalidAmount, viewModel.formState.value?.error)
    assertEquals(0, transactions.saved.size)
  }

  @Test
  fun save_requires_an_account() = runTest(dispatcher) {
    accounts.accounts.value = emptyList()
    viewModel =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        tags,
        RecordTransfer(transactions, clock),
        clock,
        saved,
        FakeAttachmentRepository(),
        SavedStateHandle(),
      )
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")
    viewModel.onCategoryChange(Categories.Food.id)

    viewModel.save()

    assertEquals(AddTransactionError.AccountRequired, viewModel.formState.value?.error)
  }

  @Test
  fun saving_with_favourite_creates_a_reusable_template() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")
    viewModel.onMerchantChange("Cafe")
    viewModel.onCategoryChange(Categories.Food.id)
    viewModel.onSaveAsFavouriteChange(true)
    viewModel.onFavouriteLabelChange("Morning coffee")
    viewModel.onTagToggle("tag-work")

    viewModel.save()
    advanceUntilIdle()

    val template = saved.written.single()
    assertEquals("Morning coffee", template.label)
    assertEquals(listOf("tag-work"), template.tagIds)
    assertEquals(25_000L, template.amountMinorUnits)
    assertEquals("bank-1", template.accountId)
    assertEquals(Categories.Food.id, template.categoryId)
  }

  @Test
  fun a_favourite_without_a_label_uses_the_merchant() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")
    viewModel.onMerchantChange("Cafe")
    viewModel.onSaveAsFavouriteChange(true)

    viewModel.save()
    advanceUntilIdle()

    assertEquals("Cafe", saved.written.single().label)
  }

  @Test
  fun using_a_saved_template_prefills_the_form() = runTest(dispatcher) {
    advanceUntilIdle()
    val template =
      SavedTransaction(
        id = "saved",
        label = "Coffee",
        accountId = "bank-1",
        categoryId = Categories.Food.id,
        amountMinorUnits = 4_000,
        type = TransactionType.EXPENSE,
        merchant = "Cafe",
        note = "Regular",
      )

    viewModel.useSaved(template)

    val form = viewModel.formState.value!!
    assertEquals("bank-1", form.accountId)
    assertEquals("40", form.amountInput)
    assertEquals("Cafe", form.merchant)
    assertEquals("Regular", form.note)
  }

  @Test
  fun an_expense_defaults_to_spending() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()

    assertEquals(SpendClass.SPEND, viewModel.formState.value?.spendClass)
  }

  @Test
  fun an_expense_can_be_classified_as_p2p_and_is_saved_that_way() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")
    viewModel.onSpendClassChange(SpendClass.P2P)

    viewModel.save()
    advanceUntilIdle()

    assertEquals(SpendClass.P2P, transactions.saved.single().spendClass)
  }

  @Test
  fun switching_to_income_resets_the_spend_classification() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onSpendClassChange(SpendClass.P2P)

    viewModel.onTypeChange(TransactionType.INCOME)

    assertEquals(SpendClass.SPEND, viewModel.formState.value?.spendClass)
  }

  @Test
  fun opening_an_expense_for_edit_keeps_its_classification() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.openEdit(existingTransaction().copy(spendClass = SpendClass.P2P))

    assertEquals(SpendClass.P2P, viewModel.formState.value?.spendClass)
  }

  @Test
  fun toggling_a_tag_adds_and_removes_it() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onTagToggle("tag-work")
    assertEquals(listOf("tag-work"), viewModel.formState.value?.tagIds)

    viewModel.onTagToggle("tag-work")
    assertEquals(emptyList<String>(), viewModel.formState.value?.tagIds)
  }

  @Test
  fun merchant_and_note_are_trimmed_and_blank_becomes_null() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")
    viewModel.onMerchantChange("  Cafe  ")
    viewModel.onNoteChange("   ")

    viewModel.save()
    advanceUntilIdle()

    val saved = transactions.saved.single()
    assertEquals("Cafe", saved.merchant)
    assertNull(saved.note)
  }

  @Test
  fun open_edit_prefills_the_form() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.openEdit(existingTransaction())

    val form = viewModel.formState.value!!
    assertEquals("tx", form.transactionId)
    assertEquals("250", form.amountInput)
    assertEquals("Cafe", form.merchant)
    assertEquals("Lunch", form.note)
    assertEquals(true, form.isEditing)
  }

  @Test
  fun save_updates_the_existing_transaction() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.openEdit(existingTransaction())
    viewModel.onAmountChange("300")

    viewModel.save()
    advanceUntilIdle()

    val saved = transactions.saved.single()
    assertEquals("tx", saved.id)
    assertEquals(30_000L, saved.amountMinorUnits)
  }

  @Test
  fun delete_removes_the_transaction_and_records_it_for_undo() = runTest(dispatcher) {
    transactions.transactions.value = listOf(existingTransaction())
    advanceUntilIdle()
    viewModel.openEdit(existingTransaction())

    viewModel.delete()
    advanceUntilIdle()

    assertEquals(listOf("tx"), transactions.deleted)
    assertEquals("tx", viewModel.lastDeleted.value?.id)
    assertNull(viewModel.formState.value)
  }

  @Test
  fun undo_restores_the_deleted_transaction() = runTest(dispatcher) {
    transactions.transactions.value = listOf(existingTransaction())
    advanceUntilIdle()
    viewModel.openEdit(existingTransaction())
    viewModel.delete()
    advanceUntilIdle()

    viewModel.undoDelete()
    advanceUntilIdle()

    assertTrue(transactions.transactions.value.any { it.id == "tx" })
    assertNull(viewModel.lastDeleted.value)
  }

  @Test
  fun undo_restores_the_transaction_named_by_the_snackbar_when_deletes_overlap() =
    runTest(dispatcher) {
      val first = existingTransaction()
      val second = existingTransaction().copy(id = "tx-2", note = "Second")
      transactions.transactions.value = listOf(first, second)
      advanceUntilIdle()
      viewModel.openEdit(first)
      viewModel.delete()
      advanceUntilIdle()
      viewModel.openEdit(second)
      viewModel.delete()
      advanceUntilIdle()

      viewModel.undoDelete("tx")
      advanceUntilIdle()

      assertTrue(transactions.transactions.value.any { it.id == "tx" })
      assertFalse(transactions.transactions.value.any { it.id == "tx-2" })

      viewModel.undoDelete("tx-2")
      advanceUntilIdle()
      assertTrue(transactions.transactions.value.any { it.id == "tx-2" })
    }

  @Test
  fun failed_undo_keeps_transaction_available_and_reports_error() = runTest(dispatcher) {
    val failures = mutableListOf<Unit>()
    val job =
      launch(UnconfinedTestDispatcher(testScheduler)) {
        viewModel.undoFailure.collect { failures += it }
      }
    transactions.transactions.value = listOf(existingTransaction())
    advanceUntilIdle()
    viewModel.openEdit(existingTransaction())
    viewModel.delete()
    advanceUntilIdle()
    transactions.failSave = true

    viewModel.undoDelete()
    advanceUntilIdle()

    assertEquals(1, failures.size)
    assertEquals("tx", viewModel.lastDeleted.value?.id)
    assertFalse(transactions.transactions.value.any { it.id == "tx" })

    transactions.failSave = false
    viewModel.undoDelete()
    advanceUntilIdle()
    assertTrue(transactions.transactions.value.any { it.id == "tx" })
    assertNull(viewModel.lastDeleted.value)
    job.cancel()
  }

  @Test
  fun closing_while_saving_is_ignored_and_failure_stays_visible() = runTest(dispatcher) {
    transactions.saveGate = kotlinx.coroutines.CompletableDeferred()
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")
    viewModel.save()
    advanceUntilIdle()
    assertTrue(viewModel.formState.value?.isSaving == true)

    viewModel.close()
    assertTrue(viewModel.formState.value?.isSaving == true)

    transactions.failSave = true
    transactions.saveGate?.complete(Unit)
    advanceUntilIdle()
    assertEquals(AddTransactionError.SaveFailed, viewModel.formState.value?.error)
  }

  @Test
  fun open_for_an_account_prefills_the_source() = runTest(dispatcher) {
    accounts.accounts.value = listOf(bank(), cash())
    viewModel =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        tags,
        RecordTransfer(transactions, clock),
        clock,
        saved,
        FakeAttachmentRepository(),
        SavedStateHandle(),
      )
    advanceUntilIdle()

    viewModel.openForAccount("bank-2")

    assertEquals("bank-2", viewModel.formState.value?.accountId)
  }

  @Test
  fun a_transfer_saves_two_linked_legs_and_closes_the_sheet() = runTest(dispatcher) {
    accounts.accounts.value = listOf(bank(), cash())
    viewModel =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        tags,
        RecordTransfer(transactions, clock),
        clock,
        saved,
        FakeAttachmentRepository(),
        SavedStateHandle(),
      )
    advanceUntilIdle()
    viewModel.open()
    viewModel.onTransferChange()
    viewModel.onDestinationChange("bank-2")
    viewModel.onAmountChange("250")

    viewModel.save()
    advanceUntilIdle()

    assertEquals(2, transactions.saved.size)
    assertEquals(
      setOf(TransactionType.TRANSFER_OUT, TransactionType.TRANSFER_IN),
      transactions.saved.map { it.type }.toSet(),
    )
    assertNull(viewModel.formState.value)
  }

  @Test
  fun a_transfer_requires_a_destination() = runTest(dispatcher) {
    accounts.accounts.value = listOf(bank())
    viewModel =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        tags,
        RecordTransfer(transactions, clock),
        clock,
        saved,
        FakeAttachmentRepository(),
        SavedStateHandle(),
      )
    advanceUntilIdle()
    viewModel.open()
    viewModel.onTransferChange()
    viewModel.onAmountChange("250")

    viewModel.save()

    assertEquals(AddTransactionError.DestinationRequired, viewModel.formState.value?.error)
    assertTrue(transactions.saved.isEmpty())
  }

  @Test
  fun opening_a_transfer_leg_for_edit_is_ignored() = runTest(dispatcher) {
    advanceUntilIdle()
    val leg =
      existingTransaction().copy(
        type = TransactionType.TRANSFER_OUT,
        transferGroupId = "group",
      )

    viewModel.openEdit(leg)

    assertNull(viewModel.formState.value)
  }

  @Test
  fun recent_merchants_are_exposed_for_autocomplete() = runTest(dispatcher) {
    transactions.transactions.value =
      listOf(
        existingTransaction(),
        existingTransaction().copy(id = "tx-2", merchant = "Uber"),
        existingTransaction().copy(id = "tx-3", merchant = "Uber"),
      )
    advanceUntilIdle()

    assertEquals(listOf("Cafe", "Uber"), viewModel.recentMerchants.value)
  }

  @Test
  fun merchant_directory_candidates_are_exposed_for_autocomplete() = runTest(dispatcher) {
    transactions.transactions.value =
      listOf(
        existingTransaction().copy(id = "tx-1", merchant = "Rickshaw", date = LocalDate.of(2026, 12, 1)),
        existingTransaction().copy(id = "tx-2", merchant = "Rickshaw", date = LocalDate.of(2026, 12, 2)),
        existingTransaction().copy(id = "tx-3", merchant = "Uber", date = LocalDate.of(2026, 12, 3)),
      )
    advanceUntilIdle()

    assertEquals(
      listOf(
        com.chiu.finance.domain.merchant.MerchantCandidate("Rickshaw", 2, LocalDate.of(2026, 12, 2).toEpochDay()),
        com.chiu.finance.domain.merchant.MerchantCandidate("Uber", 1, LocalDate.of(2026, 12, 3).toEpochDay()),
      ),
      viewModel.merchantCandidates.value,
    )
  }

  @Test
  fun open_never_preselects_a_category_from_the_repository() = runTest(dispatcher) {
    categories.categories.value =
      listOf(Category("custom", "Custom", CategoryKind.EXPENSE), Categories.Food)
    advanceUntilIdle()

    viewModel.open()

    assertNull(viewModel.formState.value?.categoryId)
  }

  @Test
  fun save_and_another_keeps_context_and_clears_entry_fields() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onTypeChange(TransactionType.INCOME)
    viewModel.onCategoryChange(Categories.Salary.id)
    viewModel.onDateChange(LocalDate.of(2026, 12, 3))
    viewModel.onAmountChange("250")
    viewModel.onMerchantChange("Cafe")
    viewModel.onNoteChange("Lunch")
    viewModel.onTagToggle("tag-work")
    viewModel.onSaveAsFavouriteChange(true)
    viewModel.onFavouriteLabelChange("Coffee")
    val events = mutableListOf<Unit>()
    val job =
      launch(UnconfinedTestDispatcher(testScheduler)) {
        viewModel.saved.collect { events += it }
      }

    viewModel.saveAndAnother()
    advanceUntilIdle()

    val savedTransaction = transactions.saved.single()
    assertEquals(25_000L, savedTransaction.amountMinorUnits)
    val form = viewModel.formState.value!!
    assertNull(form.transactionId)
    assertEquals("", form.amountInput)
    assertEquals("", form.merchant)
    assertEquals("", form.note)
    assertEquals(emptyList<String>(), form.tagIds)
    assertFalse(form.saveAsFavourite)
    assertEquals("", form.favouriteLabel)
    assertNull(form.error)
    assertFalse(form.isSaving)
    assertEquals(TransactionType.INCOME, form.type)
    assertEquals(Categories.Salary.id, form.categoryId)
    assertEquals("bank-1", form.accountId)
    assertEquals(LocalDate.of(2026, 12, 3), form.date)
    assertEquals(1, form.entryGeneration)
    assertEquals(1, saved.written.size)
    assertEquals(1, events.size)
    job.cancel()
  }

  @Test
  fun save_and_another_can_repeat_and_the_normal_save_closes_the_sheet() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")
    viewModel.saveAndAnother()
    advanceUntilIdle()

    viewModel.onAmountChange("100")
    viewModel.save()
    advanceUntilIdle()

    assertEquals(listOf(25_000L, 10_000L), transactions.saved.map { it.amountMinorUnits })
    assertNull(viewModel.formState.value)
  }

  @Test
  fun save_and_another_is_ignored_for_edits_and_transfers() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.openEdit(existingTransaction())
    viewModel.saveAndAnother()
    advanceUntilIdle()

    assertTrue(transactions.saved.isEmpty())
    assertEquals("tx", viewModel.formState.value?.transactionId)

    viewModel.open()
    viewModel.onAmountChange("250")
    viewModel.onTransferChange()
    viewModel.saveAndAnother()
    advanceUntilIdle()

    assertTrue(transactions.saved.isEmpty())
    assertTrue(viewModel.formState.value?.isTransfer == true)
  }

  @Test
  fun failed_save_and_another_keeps_the_current_form() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()
    viewModel.onAmountChange("250")
    viewModel.onMerchantChange("Cafe")
    transactions.failSave = true

    viewModel.saveAndAnother()
    advanceUntilIdle()

    val form = viewModel.formState.value!!
    assertEquals("250", form.amountInput)
    assertEquals("Cafe", form.merchant)
    assertEquals(AddTransactionError.SaveFailed, form.error)
    assertFalse(form.isSaving)
    assertEquals(0, form.entryGeneration)
  }

  @Test
  fun save_and_another_reset_survives_recreation() = runTest(dispatcher) {
    val handle = SavedStateHandle()
    val first =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        tags,
        RecordTransfer(transactions, clock),
        clock,
        saved,
        FakeAttachmentRepository(),
        handle,
      )
    advanceUntilIdle()
    first.open()
    first.onAmountChange("250")
    first.onMerchantChange("Cafe")
    first.saveAndAnother()
    advanceUntilIdle()

    val restored =
      AddTransactionViewModel(
        accounts,
        transactions,
        categories,
        tags,
        RecordTransfer(transactions, clock),
        clock,
        saved,
        FakeAttachmentRepository(),
        handle,
      )
    val form = restored.formState.value!!
    assertEquals("", form.amountInput)
    assertEquals("", form.merchant)
    assertEquals("bank-1", form.accountId)
    assertEquals(1, form.entryGeneration)
  }

  @Test
  fun editing_a_transaction_keeps_its_category_and_tags() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.openEdit(existingTransaction().copy(tagIds = listOf("tag-work")))

    val form = viewModel.formState.value!!
    assertEquals(Categories.Food.id, form.categoryId)
    assertEquals(listOf("tag-work"), form.tagIds)
  }

  @Test
  fun creating_a_tag_saves_it_and_selects_it() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()

    viewModel.createTag("Work", "work", TagPalette.colors[2])
    advanceUntilIdle()

    val savedTag = tags.saved.single()
    assertEquals("Work", savedTag.name)
    assertEquals("work", savedTag.icon)
    assertEquals(TagPalette.colors[2], savedTag.color)
    assertEquals(listOf(savedTag.id), viewModel.formState.value?.tagIds)
  }

  @Test
  fun creating_a_category_saves_it_and_selects_it() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.open()

    viewModel.createCategory("Coffee")
    advanceUntilIdle()

    val savedCategory = categories.saved.single()
    assertEquals("Coffee", savedCategory.name)
    assertEquals(CategoryKind.EXPENSE, savedCategory.kind)
    assertEquals(savedCategory.id, viewModel.formState.value?.categoryId)
    assertFalse(viewModel.formState.value?.isCreatingCategory == true)
  }

  @Test
  fun creating_a_duplicate_selects_the_existing_tag() = runTest(dispatcher) {
    tags.tags.value = listOf(Tag("tag-work", "Work", archived = true))
    advanceUntilIdle()
    viewModel.open()

    viewModel.createTag("work", "work", TagPalette.colors[2])
    advanceUntilIdle()

    assertTrue(tags.saved.isEmpty())
    assertEquals(listOf("tag-work"), viewModel.formState.value?.tagIds)
  }

  @Test
  fun repeating_a_saved_template_copies_category_and_tags() = runTest(dispatcher) {
    advanceUntilIdle()
    val template =
      SavedTransaction(
        id = "saved",
        label = "Coffee",
        accountId = "bank-1",
        categoryId = null,
        amountMinorUnits = 4_000,
        type = TransactionType.EXPENSE,
        tagIds = listOf("tag-work"),
      )

    viewModel.useSaved(template)

    val form = viewModel.formState.value!!
    assertNull(form.categoryId)
    assertEquals(listOf("tag-work"), form.tagIds)
  }

  @Test
  fun editing_exposes_committed_attachments_for_the_transaction() = runTest(dispatcher) {
    val attachmentRepo = FakeAttachmentRepository()
    val attachment =
      com.chiu.finance.domain.attachment.TransactionAttachment(
        id = "att-1",
        transactionId = "tx",
        displayName = "receipt.pdf",
        mimeType = "application/pdf",
        sizeBytes = 100,
        storedFileName = "tx/att-1",
        createdAtEpochMillis = 1,
      )
    attachmentRepo.attachments.value = mapOf("tx" to listOf(attachment))
    val vm = viewModelWith(attachmentRepo)
    advanceUntilIdle()
    vm.openEdit(existingTransaction())
    advanceUntilIdle()

    assertEquals(listOf(attachment), vm.attachments.value)
  }

  @Test
  fun staging_tracks_busy_and_enforces_five_attachment_limit() = runTest(dispatcher) {
    val attachmentRepo = FakeAttachmentRepository()
    val vm = viewModelWith(attachmentRepo)
    advanceUntilIdle()
    vm.openEdit(existingTransaction())
    advanceUntilIdle()
    val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
    attachmentRepo.stageGate = gate
    vm.stageAttachment("content://test/a.png")
    runCurrent()
    assertTrue(vm.attachmentState.value.busy)
    gate.complete(Unit)
    attachmentRepo.stageGate = null
    advanceUntilIdle()
    assertFalse(vm.attachmentState.value.busy)
    repeat(4) { index ->
      vm.stageAttachment("content://test/$index.png")
      advanceUntilIdle()
    }
    assertEquals(5, vm.attachmentState.value.staged.size)

    vm.stageAttachment("content://test/sixth.png")
    advanceUntilIdle()

    assertEquals(
      com.chiu.finance.domain.attachment.AttachmentError.LimitReached,
      vm.attachmentState.value.error,
    )
    assertEquals(5, vm.attachmentState.value.staged.size)
  }

  @Test
  fun stage_failure_is_exposed_without_staging_a_file() = runTest(dispatcher) {
    val attachmentRepo = FakeAttachmentRepository()
    attachmentRepo.nextStageError =
      com.chiu.finance.domain.attachment.AttachmentError.UnsupportedType
    val vm = viewModelWith(attachmentRepo)
    advanceUntilIdle()
    vm.openEdit(existingTransaction())

    vm.stageAttachment("content://test/a.gif")
    advanceUntilIdle()

    assertEquals(
      com.chiu.finance.domain.attachment.AttachmentError.UnsupportedType,
      vm.attachmentState.value.error,
    )
    assertTrue(vm.attachmentState.value.staged.isEmpty())
    assertFalse(vm.attachmentState.value.busy)
  }

  @Test
  fun staged_and_committed_attachment_removal_rules_work() = runTest(dispatcher) {
    val attachmentRepo = FakeAttachmentRepository()
    val committed =
      com.chiu.finance.domain.attachment.TransactionAttachment(
        id = "att-1",
        transactionId = "tx",
        displayName = "receipt.pdf",
        mimeType = "application/pdf",
        sizeBytes = 100,
        storedFileName = "tx/att-1",
        createdAtEpochMillis = 1,
      )
    attachmentRepo.attachments.value = mapOf("tx" to listOf(committed))
    val vm = viewModelWith(attachmentRepo)
    advanceUntilIdle()
    vm.openEdit(existingTransaction())
    advanceUntilIdle()

    vm.removeAttachment("att-1")
    assertEquals(setOf("att-1"), vm.attachmentState.value.removedIds)

    vm.stageAttachment("content://test/new.png")
    advanceUntilIdle()
    val staged = vm.attachmentState.value.staged.single()
    vm.removeStagedAttachment(staged.id)
    advanceUntilIdle()

    assertTrue(vm.attachmentState.value.staged.isEmpty())
    assertEquals(listOf(staged), attachmentRepo.discarded)
  }

  @Test
  fun saving_an_edit_commits_staged_and_removed_attachments() = runTest(dispatcher) {
    val attachmentRepo = FakeAttachmentRepository()
    val committed =
      com.chiu.finance.domain.attachment.TransactionAttachment(
        id = "att-1",
        transactionId = "tx",
        displayName = "old.pdf",
        mimeType = "application/pdf",
        sizeBytes = 100,
        storedFileName = "tx/att-1",
        createdAtEpochMillis = 1,
      )
    attachmentRepo.attachments.value = mapOf("tx" to listOf(committed))
    val vm = viewModelWith(attachmentRepo)
    advanceUntilIdle()
    vm.openEdit(existingTransaction())
    advanceUntilIdle()
    vm.stageAttachment("content://test/new.png")
    advanceUntilIdle()
    val staged = vm.attachmentState.value.staged.single()
    vm.removeAttachment("att-1")
    vm.onAmountChange("300")

    vm.save()
    advanceUntilIdle()

    val call = attachmentRepo.commitCalls.single()
    assertEquals("tx", call.first)
    assertEquals(listOf(staged), call.second)
    assertEquals(listOf("att-1"), call.third)
    assertNull(vm.formState.value)
    assertTrue(vm.attachmentState.value.staged.isEmpty())
    assertTrue(vm.attachmentState.value.removedIds.isEmpty())
  }

  @Test
  fun failed_attachment_commit_keeps_edit_open_for_retry() = runTest(dispatcher) {
    val attachmentRepo = FakeAttachmentRepository()
    attachmentRepo.failCommit = true
    val vm = viewModelWith(attachmentRepo)
    advanceUntilIdle()
    vm.openEdit(existingTransaction())
    vm.onAmountChange("300")
    vm.stageAttachment("content://test/new.png")
    advanceUntilIdle()

    vm.save()
    advanceUntilIdle()

    assertEquals(AddTransactionError.SaveFailed, vm.formState.value?.error)
    assertEquals(1, vm.attachmentState.value.staged.size)
    assertFalse(vm.formState.value?.isSaving ?: true)
  }

  @Test
  fun closing_an_edit_discards_staged_attachments() = runTest(dispatcher) {
    val attachmentRepo = FakeAttachmentRepository()
    val vm = viewModelWith(attachmentRepo)
    advanceUntilIdle()
    vm.openEdit(existingTransaction())
    vm.stageAttachment("content://test/a.png")
    advanceUntilIdle()
    val staged = vm.attachmentState.value.staged.single()

    vm.close()
    advanceUntilIdle()

    assertEquals(listOf(staged), attachmentRepo.discarded)
    assertNull(vm.formState.value)
    assertTrue(vm.attachmentState.value.staged.isEmpty())
  }

  @Test
  fun deleting_a_transaction_keeps_attachments_until_the_undo_window_ends() =
    runTest(dispatcher) {
      val attachmentRepo = FakeAttachmentRepository()
      val vm = viewModelWith(attachmentRepo)
      transactions.transactions.value = listOf(existingTransaction())
      advanceUntilIdle()
      vm.openEdit(existingTransaction())

      vm.delete()
      advanceUntilIdle()
      assertTrue(attachmentRepo.deleted.isEmpty())

      vm.clearLastDeleted("tx")
      advanceUntilIdle()
      assertEquals(listOf("tx"), attachmentRepo.deleted)
    }

  @Test
  fun closing_during_a_busy_import_cancels_and_discards_staging() = runTest(dispatcher) {
    val attachmentRepo = FakeAttachmentRepository()
    val vm = viewModelWith(attachmentRepo)
    advanceUntilIdle()
    vm.openEdit(existingTransaction())
    val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
    attachmentRepo.stageGate = gate
    vm.stageAttachment("content://test/a.png")
    runCurrent()
    assertTrue(vm.attachmentState.value.busy)

    vm.close()
    advanceUntilIdle()

    assertNull(vm.formState.value)
    assertFalse(vm.attachmentState.value.busy)
    assertEquals(listOf("tx"), attachmentRepo.discardedStaging)
  }

  @Test
  fun saving_a_transfer_after_staging_attachments_cleans_them_up() = runTest(dispatcher) {
    accounts.accounts.value = listOf(bank(), cash())
    val attachmentRepo = FakeAttachmentRepository()
    val vm = viewModelWith(attachmentRepo)
    advanceUntilIdle()
    vm.openEdit(existingTransaction())
    vm.stageAttachment("content://test/a.png")
    advanceUntilIdle()
    val staged = vm.attachmentState.value.staged.single()

    vm.onTransferChange()
    vm.save()
    advanceUntilIdle()

    assertNull(vm.formState.value)
    assertTrue(vm.attachmentState.value.staged.isEmpty())
    assertEquals(listOf(staged), attachmentRepo.discarded)
  }

  @Test
  fun undoing_a_delete_keeps_attachments_untouched() = runTest(dispatcher) {
    val attachmentRepo = FakeAttachmentRepository()
    val vm = viewModelWith(attachmentRepo)
    transactions.transactions.value = listOf(existingTransaction())
    advanceUntilIdle()
    vm.openEdit(existingTransaction())
    vm.delete()
    advanceUntilIdle()

    vm.undoDelete("tx")
    advanceUntilIdle()

    assertTrue(transactions.transactions.value.any { it.id == "tx" })
    assertTrue(attachmentRepo.deleted.isEmpty())
  }

  private fun viewModelWith(
    attachmentRepo: FakeAttachmentRepository,
    handle: SavedStateHandle = SavedStateHandle(),
  ) =
    AddTransactionViewModel(
      accounts,
      transactions,
      categories,
      tags,
      RecordTransfer(transactions, clock),
      clock,
      saved,
      attachmentRepo,
      handle,
    )

  private fun existingTransaction() =
    Transaction(
      id = "tx",
      accountId = "bank-1",
      categoryId = Categories.Food.id,
      amountMinorUnits = 25_000,
      type = TransactionType.EXPENSE,
      date = LocalDate.of(2026, 12, 8),
      merchant = "Cafe",
      note = "Lunch",
    )


  @Test
  fun editing_a_transaction_on_an_archived_account_opens_the_form() = runTest(dispatcher) {
    val archived = bank().copy(archived = true)
    accounts.accounts.value = listOf(archived)
    advanceUntilIdle()
    val transaction =
      Transaction(
        id = "archived-tx",
        accountId = archived.id,
        categoryId = Categories.Food.id,
        amountMinorUnits = 25_000,
        type = TransactionType.EXPENSE,
        date = LocalDate.of(2026, 12, 2),
        merchant = "Cafe",
      )

    viewModel.openEdit(transaction)

    val form = viewModel.formState.value
    assertEquals(archived.id, form?.accountId)
    assertEquals("250", form?.amountInput)
  }

  private fun bank() =
    Account(
      id = "bank-1",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
    )

  private fun cash() =
    Account(
      id = "bank-2",
      name = "Cash",
      type = AccountType.CASH,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 0,
    )
}
