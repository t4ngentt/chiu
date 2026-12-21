package com.chiu.finance.ui.dashboard

import android.content.res.Configuration

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow as LayoutFlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import com.chiu.finance.ui.security.ChiuDatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import com.chiu.finance.ui.components.ChiuFilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountBalance
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.dues.CardDue
import com.chiu.finance.domain.dues.LoanDue
import com.chiu.finance.domain.dues.UpcomingDues
import com.chiu.finance.domain.report.AccountReport
import com.chiu.finance.domain.report.CategoryTotal
import com.chiu.finance.domain.report.CurrencyReport
import com.chiu.finance.domain.report.DashboardReport
import com.chiu.finance.domain.report.FlowLink
import com.chiu.finance.domain.report.FlowNode
import com.chiu.finance.domain.report.FlowReport
import com.chiu.finance.domain.report.FlowRow
import com.chiu.finance.domain.report.MerchantTotal
import com.chiu.finance.domain.report.NetWorthSnapshot
import com.chiu.finance.domain.report.ReportPeriod
import com.chiu.finance.domain.report.TrendPoint
import com.chiu.finance.ui.bills.BillsUiState
import com.chiu.finance.ui.charts.CategoryBarRow
import com.chiu.finance.ui.charts.ChartCard
import com.chiu.finance.ui.charts.EmptyChart
import com.chiu.finance.ui.charts.KpiCard
import com.chiu.finance.ui.charts.Sparkline
import com.chiu.finance.ui.charts.TrendDataDisclosure
import com.chiu.finance.ui.charts.TrendChart
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.report.currencyReportSummary
import com.chiu.finance.ui.components.ChiuEmptyState
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.components.SectionHeading
import com.chiu.finance.ui.theme.LocalChiuColors
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.theme.moneyRow
import com.chiu.finance.ui.theme.moneySmall
import com.chiu.finance.ui.theme.moneyRow
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
  viewModel: DashboardViewModel,
  addTransactionViewModel: AddTransactionViewModel,
  onOpenAccounts: () -> Unit,
  onAddAccount: () -> Unit,
  onOpenLedger: (String) -> Unit,
  onOpenFlow: () -> Unit,
  onOpenNetWorth: () -> Unit,
  onOpenCalendar: (YearMonth) -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
  onOpenBills: () -> Unit = {},
  billsState: BillsUiState = BillsUiState.Empty,
  onAddBill: (() -> Unit)? = null,
  onOpenCategory: (CategoryTotal, LocalDate, LocalDate) -> Unit = { _, _, _ -> },
  scrollToTopSignal: Int = 0,
  onOpenCompare: () -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val range by viewModel.selectedRange.collectAsStateWithLifecycle()

  var showCustomRange by rememberSaveable { mutableStateOf(false) }

  Scaffold(
    modifier = modifier,
    containerColor = MaterialTheme.colorScheme.background,
  ) { padding ->
    when (val state = uiState) {
      DashboardUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      DashboardUiState.Error ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          ChiuErrorState(onRetry = viewModel::retry)
        }
      DashboardUiState.Empty ->
        EmptyDashboard(
          modifier = Modifier.padding(padding),
          onAddAccount = onAddAccount,
        )
      is DashboardUiState.Content ->
        DashboardContent(
          state = state,
          range = range,
          modifier = Modifier.padding(padding),
          scrollToTopSignal = scrollToTopSignal,
          onRangeChange = { selected ->
            when (selected) {
              DashboardRange.MONTH -> viewModel.selectRange(DashboardRange.MONTH)
              DashboardRange.YEAR -> viewModel.selectRange(DashboardRange.YEAR)
              DashboardRange.CUSTOM -> showCustomRange = true
            }
          },
          onPrevious = viewModel::previous,
          onNext = viewModel::next,
          onOpenSettings = onOpenSettings,
          onCurrencyChange = viewModel::selectCurrency,
          onOpenAccounts = onOpenAccounts,
          onOpenLedger = onOpenLedger,
          onOpenFlow = onOpenFlow,
          onOpenCompare = onOpenCompare,
          onOpenNetWorth = onOpenNetWorth,
          onOpenBills = onOpenBills,
          onAddBill = onAddBill,
          billsState = billsState,
          onOpenCalendar = onOpenCalendar,
          onAddExpense = addTransactionViewModel::open,
          onAddIncome = {
            addTransactionViewModel.open()
            addTransactionViewModel.onTypeChange(TransactionType.INCOME)
          },
          onTransfer = {
            addTransactionViewModel.open()
            addTransactionViewModel.onTransferChange()
          },
          onCategoryClick = { category ->
            onOpenCategory(category, state.report.period.start, state.report.period.endInclusive)
          },
        )
    }
  }

  if (showCustomRange) {
    val pickerState = rememberDateRangePickerState()
    ChiuDatePickerDialog(
      onDismissRequest = { showCustomRange = false },
      confirmButton = {
        TextButton(
          onClick = {
            val start = pickerState.selectedStartDateMillis
            val end = pickerState.selectedEndDateMillis
            if (start != null && end != null) {
              viewModel.setCustomRange(start.toLocalDate(), end.toLocalDate())
              showCustomRange = false
            }
          },
          enabled =
            pickerState.selectedStartDateMillis != null &&
              pickerState.selectedEndDateMillis != null,
        ) {
          Text(stringResource(R.string.confirm))
        }
      },
      dismissButton = {
        TextButton(onClick = { showCustomRange = false }) {
          Text(stringResource(R.string.cancel))
        }
      },
    ) {
      DateRangePicker(state = pickerState)
    }
  }
}

