package com.chiu.finance.ui.budgets

import android.content.res.Configuration

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import com.chiu.finance.ui.security.ChiuDatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import com.chiu.finance.ui.components.ChiuFilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.chiu.finance.ui.security.ChiuModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.chiu.finance.ui.components.ChiuTopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.AmountInput
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.GeometryPrivacyMasked
import com.chiu.finance.core.ui.GroupedAmountVisualTransformation
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.PrivacyGeometry
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.core.ui.effectiveGrouping
import com.chiu.finance.domain.budget.BudgetAlert
import com.chiu.finance.domain.budget.BudgetAlertKind
import com.chiu.finance.domain.budget.CategoryBudget
import com.chiu.finance.domain.budget.CategoryBudgetProgress
import com.chiu.finance.domain.budget.GoalProgress
import com.chiu.finance.domain.budget.MonthlyBudget
import com.chiu.finance.domain.budget.SavingsGoal
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.ui.components.ChiuEmptyState
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.components.ChiuSaveButton
import com.chiu.finance.ui.components.SectionHeading
import com.chiu.finance.ui.components.rememberRetainedSheetState
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.motion.ChiuMotion
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.theme.LocalChiuColors
import com.chiu.finance.ui.theme.moneyInline
import com.chiu.finance.ui.theme.moneySmall
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(
  viewModel: BudgetsViewModel,
  modifier: Modifier = Modifier,
  onAddAccount: () -> Unit = {},
  scrollToTopSignal: Int = 0,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val sheet by viewModel.sheet.collectAsStateWithLifecycle()
  val retainedSheet = rememberRetainedSheetState(sheet)

  Scaffold(
    modifier = modifier,
    topBar = {
      ChiuTopAppBar(
        title = { Text(stringResource(R.string.dock_budgets)) },
        actions = { PrivacyToggleButton() },
      )
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { padding ->
    when (val state = uiState) {
      BudgetsUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      BudgetsUiState.Empty ->
        ChiuEmptyState(
          icon = ChiuIcons.accounts,
          title = stringResource(R.string.budgets_empty_title),
          body = stringResource(R.string.budgets_empty_body),
          actionLabel = stringResource(R.string.add_account),
          onAction = onAddAccount,
          modifier = Modifier.padding(padding).fillMaxSize(),
        )
      BudgetsUiState.Error ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          ChiuErrorState(onRetry = viewModel::retry)
        }
      is BudgetsUiState.Content ->
        BudgetsContent(
          state = state,
          modifier = Modifier.padding(padding),
          scrollToTopSignal = scrollToTopSignal,
          onPrevious = viewModel::previousMonth,
          onNext = viewModel::nextMonth,
          onCurrencyChange = viewModel::selectCurrency,
          onEditPlan = viewModel::startPlan,
          onEditBudget = { viewModel.startCategoryBudget(it.budget.categoryId) },
          onAddBudget = { viewModel.startCategoryBudget() },
          onAddGoal = { viewModel.startGoal() },
          onEditGoal = { viewModel.startGoal(it.goal) },
          onContribute = { viewModel.startContribution(it.goal) },
        )
    }
  }

  retainedSheet.state?.let { state ->
    BudgetSheetHost(
      state = if (retainedSheet.closing) state.withSaving(false) else state,
      categories = (uiState as? BudgetsUiState.Content)?.categories.orEmpty(),
      currency = (uiState as? BudgetsUiState.Content)?.currency ?: return@let,
      viewModel = viewModel,
      closing = retainedSheet.closing,
      onHidden = retainedSheet::clear,
    )
  }
}

@Composable
private fun BudgetsContent(
  state: BudgetsUiState.Content,
  modifier: Modifier,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onCurrencyChange: (String) -> Unit,
  onEditPlan: () -> Unit,
  onEditBudget: (CategoryBudgetProgress) -> Unit,
  onAddBudget: () -> Unit,
  onAddGoal: () -> Unit,
  onEditGoal: (GoalProgress) -> Unit,
  onContribute: (GoalProgress) -> Unit,
  scrollToTopSignal: Int = 0,
) {
  val listState = rememberLazyListState()
  LaunchedEffect(scrollToTopSignal) {
    if (scrollToTopSignal > 0) listState.scrollToItem(0)
  }
  LazyColumn(
    state = listState,
    modifier = modifier.fillMaxSize().testTag("budgets-list"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item(key = "month") {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onPrevious) {
            Icon(
              ChiuIcons.chevronLeft,
              contentDescription = stringResource(R.string.previous_period),
            )
          }
          Surface(
            modifier = Modifier.weight(1f),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Text(
              text =
                state.month.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault())),
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.padding(vertical = 10.dp),
              textAlign = TextAlign.Center,
            )
          }
          IconButton(onClick = onNext) {
            Icon(
              ChiuIcons.chevronRight,
              contentDescription = stringResource(R.string.next_period),
            )
          }
        }
        if (state.currencies.size > 1) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.currencies.forEach { currency ->
              ChiuFilterChip(
                selected = currency == state.currency,
                onClick = { onCurrencyChange(currency.code) },
                label = { Text("${currency.code} ${currency.symbol}") },
              )
            }
          }
        }
      }
    }

    item(key = "overall") {
      OverallBudgetCard(state.monthly, state.currency, onEditPlan)
    }

    item(key = "budgets-header") {
      Row(verticalAlignment = Alignment.CenterVertically) {
        SectionHeading(
          title = stringResource(R.string.category_budgets),
          modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onAddBudget) { Text(stringResource(R.string.set_budget)) }
      }
    }

    if (state.monthly.categories.isEmpty()) {
      item(key = "budgets-empty") {
        Card {
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.no_budgets_title), style = MaterialTheme.typography.titleSmall)
            Text(
              stringResource(R.string.no_budgets_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = onAddBudget) { Text(stringResource(R.string.set_budget)) }
          }
        }
      }
    } else {
      items(state.monthly.categories, key = { it.budget.id }) { progress ->
        BudgetProgressRow(progress, onClick = { onEditBudget(progress) })
      }
    }

    item(key = "goals-header") {
      Row(verticalAlignment = Alignment.CenterVertically) {
        SectionHeading(
          title = stringResource(R.string.savings_goals),
          modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onAddGoal) { Text(stringResource(R.string.add_goal)) }
      }
    }

    if (state.goals.isEmpty()) {
      item(key = "goals-empty") {
        Card {
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.no_goals_title), style = MaterialTheme.typography.titleSmall)
            Text(
              stringResource(R.string.no_goals_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = onAddGoal) { Text(stringResource(R.string.add_goal)) }
          }
        }
      }
    } else {
      items(state.goals, key = { it.goal.id }) { progress ->
        GoalProgressRow(
          progress = progress,
          onClick = { onEditGoal(progress) },
          onContribute = { onContribute(progress) },
        )
      }
    }
  }
}

