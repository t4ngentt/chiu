package com.chiu.finance.ui.compare

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.domain.report.ComparisonCalculator
import com.chiu.finance.domain.report.ComparisonMetric
import com.chiu.finance.domain.report.ComparisonMetricKind
import com.chiu.finance.domain.report.ComparisonMode
import com.chiu.finance.domain.report.ComparisonReport
import com.chiu.finance.domain.report.ComparisonRow
import com.chiu.finance.domain.report.ReportPeriod
import com.chiu.finance.ui.components.ChiuEmptyState
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.components.ChiuFilterChip
import com.chiu.finance.ui.components.ChiuTopAppBar
import com.chiu.finance.ui.components.SectionHeading
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.theme.moneyInline
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompareScreen(
  viewModel: ComparisonViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  onOpenRow: (ComparisonRow, ReportPeriod) -> Unit = { _, _ -> },
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    modifier = modifier,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      ChiuTopAppBar(
        title = { Text(stringResource(R.string.compare_title)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(imageVector = ChiuIcons.back, contentDescription = stringResource(R.string.back))
          }
        },
        actions = { PrivacyToggleButton() },
      )
    },
  ) { padding ->
    when (val state = uiState) {
      ComparisonUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      ComparisonUiState.Error ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          ChiuErrorState(onRetry = viewModel::retry)
        }
      ComparisonUiState.Empty ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          ChiuEmptyState(
            icon = ChiuIcons.plan,
            title = stringResource(R.string.compare_empty_title),
            body = stringResource(R.string.compare_empty_body),
          )
        }
      is ComparisonUiState.Content ->
        CompareContent(
          state = state,
          onModeChange = viewModel::selectMode,
          onPrevious = viewModel::previous,
          onNext = viewModel::next,
          onCurrencyChange = viewModel::selectCurrency,
          onOpenRow = onOpenRow,
          modifier = Modifier.padding(padding),
        )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompareContent(
  state: ComparisonUiState.Content,
  onModeChange: (ComparisonMode) -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onCurrencyChange: (String) -> Unit,
  onOpenRow: (ComparisonRow, ReportPeriod) -> Unit,
  modifier: Modifier = Modifier,
) {
  val report = state.report
  val hidden = LocalPrivacy.current
  val stacked = LocalDensity.current.fontScale >= 1.5f

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ChiuFilterChip(
        selected = report.mode == ComparisonMode.MONTH_OVER_MONTH,
        onClick = { onModeChange(ComparisonMode.MONTH_OVER_MONTH) },
        label = { Text(stringResource(R.string.compare_mode_month_over_month)) },
      )
      ChiuFilterChip(
        selected = report.mode == ComparisonMode.SAME_MONTH_LAST_YEAR,
        onClick = { onModeChange(ComparisonMode.SAME_MONTH_LAST_YEAR) },
        label = { Text(stringResource(R.string.compare_mode_same_month_last_year)) },
      )
      ChiuFilterChip(
        selected = report.mode == ComparisonMode.YEAR_OVER_YEAR,
        onClick = { onModeChange(ComparisonMode.YEAR_OVER_YEAR) },
        label = { Text(stringResource(R.string.compare_mode_year_over_year)) },
      )
      ChiuFilterChip(
        selected = report.mode == ComparisonMode.YEAR_TO_DATE,
        onClick = { onModeChange(ComparisonMode.YEAR_TO_DATE) },
        label = { Text(stringResource(R.string.compare_mode_year_to_date)) },
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onPrevious) {
        Icon(
          imageVector = ChiuIcons.chevronLeft,
          contentDescription = stringResource(R.string.compare_previous_period),
        )
      }
      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = report.ranges.currentLabel,
          style = MaterialTheme.typography.titleMedium,
          textAlign = TextAlign.Center,
        )
        Text(
          text = stringResource(R.string.compare_versus, report.ranges.comparisonLabel),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
      IconButton(onClick = onNext) {
        Icon(
          imageVector = ChiuIcons.chevronRight,
          contentDescription = stringResource(R.string.compare_next_period),
        )
      }
    }

    if (state.availableCurrencies.size > 1) {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        state.availableCurrencies.forEach { currency ->
          ChiuFilterChip(
            selected = currency == report.currency,
            onClick = { onCurrencyChange(currency.code) },
            label = { Text("${currency.code} ${currency.symbol}") },
          )
        }
      }
    }

    if (report.isEmpty) {
      Text(
        text = stringResource(R.string.compare_no_data),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 24.dp),
      )
    } else {
      SectionHeading(stringResource(R.string.compare_summary))
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        report.metrics.forEach { metric ->
          val label =
            stringResource(
              when (metric.kind) {
                ComparisonMetricKind.INCOME -> R.string.income
                ComparisonMetricKind.SPENDING -> R.string.spending
                ComparisonMetricKind.NET -> R.string.compare_net
              }
            )
          ComparisonMetricRow(
            label = label,
            metric = metric,
            currency = report.currency,
            showPercent = metric.kind != ComparisonMetricKind.NET,
            stacked = stacked,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }

      ComparisonSection(
        title = stringResource(R.string.compare_categories),
        rows = report.categories,
        currency = report.currency,
        period = report.ranges.current,
        stacked = stacked,
        onOpenRow = onOpenRow,
      )
      ComparisonSection(
        title = stringResource(R.string.compare_merchants),
        rows = report.merchants,
        currency = report.currency,
        period = report.ranges.current,
        stacked = stacked,
        onOpenRow = onOpenRow,
      )
      ComparisonSection(
        title = stringResource(R.string.compare_tags),
        helper = stringResource(R.string.compare_tags_helper),
        rows = report.tags,
        currency = report.currency,
        period = report.ranges.current,
        stacked = stacked,
        onOpenRow = onOpenRow,
      )
    }

    if (hidden) {
      Text(
        text = stringResource(R.string.amounts_hidden),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ComparisonSection(
  title: String,
  rows: List<ComparisonRow>,
  currency: Currency,
  period: ReportPeriod,
  stacked: Boolean,
  onOpenRow: (ComparisonRow, ReportPeriod) -> Unit,
  helper: String? = null,
) {
  SectionHeading(title)
  if (helper != null) {
    Text(
      text = helper,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
  if (rows.isEmpty()) {
    Text(
      text = stringResource(R.string.compare_no_spending),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(vertical = 8.dp),
    )
    return
  }
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    rows.forEach { row ->
      val clickModifier =
        if (row.isDrillable) {
          Modifier.clickable { onOpenRow(row, period) }
        } else {
          Modifier
        }
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .then(clickModifier)
            .heightIn(min = 48.dp)
            .testTag("compare-row-${row.key}")
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(text = row.label, style = MaterialTheme.typography.titleSmall)
        ComparisonValues(
          current = row.currentMinorUnits,
          comparison = row.comparisonMinorUnits,
          currency = currency,
          stacked = stacked,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }
    }
  }
}

@Composable
private fun ComparisonMetricRow(
  label: String,
  metric: ComparisonMetric,
  currency: Currency,
  showPercent: Boolean,
  stacked: Boolean,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .testTag("compare-metric-${metric.kind.name.lowercase()}")
        .semantics(mergeDescendants = true) {}
        .padding(vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(text = label, style = MaterialTheme.typography.titleSmall)
    ComparisonValues(
      current = metric.currentMinorUnits,
      comparison = metric.comparisonMinorUnits,
      currency = currency,
      stacked = stacked,
      showPercent = showPercent,
    )
  }
}

@Composable
private fun ComparisonValues(
  current: Long,
  comparison: Long,
  currency: Currency,
  stacked: Boolean,
  showPercent: Boolean = true,
) {
  val hidden = LocalPrivacy.current
  val delta = current - comparison
  val percent =
    if (showPercent) comparisonPercentLabel(current, comparison, hidden) else null
  val currentContent: @Composable () -> Unit = {
    AmountText(amountMinorUnits = current, currency = currency, style = MaterialTheme.typography.moneyInline)
  }
  val comparisonContent: @Composable () -> Unit = {
    AmountText(amountMinorUnits = comparison, currency = currency, style = MaterialTheme.typography.moneyInline)
  }
  val changeContent: @Composable () -> Unit = {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      SignedComparisonAmount(deltaMinorUnits = delta, currency = currency)
      percent?.let { value ->
        Text(
          text = value,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }

  if (stacked) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      StackedValue(stringResource(R.string.compare_current), currentContent)
      StackedValue(stringResource(R.string.compare_comparison), comparisonContent)
      StackedValue(stringResource(R.string.compare_change), changeContent)
    }
  } else {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ComparisonCell(
        label = stringResource(R.string.compare_current),
        modifier = Modifier.weight(1f),
        content = currentContent,
      )
      ComparisonCell(
        label = stringResource(R.string.compare_comparison),
        modifier = Modifier.weight(1f),
        content = comparisonContent,
      )
      ComparisonCell(
        label = stringResource(R.string.compare_change),
        modifier = Modifier.weight(1f),
        content = changeContent,
      )
    }
  }
}

@Composable
private fun ComparisonCell(
  label: String,
  modifier: Modifier,
  content: @Composable () -> Unit,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    content()
  }
}

@Composable
private fun StackedValue(label: String, content: @Composable () -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.width(84.dp),
    )
    Spacer(Modifier.width(8.dp))
    content()
  }
}

