package com.chiu.finance.ui.networth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import com.chiu.finance.ui.components.ChiuFilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.chiu.finance.ui.components.ChiuTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.core.ui.effectiveGrouping
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.report.NetWorthReport
import com.chiu.finance.domain.report.NetWorthSnapshot
import com.chiu.finance.ui.charts.ChartCard
import com.chiu.finance.ui.charts.TrendChart
import com.chiu.finance.ui.charts.TrendDataDisclosure
import com.chiu.finance.ui.components.ChiuEmptyState
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.dashboard.DashboardUiState
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.theme.moneyRow
import com.chiu.finance.ui.theme.moneySmall
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetWorthScreen(
  viewModel: DashboardViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  onOpenLedger: (String) -> Unit = {},
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    modifier = modifier,
    topBar = {
      ChiuTopAppBar(
        title = { Text(stringResource(R.string.net_worth)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = ChiuIcons.back,
              contentDescription = stringResource(R.string.back),
            )
          }
        },
        actions = { PrivacyToggleButton() },
      )
    },
  ) { padding ->
    when (val current = state) {
      DashboardUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      DashboardUiState.Error ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          ChiuErrorState(onRetry = viewModel::retry)
        }
      DashboardUiState.Empty ->
        ChiuEmptyState(
          icon = ChiuIcons.accounts,
          title = stringResource(R.string.net_worth_empty_title),
          body = stringResource(R.string.net_worth_empty_body),
          modifier = Modifier.padding(padding).fillMaxSize(),
        )
      is DashboardUiState.Content ->
        NetWorthContent(
          report = current.netWorth,
          accounts = current.report.accounts,
          defaultCurrencyCode = current.selected.currency.code,
          onOpenLedger = onOpenLedger,
          modifier = Modifier.padding(padding),
        )
    }
  }
}

@Composable
private fun NetWorthContent(
  report: NetWorthReport,
  accounts: List<com.chiu.finance.domain.report.AccountReport>,
  defaultCurrencyCode: String,
  modifier: Modifier = Modifier,
  onOpenLedger: (String) -> Unit = {},
) {
  if (report.isEmpty) {
    ChiuEmptyState(
      icon = ChiuIcons.accounts,
      title = stringResource(R.string.net_worth_empty_title),
      body = stringResource(R.string.net_worth_empty_body),
      modifier = modifier.fillMaxSize(),
    )
    return
  }

  val currencyCodes = report.snapshots.map { it.currency.code }
  var currencyCode by rememberSaveable(currencyCodes) {
    mutableStateOf(
      report.snapshots.firstOrNull { it.currency.code == defaultCurrencyCode }?.currency?.code
        ?: report.snapshots.first().currency.code
    )
  }
  val snapshot =
    report.snapshots.firstOrNull { it.currency.code == currencyCode } ?: report.snapshots.first()
  val history = report.history(snapshot.currency)
  val hidden = LocalPrivacy.current

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("net-worth-list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    if (report.snapshots.size > 1) {
      item(key = "currencies") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          report.snapshots.forEach { option ->
            ChiuFilterChip(
              selected = option.currency.code == snapshot.currency.code,
              onClick = { currencyCode = option.currency.code },
              label = { Text("${option.currency.code} ${option.currency.symbol}") },
            )
          }
        }
      }
    }

    item(key = "summary") {
      Card(Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.net_worth),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          AmountText(
            amountMinorUnits = snapshot.netMinorUnits,
            currency = snapshot.currency,
            style = MaterialTheme.typography.displaySmall,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Breakdown(
              label = stringResource(R.string.net_worth_assets),
              amountMinorUnits = snapshot.assetsMinorUnits,
              snapshot = snapshot,
            )
            Breakdown(
              label = stringResource(R.string.net_worth_liabilities),
              amountMinorUnits = snapshot.liabilitiesMinorUnits,
              snapshot = snapshot,
            )
          }
        }
      }
    }

    item(key = "trend") {
      ChartCard(
        title = stringResource(R.string.net_worth_trend),
        takeaway = netWorthTrendSummary(history, snapshot.currency, hidden),
      ) {
        TrendChart(
          points = history,
          summary = stringResource(R.string.net_worth_trend),
          startAtZero = false,
        )
        TrendDataDisclosure(
          points = history,
          currency = snapshot.currency,
        )
      }
    }

    item(key = "breakdown-title") {
      Text(
        text = stringResource(R.string.net_worth_breakdown),
        style = MaterialTheme.typography.titleMedium,
      )
    }

    items(
      accounts.filter { it.account.currency == snapshot.currency && !it.account.archived },
      key = { it.account.id },
    ) { accountReport ->
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onOpenLedger(accountReport.account.id) }
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(accountReport.account.name, style = MaterialTheme.typography.titleMedium)
          Text(
            text = accountTypeLabel(accountReport.account.type),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        AmountText(
          amountMinorUnits =
            if (accountReport.account.type.isLiability) accountReport.balance.owedMinorUnits
            else accountReport.balance.netMinorUnits,
          currency = snapshot.currency,
          style = MaterialTheme.typography.moneyRow,
        )
        Icon(
          imageVector = ChiuIcons.chevronRight,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun Breakdown(
  label: String,
  amountMinorUnits: Long,
  snapshot: NetWorthSnapshot,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    AmountText(
      amountMinorUnits = amountMinorUnits,
      currency = snapshot.currency,
      style = MaterialTheme.typography.moneySmall,
    )
  }
}

@Composable
private fun netWorthTrendSummary(
  history: List<com.chiu.finance.domain.report.TrendPoint>,
  currency: com.chiu.finance.core.money.Currency,
  hidden: Boolean,
): String {
  if (hidden) return stringResource(R.string.amounts_hidden)
  if (history.size < 2) return stringResource(R.string.net_worth_trend_empty)
  val first = history.first()
  val last = history.last()
  val delta = last.amountMinorUnits - first.amountMinorUnits
  val grouping = effectiveGrouping(currency, LocalGrouping.current)
  val amount = MoneyFormatter.format(abs(delta), currency, grouping = grouping)
  val pattern = if (first.date.year == last.date.year) "MMM" else "MMM yyyy"
  val since = first.date.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
  return when {
    delta > 0L -> stringResource(R.string.net_worth_trend_up, amount, since)
    delta < 0L -> stringResource(R.string.net_worth_trend_down, amount, since)
    else -> stringResource(R.string.net_worth_trend_flat, since)
  }
}

@Composable
private fun accountTypeLabel(type: AccountType): String =
  stringResource(
    when (type) {
      AccountType.BANK -> R.string.type_bank
      AccountType.CASH -> R.string.type_cash
      AccountType.WALLET -> R.string.type_wallet
      AccountType.CREDIT_CARD -> R.string.type_credit_card
      AccountType.LOAN -> R.string.type_loan
    }
  )