@Composable
private fun BudgetBar(fraction: Float, color: Color) {
  val hidden = LocalPrivacy.current
  val animated by
    animateFloatAsState(
      targetValue = PrivacyGeometry.maskFraction(fraction, hidden),
      animationSpec = ChiuMotion.chart(),
    )
  val shownFraction = if (hidden) 0f else animated
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(8.dp)
        .background(LocalChiuColors.current.progressTrack, RoundedCornerShape(50))
        .semantics { this[GeometryPrivacyMasked] = hidden }
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth(shownFraction)
          .fillMaxHeight()
          .background(color, RoundedCornerShape(50))
    )
  }
}

@Composable
private fun OverallBudgetCard(budget: MonthlyBudget, currency: Currency, onEditPlan: () -> Unit) {
  val negative = LocalChiuColors.current.negative
  if (budget.capMinorUnits == 0L) {
    Card(modifier = Modifier.fillMaxWidth()) {
      Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          stringResource(R.string.safe_to_spend),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          stringResource(R.string.budgets_set_cap_title),
          style = MaterialTheme.typography.titleMedium,
        )
        Text(
          stringResource(R.string.budgets_set_cap_body),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(
          onClick = onEditPlan,
          contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
        ) {
          Text(stringResource(R.string.set_plan))
        }
      }
    }
    return
  }
  Card(modifier = Modifier.fillMaxWidth()) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        stringResource(R.string.safe_to_spend),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      AmountText(
        amountMinorUnits = budget.safeToSpendMinorUnits,
        currency = currency,
        style = MaterialTheme.typography.displaySmall,
        color = if (budget.safeToSpendMinorUnits < 0) negative else MaterialTheme.colorScheme.onSurface,
      )
      BudgetBar(
        fraction = budget.overallFraction,
        color = if (budget.isOver) negative else MaterialTheme.colorScheme.primary,
      )
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.spent_of_cap), style = MaterialTheme.typography.bodySmall)
        AmountText(budget.spendingMinorUnits, currency, style = MaterialTheme.typography.bodySmall)
        Text(stringResource(R.string.of_cap), style = MaterialTheme.typography.bodySmall)
        AmountText(budget.capMinorUnits, currency, style = MaterialTheme.typography.bodySmall)
      }
      PlanBreakdownRow(
        label = stringResource(R.string.committed_recurring),
        amountMinorUnits = budget.committedRecurringMinorUnits,
        currency = currency,
      )
      PlanBreakdownRow(
        label = stringResource(R.string.bills_this_month),
        amountMinorUnits = budget.upcomingBillsMinorUnits,
        currency = currency,
      )
      PlanBreakdownRow(
        label = stringResource(R.string.loan_emis),
        amountMinorUnits = budget.upcomingDuesMinorUnits,
        currency = currency,
      )
      if (budget.upcomingDuesMinorUnits > 0) {
        Text(
          text = stringResource(R.string.loan_emis_hint),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      TextButton(
        onClick = onEditPlan,
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
      ) {
        Text(stringResource(R.string.edit_plan))
      }
    }
  }
}

