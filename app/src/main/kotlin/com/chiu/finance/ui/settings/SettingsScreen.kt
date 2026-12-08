package com.chiu.finance.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.effectiveGrouping
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.ui.theme.ChiuTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  viewModel: SettingsViewModel,
  onOpenCategories: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    modifier = modifier,
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.settings_title)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.Default.ArrowBack,
              contentDescription = stringResource(R.string.back),
            )
          }
        },
      )
    },
  ) { padding ->
    when (val current = state) {
      SettingsUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      SettingsUiState.Error ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          Text(stringResource(R.string.error_load_failed))
        }
      is SettingsUiState.Content ->
        SettingsContent(
          preferences = current.preferences,
          onCurrencyChange = viewModel::setDefaultCurrency,
          onGroupingChange = viewModel::setGroupingOverride,
          onOpenCategories = onOpenCategories,
          modifier = Modifier.padding(padding),
        )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsContent(
  preferences: UserPreferences,
  onCurrencyChange: (Currency) -> Unit,
  onGroupingChange: (Grouping?) -> Unit,
  onOpenCategories: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(24.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = stringResource(R.string.default_currency),
        style = MaterialTheme.typography.titleMedium,
      )
      Text(
        text = stringResource(R.string.default_currency_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Currencies.all.forEach { currency ->
          FilterChip(
            selected = preferences.defaultCurrency == currency,
            onClick = { onCurrencyChange(currency) },
            label = { Text("${currency.code} ${currency.symbol}") },
          )
        }
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = stringResource(R.string.number_grouping),
        style = MaterialTheme.typography.titleMedium,
      )
      Text(
        text = stringResource(R.string.number_grouping_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf<Grouping?>(null, Grouping.INDIAN, Grouping.WESTERN).forEach { option ->
          FilterChip(
            selected = preferences.groupingOverride == option,
            onClick = { onGroupingChange(option) },
            label = {
              Text(
                stringResource(
                  when (option) {
                    null -> R.string.grouping_automatic
                    Grouping.INDIAN -> R.string.grouping_indian
                    Grouping.WESTERN -> R.string.grouping_western
                  }
                )
              )
            },
          )
        }
      }
    }

    OutlinedButton(onClick = onOpenCategories, modifier = Modifier.fillMaxWidth()) {
      Text(stringResource(R.string.categories_title))
    }

    Card(modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = stringResource(R.string.preview),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AmountText(
          amountMinorUnits = 1_23_45_678_90,
          currency = preferences.defaultCurrency,
          showMinorUnits = true,
          grouping =
            effectiveGrouping(preferences.defaultCurrency, preferences.groupingOverride),
          style = MaterialTheme.typography.headlineSmall,
        )
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun SettingsContentPreview() {
  ChiuTheme {
    SettingsContent(
      preferences = UserPreferences(defaultCurrency = Currencies.INR, groupingOverride = null),
      onCurrencyChange = {},
      onGroupingChange = {},
      onOpenCategories = {},
      modifier = Modifier.fillMaxSize(),
    )
  }
}