@Composable
private fun DashboardContent(
  state: DashboardUiState.Content,
  range: DashboardRange,
  modifier: Modifier,
  onRangeChange: (DashboardRange) -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onCurrencyChange: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onOpenAccounts: () -> Unit,
  onOpenLedger: (String) -> Unit,
  onOpenFlow: () -> Unit,
  onOpenCompare: () -> Unit,
  onOpenNetWorth: () -> Unit,
  onOpenBills: () -> Unit,
  onAddBill: (() -> Unit)? = null,
  billsState: BillsUiState,
  onOpenCalendar: (YearMonth) -> Unit,
  onAddExpense: () -> Unit,
  onAddIncome: () -> Unit,
  onTransfer: () -> Unit,
  onCategoryClick: (CategoryTotal) -> Unit,
  scrollToTopSignal: Int = 0,
) {
  val listState = rememberLazyListState()
  LaunchedEffect(scrollToTopSignal) {
    if (scrollToTopSignal > 0) listState.scrollToItem(0)
  }
  val selected = state.selected
  val period = state.report.period
  val selectedSummary = currencyReportSummary(period.label, selected)
  val negative = LocalChiuColors.current.negative
  val accounts =
    state.report.accounts.filter { it.account.currency == selected.currency }

  LazyColumn(
    state = listState,
    modifier = modifier.fillMaxSize().testTag("dashboard-list"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item(key = "header") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.home_greeting),
            style = MaterialTheme.typography.headlineMedium,
          )
          Text(
            text = stringResource(R.string.home_subtitle_period, period.label),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        PrivacyToggleButton()
        IconButton(onClick = onOpenSettings) {
          Icon(
            imageVector = ChiuIcons.settings,
            contentDescription = stringResource(R.string.settings),
          )
        }
      }
    }

    item(key = "period") {
      PeriodHeader(
        periodLabel = period.label,
        range = range,
        onRangeChange = onRangeChange,
        onPrevious = onPrevious,
        onNext = onNext,
        onOpenCalendar =
          if (range == DashboardRange.MONTH) {
            { onOpenCalendar(YearMonth.from(period.endInclusive)) }
          } else {
            null
          },
      )
    }

    if (state.report.currencies.size > 1) {
      item(key = "currencies") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          state.report.currencies.forEach { report ->
            ChiuFilterChip(
              selected = report.currency == selected.currency,
              onClick = { onCurrencyChange(report.currency.code) },
              label = { Text("${report.currency.code} ${report.currency.symbol}") },
            )
          }
        }
      }
    }

    item(key = "hero") {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KpiCard(
          label = stringResource(R.string.spent_period_label, period.label),
          amountMinorUnits = selected.spendingMinorUnits,
          currency = selected.currency,
          sparkline = selected.trend,
        )
        SpendingDelta(
          delta = selected.spendingDeltaMinorUnits,
          previous = selected.previousSpendingMinorUnits,
          currency = selected.currency,
        )
        FlowRowOfTotals(
          income = selected.incomeMinorUnits,
          out = selected.expenseMinorUnits,
          currency = selected.currency,
        )
      }
    }

    item(key = "quick-actions") {
      QuickActions(
        onAddExpense = onAddExpense,
        onAddIncome = onAddIncome,
        onTransfer = onTransfer,
        onOpenAccounts = onOpenAccounts,
      )
    }

    item(key = "categories") {
      ChartCard(
        title = stringResource(R.string.where_it_went),
        takeaway =
          if (selected.categories.isEmpty()) {
            stringResource(R.string.no_spending_body)
          } else {
            stringResource(R.string.spending_this_period, period.label)
          },
      ) {
        if (selected.categories.isEmpty()) {
          EmptyChart(
            title = stringResource(R.string.no_spending_title),
            body = stringResource(R.string.no_spending_body),
            actionLabel = stringResource(R.string.add_expense),
            onAction = onAddExpense,
          )
        } else {
          val max = selected.categories.first().amountMinorUnits.coerceAtLeast(1)
          selected.categories.take(6).forEach { category ->
            CategoryBarRow(
              name = category.name,
              amountMinorUnits = category.amountMinorUnits,
              currency = selected.currency,
              fraction = category.amountMinorUnits.toFloat() / max,
              onClick = category.categoryId?.let { { onCategoryClick(category) } },
            )
          }
          if (selected.categories.size > 6) {
            val extra = selected.categories.size - 6
            Text(
              text = pluralStringResource(R.plurals.more_categories, extra, extra),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    state.netWorth.snapshot(selected.currency)?.takeIf { snapshot ->
      snapshot.liabilitiesMinorUnits > 0 || accounts.size > 1
    }?.let { snapshot ->
      item(key = "net-worth") {
        NetWorthCard(
          snapshot = snapshot,
          history = state.netWorth.history(selected.currency),
          onClick = onOpenNetWorth,
        )
      }
    }

    item(key = "coming-up") {
      ComingUpSection(
        dues = state.dues,
        billsState = billsState,
        onOpenBills = onOpenBills,
        onOpenLedger = onOpenLedger,
        onAddBill = onAddBill,
      )
    }

    if (accounts.isNotEmpty()) {
      item(key = "accounts-header") {
        SectionHeading(stringResource(R.string.accounts_title))
      }
      items(accounts, key = { it.account.id }) { report ->
        AccountSummaryCard(report, onClick = { onOpenLedger(report.account.id) })
      }
    }

    item(key = "trend") {
      val hidden = LocalPrivacy.current
      ChartCard(
        title = stringResource(R.string.spending_trend),
        takeaway = if (hidden) stringResource(R.string.amounts_hidden) else selectedSummary,
      ) {
        if (selected.trend.all { it.amountMinorUnits == 0L }) {
          EmptyChart(
            title = stringResource(R.string.no_spending_title),
            body = stringResource(R.string.no_spending_body),
          )
        } else {
          TrendChart(points = selected.trend, summary = selectedSummary)
          TrendDataDisclosure(
            points = selected.trend,
            currency = selected.currency,
            extraRows =
              listOf(
                com.chiu.finance.ui.charts.DataTableRow(
                  label = stringResource(R.string.period_total),
                  amountMinorUnits = selected.spendingMinorUnits,
                )
              ),
          )
        }
      }
    }

    item(key = "merchants") {
      ChartCard(
        title = stringResource(R.string.top_merchants),
        takeaway = stringResource(R.string.top_merchants_body),
      ) {
        if (selected.topMerchants.isEmpty()) {
          EmptyChart(
            title = stringResource(R.string.no_merchants_title),
            body = stringResource(R.string.no_merchants_body),
          )
        } else {
          val max = selected.topMerchants.first().amountMinorUnits.coerceAtLeast(1)
          selected.topMerchants.forEach { merchant ->
            CategoryBarRow(
              name = merchant.merchant,
              amountMinorUnits = merchant.amountMinorUnits,
              currency = selected.currency,
              fraction = merchant.amountMinorUnits.toFloat() / max,
            )
          }
        }
      }
    }

    item(key = "flow-card") {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clickable(onClick = onOpenFlow)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(stringResource(R.string.view_flow), style = MaterialTheme.typography.titleMedium)
          Text(
            text = stringResource(R.string.view_flow_body, period.label),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(ChiuIcons.chevronRight, contentDescription = null)
      }
    }

    item(key = "compare-card") {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clickable(onClick = onOpenCompare)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            stringResource(R.string.compare_home_title),
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = stringResource(R.string.compare_home_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(ChiuIcons.chevronRight, contentDescription = null)
      }
    }
  }
}

@Composable
private fun NetWorthCard(
  snapshot: NetWorthSnapshot,
  history: List<TrendPoint>,
  onClick: () -> Unit,
) {
  val hidden = LocalPrivacy.current
  Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(stringResource(R.string.net_worth), style = MaterialTheme.typography.titleMedium)
          Text(
            text = stringResource(R.string.net_worth_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(ChiuIcons.chevronRight, contentDescription = null)
      }
      AmountText(
        amountMinorUnits = snapshot.netMinorUnits,
        currency = snapshot.currency,
        style = MaterialTheme.typography.headlineSmall,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.net_worth_assets),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          AmountText(
            amountMinorUnits = snapshot.assetsMinorUnits,
            currency = snapshot.currency,
            style = MaterialTheme.typography.titleSmall,
          )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.net_worth_liabilities),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          AmountText(
            amountMinorUnits = snapshot.liabilitiesMinorUnits,
            currency = snapshot.currency,
            style = MaterialTheme.typography.titleSmall,
          )
        }
      }
      if (history.size > 1) {
        Sparkline(
          points = history,
          summary =
            if (hidden) stringResource(R.string.amounts_hidden)
            else stringResource(R.string.net_worth_trend),
          modifier = Modifier.fillMaxWidth().height(52.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickActions(
  onAddExpense: () -> Unit,
  onAddIncome: () -> Unit,
  onTransfer: () -> Unit,
  onOpenAccounts: () -> Unit,
) {
  val largeText = LocalDensity.current.fontScale >= 1.5f
  if (largeText) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        QuickAction(
          icon = ChiuIcons.expense,
          labelRes = R.string.add_expense,
          onClick = onAddExpense,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        QuickAction(
          icon = ChiuIcons.income,
          labelRes = R.string.add_income,
          onClick = onAddIncome,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        QuickAction(
          icon = ChiuIcons.transfer,
          labelRes = R.string.transfer,
          onClick = onTransfer,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        QuickAction(
          icon = ChiuIcons.accounts,
          labelRes = R.string.accounts_title,
          onClick = onOpenAccounts,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
    }
  } else {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      QuickActionCompact(
        icon = ChiuIcons.expense,
        labelRes = R.string.add_expense,
        onClick = onAddExpense,
        modifier = Modifier.weight(1f),
      )
      QuickActionCompact(
        icon = ChiuIcons.income,
        labelRes = R.string.add_income,
        onClick = onAddIncome,
        modifier = Modifier.weight(1f),
      )
      QuickActionCompact(
        icon = ChiuIcons.transfer,
        labelRes = R.string.transfer,
        onClick = onTransfer,
        modifier = Modifier.weight(1f),
      )
      QuickActionCompact(
        icon = ChiuIcons.accounts,
        labelRes = R.string.accounts_title,
        onClick = onOpenAccounts,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun QuickActionCompact(
  icon: ImageVector,
  labelRes: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(MaterialTheme.shapes.small)
        .clickable(onClick = onClick)
        .padding(horizontal = 2.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      icon,
      contentDescription = null,
      modifier = Modifier.size(18.dp),
      tint = MaterialTheme.colorScheme.primary,
    )
    Spacer(Modifier.height(2.dp))
    Text(
      text = stringResource(labelRes),
      style = MaterialTheme.typography.labelSmall,
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun QuickAction(
  icon: ImageVector,
  labelRes: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  QuickActionCompact(icon = icon, labelRes = labelRes, onClick = onClick, modifier = modifier.heightIn(min = 64.dp))
}

@Composable
private fun PeriodHeader(
  periodLabel: String,
  range: DashboardRange,
  onRangeChange: (DashboardRange) -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onOpenCalendar: (() -> Unit)?,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onPrevious) {
        Icon(
          imageVector = ChiuIcons.chevronLeft,
          contentDescription = stringResource(R.string.previous_period),
        )
      }
      Surface(
        modifier =
          Modifier.weight(1f).then(
            if (onOpenCalendar != null) {
              Modifier.clickable(onClick = onOpenCalendar).testTag("dashboard-month-pill")
            } else {
              Modifier
            }
          ),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Text(
          text = periodLabel,
          style = MaterialTheme.typography.titleMedium,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(vertical = 10.dp),
        )
      }
      IconButton(onClick = onNext) {
        Icon(
          imageVector = ChiuIcons.chevronRight,
          contentDescription = stringResource(R.string.next_period),
        )
      }
    }
    val largeText = LocalDensity.current.fontScale >= 1.5f
    if (largeText) {
      LayoutFlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        DashboardRange.entries.forEach { option ->
          ChiuFilterChip(
            selected = option == range,
            onClick = { onRangeChange(option) },
            label = { Text(rangeLabel(option)) },
          )
        }
      }
    } else {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        DashboardRange.entries.forEachIndexed { index, option ->
          SegmentedButton(
            selected = option == range,
            onClick = { onRangeChange(option) },
            shape = SegmentedButtonDefaults.itemShape(index, DashboardRange.entries.size),
            label = {
              Text(
                text = rangeLabel(option),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                softWrap = true,
                overflow = TextOverflow.Ellipsis,
              )
            },
          )
        }
      }
    }
  }
}

@Composable
private fun rangeLabel(range: DashboardRange): String =
  stringResource(
    when (range) {
      DashboardRange.MONTH -> R.string.range_month
      DashboardRange.YEAR -> R.string.range_year
      DashboardRange.CUSTOM -> R.string.range_custom
    }
  )

private data class ComingUpRow(
  val date: LocalDate,
  val name: String,
  val amountMinorUnits: Long,
  val currency: Currency,
  val overdue: Boolean,
  val onClick: () -> Unit,
)

@Composable
private fun ComingUpSection(
  dues: UpcomingDues?,
  billsState: BillsUiState,
  onOpenBills: () -> Unit,
  onOpenLedger: (String) -> Unit,
  onAddBill: (() -> Unit)?,
) {
  val billsContent = billsState as? BillsUiState.Content
  val bills = billsContent?.bills.orEmpty()
  val openBillRows =
    billsContent?.occurrences.orEmpty()
      .filter { it.occurrence.isOpen && it.bill.active }
      .sortedBy { it.occurrence.effectiveDueDate }
  val hasBills = bills.isNotEmpty() || billsContent?.occurrences?.isNotEmpty() == true
  val hasDues = dues != null && !dues.isEmpty
  val noBills =
    billsState is BillsUiState.Empty ||
      (billsContent != null && bills.isEmpty() && billsContent.occurrences.isEmpty())
  if (!hasBills && !hasDues && !noBills) return

  val allRows =
    buildList {
        dues?.cards?.forEach { due ->
          add(
            ComingUpRow(
              date = due.dueDate,
              name = due.accountName,
              amountMinorUnits = due.amountDueMinorUnits,
              currency = dues.currency,
              overdue = due.isOverdue,
              onClick = { onOpenLedger(due.accountId) },
            )
          )
        }
        dues?.loans?.forEach { due ->
          add(
            ComingUpRow(
              date = due.dueDate,
              name = due.accountName,
              amountMinorUnits = due.amountMinorUnits,
              currency = dues.currency,
              overdue = false,
              onClick = { onOpenLedger(due.accountId) },
            )
          )
        }
        openBillRows.forEach { row ->
          add(
            ComingUpRow(
              date = row.occurrence.effectiveDueDate,
              name = row.bill.name,
              amountMinorUnits = row.occurrence.amountMinorUnits,
              currency = row.account.currency,
              overdue = row.isOverdue,
              onClick = onOpenBills,
            )
          )
        }
      }
      .sortedBy { it.date }
  val rows = allRows.take(3)
  val formatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
  val negative = LocalChiuColors.current.negative

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    SectionHeading(stringResource(R.string.coming_up))
    if (rows.isNotEmpty()) {
      Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
          rows.forEachIndexed { index, row ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable(onClick = row.onClick)
                  .heightIn(min = 48.dp)
                  .padding(horizontal = 16.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = row.name,
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  if (row.overdue) {
                    Text(
                      text = stringResource(R.string.overdue),
                      style = MaterialTheme.typography.labelSmall,
                      color = negative,
                    )
                  }
                  Text(
                    text = row.date.format(formatter),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Spacer(Modifier.width(8.dp))
              AmountText(
                amountMinorUnits = row.amountMinorUnits,
                currency = row.currency,
                style = MaterialTheme.typography.moneyRow,
              )
            }
            if (index < rows.lastIndex) {
              HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
              )
            }
          }
        }
    } else if (hasBills) {
      Text(
        text = stringResource(R.string.all_caught_up),
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(vertical = 8.dp),
      )
    }
    if (hasBills) {
      TextButton(
        onClick = onOpenBills,
        modifier = Modifier.testTag("coming-up-all-bills"),
      ) {
        Text(stringResource(R.string.all_bills))
      }
    }
    if (noBills) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.bills_empty_title),
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text = stringResource(R.string.bills_empty_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        TextButton(onClick = onAddBill ?: onOpenBills) {
          Text(stringResource(R.string.bills_add))
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpendingDelta(
  delta: Long?,
  previous: Long?,
  currency: Currency,
) {
  LayoutFlowRow(
    modifier = Modifier.padding(horizontal = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    if (delta != null && previous != null) {
      if (delta == 0L) {
        Text(
          text = stringResource(R.string.no_change),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        val up = delta > 0
        Text(
          text =
            if (up) stringResource(R.string.delta_up) else stringResource(R.string.delta_down),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AmountText(
          amountMinorUnits = kotlin.math.abs(delta),
          currency = currency,
          style = MaterialTheme.typography.bodySmall,
        )
        Text(
          text = stringResource(R.string.vs_previous),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      Text(
        text = stringResource(R.string.no_comparison),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun FlowRowOfTotals(income: Long, out: Long, currency: Currency) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(24.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    TotalChip(stringResource(R.string.in_label), income, currency)
    TotalChip(stringResource(R.string.out_label), out, currency)
  }
}

@Composable
private fun TotalChip(label: String, amount: Long, currency: Currency) {
  Column {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    AmountText(amount, currency, style = MaterialTheme.typography.moneySmall)
  }
}

@Composable
private fun AccountSummaryCard(report: AccountReport, onClick: () -> Unit) {
  val account = report.account
  val largeText = LocalDensity.current.fontScale >= 1.5f
  Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
    if (largeText) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          AccountBadge(account)
          Spacer(Modifier.width(12.dp))
          Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = account.name,
              style = MaterialTheme.typography.titleMedium,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${typeLabel(account.type)} · ${account.currency.code}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
          if (report.trend.size > 1) {
            Sparkline(
              points = report.trend,
              summary =
                pluralStringResource(
                  R.plurals.sparkline_points_summary,
                  report.trend.size,
                  account.name,
                  report.trend.size,
                ),
              modifier = Modifier.weight(1f).height(28.dp),
            )
          } else {
            Spacer(Modifier.weight(1f))
          }
          Spacer(Modifier.width(8.dp))
          AccountAmount(report)
        }
      }
    } else {
      Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        AccountBadge(account)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = account.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${typeLabel(account.type)} · ${account.currency.code}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (report.trend.size > 1) {
            Sparkline(
              points = report.trend,
              summary =
                pluralStringResource(
                  R.plurals.sparkline_points_summary,
                  report.trend.size,
                  account.name,
                  report.trend.size,
                ),
              modifier = Modifier.fillMaxWidth().height(28.dp),
            )
          }
        }
        Spacer(Modifier.width(12.dp))
        AccountAmount(report)
      }
    }
  }
}

@Composable
private fun AccountBadge(account: Account) {
  Box(
    modifier =
      Modifier.size(40.dp)
        .clip(CircleShape)
        .background(LocalChiuColors.current.infoDisc),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = ChiuIcons.account(account.type),
      contentDescription = null,
      modifier = Modifier.size(20.dp),
      tint = LocalChiuColors.current.onInfoDisc,
    )
  }
}

@Composable
private fun AccountAmount(report: AccountReport) {
  val account = report.account
  Column(horizontalAlignment = Alignment.End) {
    if (account.type.isLiability) {
      Text(
        text = stringResource(R.string.owed),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      AmountText(
        report.balance.owedMinorUnits,
        account.currency,
        style = MaterialTheme.typography.moneyRow,
      )
    } else {
      AmountText(
        report.balance.netMinorUnits,
        account.currency,
        style = MaterialTheme.typography.moneyRow,
      )
    }
  }
}

@Composable
private fun EmptyDashboard(
  modifier: Modifier,
  onAddAccount: () -> Unit,
) {
  ChiuEmptyState(
    icon = ChiuIcons.accounts,
    title = stringResource(R.string.dashboard_empty_title),
    body = stringResource(R.string.dashboard_empty_body),
    actionLabel = stringResource(R.string.add_account),
    onAction = onAddAccount,
    modifier = modifier.fillMaxSize(),
  )
}

@Composable
private fun typeLabel(type: AccountType): String =
  stringResource(
    when (type) {
      AccountType.BANK -> R.string.type_bank
      AccountType.CASH -> R.string.type_cash
      AccountType.WALLET -> R.string.type_wallet
      AccountType.CREDIT_CARD -> R.string.type_credit_card
      AccountType.LOAN -> R.string.type_loan
    }
  )

private fun Long.toLocalDate(): LocalDate =
  Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@Preview(showBackground = true, heightDp = 1700)
@Preview(
  name = "Dark",
  showBackground = true,
  heightDp = 1700,
  uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
  name = "200% font",
  showBackground = true,
  widthDp = 360,
  heightDp = 1700,
  fontScale = 2f,
)
@Composable
private fun DashboardContentPreview() {
  val currency = Currencies.INR
  val period = ReportPeriod.Month(YearMonth.of(2026, 12))
  val trend =
    listOf(
      TrendPoint(LocalDate.of(2026, 12, 1), 1_20_000),
      TrendPoint(LocalDate.of(2026, 12, 5), 2_80_000),
      TrendPoint(LocalDate.of(2026, 12, 9), 1_60_000),
      TrendPoint(LocalDate.of(2026, 12, 13), 3_40_000),
      TrendPoint(LocalDate.of(2026, 12, 18), 2_10_000),
      TrendPoint(LocalDate.of(2026, 12, 22), 4_10_000),
      TrendPoint(LocalDate.of(2026, 12, 26), 3_60_000),
    )
  val categories =
    listOf(
      CategoryTotal("rent", "Rent", 15_00_000, trend),
      CategoryTotal("food", "Food", 9_50_000, trend),
      CategoryTotal("transport", "Transport", 4_20_000, trend),
      CategoryTotal("shopping", "Shopping", 3_00_000, trend),
    )
  val selected =
    CurrencyReport(
      currency = currency,
      incomeMinorUnits = 50_00_000,
      expenseMinorUnits = 32_00_000,
      spendingMinorUnits = 28_00_000,
      p2pMinorUnits = 4_00_000,
      netMinorUnits = 18_00_000,
      previousSpendingMinorUnits = 25_00_000,
      categories = categories,
      trend = trend,
      topMerchants =
        listOf(MerchantTotal("Cafe Coffee Day", 2_40_000), MerchantTotal("BigBasket", 1_80_000)),
    )
  val bank =
    Account(
      id = "bank",
      name = "HDFC Savings",
      type = AccountType.BANK,
      currency = currency,
      openingBalanceMinorUnits = 0,
    )
  val card =
    Account(
      id = "card",
      name = "HDFC Card",
      type = AccountType.CREDIT_CARD,
      currency = currency,
      openingBalanceMinorUnits = 0,
      creditLimitMinorUnits = 20_00_000,
    )
  val report =
    DashboardReport(
      period = period,
      currencies = listOf(selected),
      accounts =
        listOf(
          AccountReport(bank, AccountBalance(1_20_00_000, 0), trend),
          AccountReport(card, AccountBalance(-2_50_000, 2_50_000), trend),
        ),
    )
  val flow =
    FlowReport(
      currency = currency,
      totalInMinorUnits = 50_00_000,
      totalOutMinorUnits = 24_50_000,
      totalMinorUnits = 50_00_000,
      incomeNodes = listOf(FlowNode("income-salary", "Salary", 50_00_000)),
      expenseNodes =
        listOf(
          FlowNode("expense-rent", "Rent", 15_00_000),
          FlowNode("expense-food", "Food", 9_50_000),
          FlowNode("saved", "Saved", 25_50_000),
        ),
      links =
        listOf(
          FlowLink("income-salary", "Salary", "expense-rent", "Rent", 15_00_000),
          FlowLink("income-salary", "Salary", "expense-food", "Food", 9_50_000),
          FlowLink("income-salary", "Salary", "saved", "Saved", 25_50_000),
        ),
      rows =
        listOf(
          FlowRow("Salary", "Rent", 15_00_000),
          FlowRow("Salary", "Food", 9_50_000),
          FlowRow("Salary", "Saved", 25_50_000),
        ),
    )

  ChiuTheme {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
      DashboardContent(
        state =
          DashboardUiState.Content(
            report = report,
            selected = selected,
            flow = flow,
            dues =
              UpcomingDues(
                currency = currency,
                cards =
                  listOf(
                    CardDue(
                      accountId = "card",
                      accountName = "HDFC Card",
                      currency = currency,
                      statementDate = LocalDate.of(2026, 12, 5),
                      dueDate = LocalDate.of(2026, 12, 20),
                      statementAmountMinorUnits = 15_00_000,
                      paidAfterStatementMinorUnits = 0,
                      amountDueMinorUnits = 15_00_000,
                      minimumDueMinorUnits = 75_000,
                      unbilledMinorUnits = 2_00_000,
                      outstandingMinorUnits = 17_00_000,
                      minimumPaid = false,
                      paidInFull = false,
                      isOverdue = false,
                    )
                  ),
                loans =
                  listOf(
                    LoanDue(
                      accountId = "loan",
                      accountName = "Car loan",
                      currency = currency,
                      dueDate = LocalDate.of(2026, 12, 15),
                      amountMinorUnits = 25_00_000,
                      remainingMinorUnits = 9_00_00_000,
                      originalPrincipalMinorUnits = 20_00_00_000,
                      tenureMonths = 60,
                    )
                  ),
              ),
            netWorth =
              com.chiu.finance.domain.report.NetWorthReport(
                asOf = LocalDate.of(2026, 12, 9),
                snapshots =
                  listOf(
                    com.chiu.finance.domain.report.NetWorthSnapshot(
                      currency = currency,
                      assetsMinorUnits = 50_00_000,
                      liabilitiesMinorUnits = 15_00_000,
                    )
                  ),
                history = mapOf(currency.code to selected.trend),
              ),
          ),
        range = DashboardRange.MONTH,
        modifier = Modifier,
        onRangeChange = {},
        onPrevious = {},
        onNext = {},
        onOpenSettings = {},
        onCurrencyChange = {},
        onOpenAccounts = {},
        onOpenLedger = {},
        onOpenFlow = {},
        onOpenCompare = {},
        onOpenNetWorth = {},
        onOpenBills = {},
        billsState = BillsUiState.Empty,
        onOpenCalendar = {},
        onAddExpense = {},
        onAddIncome = {},
        onTransfer = {},
        onCategoryClick = {},
      )
    }
  }
}