@Composable
private fun PlanBreakdownRow(label: String, amountMinorUnits: Long, currency: Currency) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    AmountText(
      amountMinorUnits,
      currency,
      style = MaterialTheme.typography.moneyInline,
    )
  }
}

@Composable
private fun BudgetProgressRow(progress: CategoryBudgetProgress, onClick: () -> Unit) {
  val hidden = LocalPrivacy.current
  val negative = LocalChiuColors.current.negative
  val warning = LocalChiuColors.current.warning
  val color =
    when {
      progress.isOver -> negative
      progress.alert != null -> warning
      else -> MaterialTheme.colorScheme.primary
    }
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = progress.categoryName,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.weight(1f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      AmountText(
        progress.spentMinorUnits,
        progress.budget.currency,
        style = MaterialTheme.typography.moneyInline,
      )
      Text(
        " / ",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      AmountText(
        progress.budget.monthlyLimitMinorUnits,
        progress.budget.currency,
        style = MaterialTheme.typography.moneyInline,
      )
    }
    BudgetBar(fraction = progress.fraction, color = color)
    if (!hidden && (progress.isOver || progress.alert != null)) {
      Text(
        text =
          if (progress.isOver) {
            stringResource(
              R.string.over_budget_percent,
              (progress.fraction * 100).roundToInt(),
            )
          } else {
            stringResource(R.string.near_limit)
          },
        style = MaterialTheme.typography.labelSmall,
        color = color,
      )
    }
  }
}