@Composable
private fun SignedComparisonAmount(deltaMinorUnits: Long, currency: Currency) {
  val hidden = LocalPrivacy.current
  Row(verticalAlignment = Alignment.CenterVertically) {
    if (!hidden && deltaMinorUnits != 0L) {
      Text(
        text = if (deltaMinorUnits > 0) "+" else "−",
        style = MaterialTheme.typography.moneyInline,
      )
    }
    AmountText(
      amountMinorUnits = abs(deltaMinorUnits),
      currency = currency,
      style = MaterialTheme.typography.moneyInline,
    )
  }
}

@Composable
fun comparisonPercentLabel(
  currentMinorUnits: Long,
  comparisonMinorUnits: Long,
  hidden: Boolean,
): String? {
  if (hidden) return null
  if (comparisonMinorUnits == 0L) {
    return if (currentMinorUnits > 0L) stringResource(R.string.compare_new) else null
  }
  val tenths = ComparisonCalculator.percentChangeTenths(currentMinorUnits, comparisonMinorUnits) ?: return null
  val sign = if (tenths > 0) "+" else if (tenths < 0) "−" else ""
  val absolute = abs(tenths)
  val whole = absolute / 10
  val fraction = absolute % 10
  return if (fraction == 0) "$sign$whole%" else "$sign$whole.$fraction%"
}
