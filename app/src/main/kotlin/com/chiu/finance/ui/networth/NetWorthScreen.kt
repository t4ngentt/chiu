package com.chiu.finance.ui.networth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.domain.report.NetWorthReport
import com.chiu.finance.domain.report.NetWorthSnapshot
import com.chiu.finance.ui.charts.ChartCard
import com.chiu.finance.ui.charts.TrendChart
import com.chiu.finance.ui.components.ChiuEmptyState
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.dashboard.DashboardUiState
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.icons.ChiuIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetWorthScreen(
  viewModel: DashboardViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    modifier = modifier,
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.net_worth)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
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

  var currencyCode by remember(report) {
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
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    if (report.snapshots.size > 1) {
      item(key = "currencies") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          report.snapshots.forEach { option ->
            FilterChip(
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
        takeaway =
          if (hidden) stringResource(R.string.amounts_hidden)
          else stringResource(R.string.net_worth_hint),
      ) {
        TrendChart(
          points = history,
          summary = stringResource(R.string.net_worth_trend),
          startAtZero = false,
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
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(accountReport.account.name, style = MaterialTheme.typography.titleSmall)
          Text(
            text = accountReport.account.type.name.lowercase().replace('_', ' '),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        AmountText(
          amountMinorUnits =
            if (accountReport.account.type.isLiability) accountReport.balance.owedMinorUnits
            else accountReport.balance.netMinorUnits,
          currency = snapshot.currency,
          style = MaterialTheme.typography.titleSmall,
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
      style = MaterialTheme.typography.titleMedium,
    )
  }
}