@Composable
private fun GoalProgressRow(
  progress: GoalProgress,
  onClick: () -> Unit,
  onContribute: () -> Unit,
) {
  val goal = progress.goal
  Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = goal.name,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.weight(1f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (progress.isComplete) {
          Text(
            stringResource(R.string.goal_complete),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        AmountText(
          progress.contributedMinorUnits,
          goal.currency,
          style = MaterialTheme.typography.moneySmall,
        )
        Text(
          " ${stringResource(R.string.of_cap)} ",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AmountText(
          goal.targetMinorUnits,
          goal.currency,
          style = MaterialTheme.typography.moneyInline,
        )
      }
      if (progress.daysLeft != null && !progress.isComplete) {
        Text(
          text =
            if (progress.daysLeft >= 0) {
              pluralStringResource(
                R.plurals.days_left,
                progress.daysLeft.toInt(),
                progress.daysLeft,
              )
            } else {
              stringResource(R.string.target_date_passed)
            },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      BudgetBar(fraction = progress.fraction, color = MaterialTheme.colorScheme.primary)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onContribute) { Text(stringResource(R.string.contribute)) }
      }
    }
  }
}

private fun BudgetSheetState.withSaving(isSaving: Boolean): BudgetSheetState =
  when (this) {
    is BudgetSheetState.CategoryBudgetForm -> copy(isSaving = isSaving)
    is BudgetSheetState.PlanForm -> copy(isSaving = isSaving)
    is BudgetSheetState.GoalForm -> copy(isSaving = isSaving)
    is BudgetSheetState.ContributionForm -> copy(isSaving = isSaving)
  }

private fun BudgetSheetState.dirtyKey(): String =
  when (this) {
    is BudgetSheetState.CategoryBudgetForm -> "category-budget:${budgetId.orEmpty()}"
    is BudgetSheetState.PlanForm -> "plan"
    is BudgetSheetState.GoalForm -> "goal:${goalId.orEmpty()}"
    is BudgetSheetState.ContributionForm -> "contribution:$goalId:$date"
  }

private fun BudgetSheetState.dirtySignature(): String =
  when (this) {
    is BudgetSheetState.CategoryBudgetForm ->
      listOf(budgetId.orEmpty(), categoryId.orEmpty(), limitInput.trim()).joinToString("|")
    is BudgetSheetState.PlanForm ->
      listOf(capInput.trim(), committedInput.trim()).joinToString("|")
    is BudgetSheetState.GoalForm ->
      listOf(
        goalId.orEmpty(),
        name.trim(),
        targetInput.trim(),
        targetDate?.toString().orEmpty(),
      ).joinToString("|")
    is BudgetSheetState.ContributionForm ->
      listOf(goalId, amountInput.trim(), date.toString()).joinToString("|")
  }

private val BudgetSheetState.isSaving: Boolean
  get() =
    when (this) {
      is BudgetSheetState.CategoryBudgetForm -> isSaving
      is BudgetSheetState.PlanForm -> isSaving
      is BudgetSheetState.GoalForm -> isSaving
      is BudgetSheetState.ContributionForm -> isSaving
    }

private val BudgetSheetState.error: BudgetFormError?
  get() =
    when (this) {
      is BudgetSheetState.CategoryBudgetForm -> error
      is BudgetSheetState.PlanForm -> error
      is BudgetSheetState.GoalForm -> error
      is BudgetSheetState.ContributionForm -> error
    }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BudgetSheetHost(
  state: BudgetSheetState,
  categories: List<Category>,
  currency: Currency,
  viewModel: BudgetsViewModel,
  closing: Boolean = false,
  onHidden: () -> Unit = {},
) {
  ChiuModalBottomSheet(
    onDismissRequest = viewModel::dismissSheet,
    isSaving = state.isSaving,
    closing = closing,
    onHidden = onHidden,
    dirtyKey = state.dirtyKey(),
    dirtySignature = state.dirtySignature(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().imePadding()) {
      Column(
        modifier =
          Modifier.weight(1f, fill = false)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        when (state) {
          is BudgetSheetState.CategoryBudgetForm ->
            CategoryBudgetForm(state, categories, currency, viewModel)
          is BudgetSheetState.PlanForm -> PlanForm(state, currency, viewModel)
          is BudgetSheetState.GoalForm -> GoalForm(state, currency, viewModel)
          is BudgetSheetState.ContributionForm -> ContributionForm(state, currency, viewModel)
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        state.error?.let { ErrorText(it) }
        when (state) {
          is BudgetSheetState.CategoryBudgetForm ->
            if (state.isEditing) {
              TextButton(
                onClick = viewModel::deleteCategoryBudget,
                enabled = !state.isSaving,
              ) {
                Text(
                  stringResource(R.string.delete_budget),
                  color = MaterialTheme.colorScheme.error,
                )
              }
            }
          is BudgetSheetState.GoalForm ->
            if (state.isEditing) {
              TextButton(onClick = viewModel::archiveGoal, enabled = !state.isSaving) {
                Text(
                  stringResource(R.string.archive_goal),
                  color = MaterialTheme.colorScheme.error,
                )
              }
            }
          is BudgetSheetState.PlanForm, is BudgetSheetState.ContributionForm -> Unit
        }
        ChiuSaveButton(
          isSaving = state.isSaving,
          onClick = viewModel::saveSheet,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(stringResource(if (state.isSaving) R.string.saving else R.string.save))
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryBudgetForm(
  state: BudgetSheetState.CategoryBudgetForm,
  categories: List<Category>,
  currency: Currency,
  viewModel: BudgetsViewModel,
) {
  Text(
    stringResource(if (state.isEditing) R.string.edit_budget else R.string.set_budget),
    style = MaterialTheme.typography.headlineSmall,
  )
  Text(stringResource(R.string.category), style = MaterialTheme.typography.labelLarge)
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    categories
      .filter { it.kind == CategoryKind.EXPENSE }
      .forEach { category ->
        ChiuFilterChip(
          selected = state.categoryId == category.id,
          onClick = { viewModel.onCategoryChange(category.id) },
          label = { Text(category.name) },
        )
      }
  }
  MoneyField(
    value = state.limitInput,
    onValueChange = viewModel::onLimitChange,
    label = stringResource(R.string.monthly_limit),
    currency = currency,
    isError = state.error == BudgetFormError.InvalidAmount,
  )
}

@Composable
private fun PlanForm(
  state: BudgetSheetState.PlanForm,
  currency: Currency,
  viewModel: BudgetsViewModel,
) {
  Text(stringResource(R.string.monthly_plan), style = MaterialTheme.typography.headlineSmall)
  MoneyField(
    value = state.capInput,
    onValueChange = viewModel::onCapChange,
    label = stringResource(R.string.monthly_cap),
    currency = currency,
    isError = state.error == BudgetFormError.InvalidAmount,
  )
  MoneyField(
    value = state.committedInput,
    onValueChange = viewModel::onCommittedChange,
    label = stringResource(R.string.committed_recurring),
    currency = currency,
    isError = state.error == BudgetFormError.InvalidAmount,
  )
  Text(
    stringResource(R.string.committed_recurring_hint),
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

@Composable
private fun GoalForm(
  state: BudgetSheetState.GoalForm,
  currency: Currency,
  viewModel: BudgetsViewModel,
) {
  var showDatePicker by rememberSaveable { mutableStateOf(false) }
  Text(
    stringResource(if (state.isEditing) R.string.edit_goal else R.string.add_goal),
    style = MaterialTheme.typography.headlineSmall,
  )
  OutlinedTextField(
    value = state.name,
    onValueChange = viewModel::onGoalNameChange,
    label = { Text(stringResource(R.string.goal_name)) },
    isError = state.error == BudgetFormError.NameRequired,
    singleLine = true,
    modifier = Modifier.fillMaxWidth(),
  )
  MoneyField(
    value = state.targetInput,
    onValueChange = viewModel::onGoalTargetChange,
    label = stringResource(R.string.target_amount),
    currency = currency,
    isError = state.error == BudgetFormError.InvalidAmount,
  )
  OutlinedButton(
    onClick = { showDatePicker = true },
    modifier = Modifier.fillMaxWidth(),
  ) {
    Text(
      text =
        state.targetDate?.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
          ?: stringResource(R.string.target_date_optional)
    )
  }
  if (showDatePicker) {
    val pickerState =
      rememberDatePickerState(
        initialSelectedDateMillis =
          state.targetDate?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
      )
    ChiuDatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let { millis ->
              viewModel.onGoalDateChange(
                Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
              )
            }
            showDatePicker = false
          },
          enabled = pickerState.selectedDateMillis != null,
        ) {
          Text(stringResource(R.string.confirm))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }
}

@Composable
private fun ContributionForm(
  state: BudgetSheetState.ContributionForm,
  currency: Currency,
  viewModel: BudgetsViewModel,
) {
  var showDatePicker by rememberSaveable { mutableStateOf(false) }
  Text(state.goalName, style = MaterialTheme.typography.headlineSmall)
  Text(
    stringResource(R.string.contribute),
    style = MaterialTheme.typography.labelLarge,
  )
  MoneyField(
    value = state.amountInput,
    onValueChange = viewModel::onContributionAmountChange,
    label = stringResource(R.string.contribution_amount),
    currency = currency,
    isError = state.error == BudgetFormError.InvalidAmount,
  )
  OutlinedButton(
    onClick = { showDatePicker = true },
    modifier = Modifier.fillMaxWidth(),
  ) {
    Text(
      text =
        state.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    )
  }
  if (showDatePicker) {
    val pickerState =
      rememberDatePickerState(
        initialSelectedDateMillis = state.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
      )
    ChiuDatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let { millis ->
              viewModel.onContributionDateChange(
                Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
              )
            }
            showDatePicker = false
          },
          enabled = pickerState.selectedDateMillis != null,
        ) {
          Text(stringResource(R.string.confirm))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }
}

@Composable
private fun MoneyField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  currency: Currency,
  isError: Boolean = false,
) {
  val grouping = effectiveGrouping(currency, LocalGrouping.current)
  val amountVisual = remember(grouping) { GroupedAmountVisualTransformation(grouping) }
  OutlinedTextField(
    value = value,
    onValueChange = { onValueChange(AmountInput.sanitize(it, currency.minorUnits)) },
    label = { Text(label) },
    prefix = { Text(currency.symbol) },
    isError = isError,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    visualTransformation = amountVisual,
    singleLine = true,
    modifier = Modifier.fillMaxWidth(),
  )
}

@Composable
private fun ErrorText(error: BudgetFormError) {
  Text(
    text =
      stringResource(
        when (error) {
          BudgetFormError.InvalidAmount -> R.string.error_invalid_amount
          BudgetFormError.NameRequired -> R.string.error_name_required
          BudgetFormError.CategoryRequired -> R.string.error_category_required
          BudgetFormError.SaveFailed -> R.string.error_save_failed
          BudgetFormError.ArchiveFailed -> R.string.error_archive_failed
        }
      ),
    color = MaterialTheme.colorScheme.error,
    style = MaterialTheme.typography.bodySmall,
    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
  )
}

@Preview(showBackground = true, heightDp = 1600)
@Preview(
  name = "Dark",
  showBackground = true,
  heightDp = 1600,
  uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun BudgetsContentPreview() {
  val currency = Currencies.INR
  val foodBudget = CategoryBudget("b1", "food", currency, 10_00_000)
  val food =
    CategoryBudgetProgress(
      budget = foodBudget,
      categoryName = "Food",
      spentMinorUnits = 8_60_000,
      remainingMinorUnits = 1_40_000,
      fraction = 0.86f,
      isOver = false,
      alert = BudgetAlert(BudgetAlertKind.CATEGORY, "Food", 0.86f, false),
    )
  val rentBudget = CategoryBudget("b2", "rent", currency, 15_00_000)
  val rent =
    CategoryBudgetProgress(
      budget = rentBudget,
      categoryName = "Rent",
      spentMinorUnits = 15_00_000,
      remainingMinorUnits = 0,
      fraction = 1f,
      isOver = true,
      alert = BudgetAlert(BudgetAlertKind.CATEGORY, "Rent", 1f, true),
    )
  val monthly =
    MonthlyBudget(
      currency = currency,
      spendingMinorUnits = 28_00_000,
      capMinorUnits = 50_00_000,
      committedRecurringMinorUnits = 5_00_000,
      safeToSpendMinorUnits = 16_75_000,
      overallFraction = 0.56f,
      isOver = false,
      alerts = listOf(food.alert!!, rent.alert!!),
      categories = listOf(food, rent),
      upcomingDuesMinorUnits = 25_000,
    )
  val goal =
    GoalProgress(
      goal =
        SavingsGoal(
          id = "g1",
          name = "Japan trip",
          currency = currency,
          targetMinorUnits = 1_00_00_000,
          targetDate = LocalDate.of(2027, 5, 1),
        ),
      contributedMinorUnits = 35_00_000,
      remainingMinorUnits = 65_00_000,
      fraction = 0.35f,
      isComplete = false,
      daysLeft = 142,
    )
  ChiuTheme {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
      BudgetsContent(
        state =
          BudgetsUiState.Content(
            month = YearMonth.of(2026, 12),
            currency = currency,
            currencies = listOf(currency),
            monthly = monthly,
            goals = listOf(goal),
            categories = Categories.Expense,
          ),
        modifier = Modifier,
        onPrevious = {},
        onNext = {},
        onCurrencyChange = {},
        onEditPlan = {},
        onEditBudget = {},
        onAddBudget = {},
        onAddGoal = {},
        onEditGoal = {},
        onContribute = {},
      )
    }
  }
}
