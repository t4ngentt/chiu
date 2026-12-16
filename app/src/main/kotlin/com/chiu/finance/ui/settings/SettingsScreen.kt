package com.chiu.finance.ui.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.app.KeyguardManager
import android.os.Build

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import com.chiu.finance.ui.security.ChiuAlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.chiu.finance.R
import com.chiu.finance.core.logging.CrashLogger
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.core.ui.effectiveGrouping
import com.chiu.finance.domain.preferences.LockTimeout
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.components.SectionHeading
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.widget.WidgetRefresh
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  viewModel: SettingsViewModel,
  onOpenCategories: () -> Unit,
  onOpenTags: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  onSensitiveAction: (() -> Unit) -> Unit = { action -> action() },
  onBiometricAuth: (() -> Unit) -> Unit = { action -> action() },
  onOpenBills: () -> Unit = {},
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val dataResetState by viewModel.dataResetState.collectAsStateWithLifecycle()
  val exportState by viewModel.exportState.collectAsStateWithLifecycle()
  var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
  var biometricUnavailable by rememberSaveable { mutableStateOf(false) }
  var notificationsDenied by rememberSaveable { mutableStateOf(false) }
  var exportFileName by rememberSaveable { mutableStateOf<String?>(null) }
  var exportLocation by rememberSaveable { mutableStateOf<String?>(null) }
  val context = LocalContext.current
  var crashLog by remember { mutableStateOf<String?>(null) }
  LaunchedEffect(context) {
    crashLog = withContext(Dispatchers.IO) { CrashLogger.read(context) }
  }
  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) viewModel.setNotificationsEnabled(true) else notificationsDenied = true
    }
  val exportLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) {
      uri ->
      if (uri != null) {
        exportLocation =
          uri.lastPathSegment?.substringAfterLast(':')?.takeIf { it.isNotBlank() }
            ?: exportFileName
        viewModel.export(uri.toString())
      }
    }
  val widgetUseTheme = (state as? SettingsUiState.Content)?.preferences?.widgetUseThemeColors
  val themeMode = (state as? SettingsUiState.Content)?.preferences?.themeMode
  var lastWidgetKey by remember { mutableStateOf<Pair<Boolean?, ThemeMode?>?>(null) }
  LaunchedEffect(widgetUseTheme, themeMode) {
    val key = widgetUseTheme to themeMode
    val previous = lastWidgetKey
    lastWidgetKey = key
    if (previous != null && previous != key && widgetUseTheme != null) {
      WidgetRefresh.refresh(context)
    }
  }
  DisposableEffect(viewModel) {
    onDispose { viewModel.resetExportState() }
  }

  Scaffold(
    modifier = modifier,
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.settings_title)) },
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
      SettingsUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      SettingsUiState.Error ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          ChiuErrorState(onRetry = viewModel::retry)
        }
      is SettingsUiState.Content ->
        SettingsContent(
          preferences = current.preferences,
          onCurrencyChange = viewModel::setDefaultCurrency,
          onGroupingChange = viewModel::setGroupingOverride,
          onThemeChange = viewModel::setThemeMode,
          onWidgetThemeChange = viewModel::setWidgetUseThemeColors,
          onOpenCategories = onOpenCategories,
          onOpenTags = onOpenTags,
          onOpenBills = onOpenBills,
          onDeleteAll = { showDeleteDialog = true },
          onBiometricChange = { enabled ->
            if (hasDeviceCredential(context)) {
              onBiometricAuth { viewModel.setBiometricLock(enabled) }
            } else if (enabled) {
              biometricUnavailable = true
            } else {
              // There is no credential left to confirm; refusing to disable would strand
              // the user behind a lock screen they cannot pass.
              viewModel.setBiometricLock(false)
            }
          },
          onScreenProtectionChange = viewModel::setScreenProtection,
          onHideInRecentsChange = viewModel::setHideInRecents,
          onLockTimeoutChange = viewModel::setLockTimeout,
          onRequireAuthChange = viewModel::setRequireAuthForSensitiveActions,
          onNotificationsChange = { enabled ->
            if (!enabled) {
              viewModel.setNotificationsEnabled(false)
            } else if (
              Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                  context,
                  Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
            ) {
              viewModel.setNotificationsEnabled(true)
            } else {
              notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
          },
          onExportCsv = {
            onSensitiveAction {
              val name = "chiu-export-${LocalDate.now()}.zip"
              exportFileName = name
              exportLocation = null
              exportLauncher.launch(name)
            }
          },
          crashLog = crashLog,
          onShareCrashLog = { crashLog?.let { shareText(context, it) } },
          exportState = exportState,
          exportFileName = exportFileName,
          exportLocation = exportLocation,
          dataResetState = dataResetState,
          modifier = Modifier.padding(padding),
        )
    }
  }

  if (showDeleteDialog) {
    ChiuAlertDialog(
      onDismissRequest = { if (dataResetState != DataResetState.Deleting) showDeleteDialog = false },
      title = { Text(stringResource(R.string.delete_all_dialog_title)) },
      text = { Text(stringResource(R.string.delete_all_dialog_body)) },
      confirmButton = {
        TextButton(
          onClick = {
            showDeleteDialog = false
            onSensitiveAction { viewModel.deleteAllData() }
          },
          enabled = dataResetState != DataResetState.Deleting,
          modifier = Modifier.testTag("confirm-delete-all"),
        ) {
          Text(
            text = stringResource(R.string.delete_everything),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showDeleteDialog = false },
          enabled = dataResetState != DataResetState.Deleting,
        ) {
          Text(stringResource(R.string.cancel))
        }
      },
    )
  }

  if (biometricUnavailable) {
    ChiuAlertDialog(
      onDismissRequest = { biometricUnavailable = false },
      title = { Text(stringResource(R.string.biometric_unavailable_title)) },
      text = { Text(stringResource(R.string.biometric_unavailable_body)) },
      confirmButton = {
        TextButton(onClick = { biometricUnavailable = false }) {
          Text(stringResource(R.string.confirm))
        }
      },
    )
  }

  if (notificationsDenied) {
    ChiuAlertDialog(
      onDismissRequest = { notificationsDenied = false },
      title = { Text(stringResource(R.string.notifications_denied_title)) },
      text = { Text(stringResource(R.string.notifications_denied_body)) },
      confirmButton = {
        TextButton(onClick = { notificationsDenied = false }) {
          Text(stringResource(R.string.confirm))
        }
      },
    )
  }
}

@Composable
private fun SettingsContent(
  preferences: UserPreferences,
  onCurrencyChange: (Currency) -> Unit,
  onGroupingChange: (Grouping?) -> Unit,
  onThemeChange: (ThemeMode) -> Unit,
  onWidgetThemeChange: (Boolean) -> Unit,
  onOpenCategories: () -> Unit,
  onOpenTags: () -> Unit,
  onOpenBills: () -> Unit,
  onDeleteAll: () -> Unit,
  onBiometricChange: (Boolean) -> Unit,
  onScreenProtectionChange: (Boolean) -> Unit,
  onHideInRecentsChange: (Boolean) -> Unit,
  onLockTimeoutChange: (LockTimeout) -> Unit,
  onRequireAuthChange: (Boolean) -> Unit,
  onNotificationsChange: (Boolean) -> Unit,
  onExportCsv: () -> Unit,
  crashLog: String?,
  onShareCrashLog: () -> Unit,
  exportState: ExportState,
  exportFileName: String?,
  exportLocation: String? = null,
  dataResetState: DataResetState,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(28.dp),
  ) {
    SettingsSection(
      title = stringResource(R.string.manage_section),
      hint = stringResource(R.string.manage_section_hint),
    ) {
      Column(modifier = Modifier.testTag("manage-group")) {
        OrganizingCard(
          icon = Icons.Rounded.Category,
          title = stringResource(R.string.categories_title),
          hint = stringResource(R.string.categories_hint),
          onClick = onOpenCategories,
          modifier = Modifier.testTag("categories-card"),
        )
        OrganizingCard(
          icon = Icons.Rounded.Sell,
          title = stringResource(R.string.tags_title),
          hint = stringResource(R.string.tags_hint),
          onClick = onOpenTags,
          modifier = Modifier.testTag("tags-card"),
        )
        OrganizingCard(
          icon = Icons.Rounded.EventRepeat,
          title = stringResource(R.string.bills_title),
          hint = stringResource(R.string.bills_settings_hint),
          onClick = onOpenBills,
          modifier = Modifier.testTag("bills-card"),
        )
      }
    }

    SettingsSection(
      title = stringResource(R.string.appearance),
      hint = stringResource(R.string.appearance_hint),
    ) {
      SettingsGroup {
        Column {
          ThemeMode.entries.forEachIndexed { index, mode ->
            ChoiceRow(
              title = themeTitle(mode),
              subtitle = themeSubtitle(mode),
              selected = (preferences.themeMode ?: ThemeMode.SYSTEM) == mode,
              onClick = { onThemeChange(mode) },
            )
            if (index < ThemeMode.entries.lastIndex) {
              HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
              )
            }
          }
        }
      }
    }

    SettingsSection(
      title = stringResource(R.string.security_section),
      hint = stringResource(R.string.security_section_hint),
    ) {
      SettingsGroup {
        Column {
          ToggleRow(
            title = stringResource(R.string.biometric_lock),
            hint = stringResource(R.string.biometric_lock_hint),
            checked = preferences.biometricLock,
            onCheckedChange = onBiometricChange,
            modifier = Modifier.testTag("biometric-lock"),
          )
          HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
          )
          ToggleRow(
            title = stringResource(R.string.screen_protection),
            hint = stringResource(R.string.screen_protection_hint),
            checked = preferences.screenProtection,
            onCheckedChange = onScreenProtectionChange,
            modifier = Modifier.testTag("screen-protection"),
          )
          HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
          )
          ToggleRow(
            title = stringResource(R.string.hide_in_recents),
            hint = stringResource(R.string.hide_in_recents_hint),
            checked = preferences.hideInRecents,
            onCheckedChange = onHideInRecentsChange,
            modifier = Modifier.testTag("hide-in-recents"),
          )
          if (preferences.biometricLock) {
            HorizontalDivider(
              modifier = Modifier.padding(horizontal = 16.dp),
              color = MaterialTheme.colorScheme.outlineVariant,
            )
            ToggleRow(
              title = stringResource(R.string.require_auth_sensitive),
              hint = stringResource(R.string.require_auth_sensitive_hint),
              checked = preferences.requireAuthForSensitiveActions,
              onCheckedChange = onRequireAuthChange,
              modifier = Modifier.testTag("sensitive-auth"),
            )
            HorizontalDivider(
              modifier = Modifier.padding(horizontal = 16.dp),
              color = MaterialTheme.colorScheme.outlineVariant,
            )
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
              Text(
                text = stringResource(R.string.lock_after),
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = stringResource(R.string.lock_after_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            LockTimeout.entries.forEachIndexed { index, timeout ->
              ChoiceRow(
                title = lockTimeoutTitle(timeout),
                selected = preferences.lockTimeout == timeout,
                onClick = { onLockTimeoutChange(timeout) },
              )
              if (index < LockTimeout.entries.lastIndex) {
                HorizontalDivider(
                  modifier = Modifier.padding(horizontal = 16.dp),
                  color = MaterialTheme.colorScheme.outlineVariant,
                )
              }
            }
          }
        }
      }
    }

    SettingsSection(
      title = stringResource(R.string.data_section),
      hint = stringResource(R.string.data_section_hint),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(modifier = Modifier.fillMaxWidth().testTag("local-only-card")) {
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = stringResource(R.string.local_only_title),
              style = MaterialTheme.typography.titleSmall,
            )
            Text(
              text = stringResource(R.string.local_only_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = lastExportLabel(preferences.lastBackupAtEpochMillis),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        if (crashLog != null) {
          Card(
            onClick = onShareCrashLog,
            modifier = Modifier.testTag("share-crash-log"),
          ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = stringResource(R.string.crash_log),
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = stringResource(R.string.crash_log_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        Card(
          onClick = onExportCsv,
          enabled = exportState != ExportState.Exporting,
          modifier = Modifier.testTag("export-csv"),
        ) {
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text =
                  when (exportState) {
                    ExportState.Exporting -> stringResource(R.string.exporting)
                    ExportState.Done ->
                      (exportLocation ?: exportFileName)?.let {
                        stringResource(R.string.export_saved_to, it)
                      } ?: stringResource(R.string.export_done)
                    ExportState.Error -> stringResource(R.string.export_failed)
                    ExportState.Idle -> stringResource(R.string.export_csv)
                  },
                style = MaterialTheme.typography.titleSmall,
              )
              if (exportState == ExportState.Exporting) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                )
              }
            }
            Text(
              text = stringResource(R.string.export_csv_hint),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Card(
          onClick = onDeleteAll,
          enabled = dataResetState != DataResetState.Deleting,
          modifier = Modifier.testTag("delete-all-data"),
          colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        ) {
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text =
                  if (dataResetState == DataResetState.Deleting) {
                    stringResource(R.string.deleting)
                  } else {
                    stringResource(R.string.delete_all_data)
                  },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
              )
              if (dataResetState == DataResetState.Deleting) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
              }
            }
            Text(
              text = stringResource(R.string.delete_all_data_hint),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }
        if (dataResetState == DataResetState.Error) {
          Text(
            text = stringResource(R.string.delete_failed),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    }

    SettingsSection(
      title = stringResource(R.string.default_currency),
      hint = stringResource(R.string.default_currency_hint),
    ) {
      SettingsGroup {
        Column {
          Currencies.all.forEachIndexed { index, currency ->
            ChoiceRow(
              title = currencyName(currency),
              subtitle = "${currency.code} · ${currency.symbol}",
              selected = preferences.defaultCurrency == currency,
              onClick = { onCurrencyChange(currency) },
            )
            if (index < Currencies.all.lastIndex) {
              HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
              )
            }
          }
        }
      }
    }

    SettingsSection(
      title = stringResource(R.string.number_grouping),
      hint = stringResource(R.string.number_grouping_hint),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsGroup {
          Column {
            listOf<Grouping?>(null, Grouping.INDIAN, Grouping.WESTERN).forEachIndexed {
              index,
              option ->
              ChoiceRow(
                title = groupingTitle(option),
                subtitle = groupingSubtitle(option),
                selected = preferences.groupingOverride == option,
                onClick = { onGroupingChange(option) },
              )
              if (index < 2) {
                HorizontalDivider(
                  modifier = Modifier.padding(horizontal = 16.dp),
                  color = MaterialTheme.colorScheme.outlineVariant,
                )
              }
            }
          }
        }
        Card(modifier = Modifier.fillMaxWidth().testTag("grouping-preview")) {
          Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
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
              style = MaterialTheme.typography.displaySmall,
            )
          }
        }
      }
    }

    SettingsSection(
      title = stringResource(R.string.widget_section),
      hint = stringResource(R.string.widget_section_hint),
    ) {
      SettingsGroup {
        ToggleRow(
          title = stringResource(R.string.widget_theme_toggle),
          hint = stringResource(R.string.widget_theme_hint),
          checked = preferences.widgetUseThemeColors,
          onCheckedChange = onWidgetThemeChange,
          modifier = Modifier.testTag("widget-theme"),
        )
      }
    }

    SettingsSection(
      title = stringResource(R.string.reminders_section),
      hint = stringResource(R.string.reminders_hint),
    ) {
      SettingsGroup {
        ToggleRow(
          title = stringResource(R.string.reminders_toggle),
          hint = stringResource(R.string.reminders_toggle_hint),
          checked = preferences.notificationsEnabled,
          onCheckedChange = onNotificationsChange,
          modifier = Modifier.testTag("notifications"),
        )
      }
    }
  }
}

@Composable
private fun lastExportLabel(epochMillis: Long?): String =
  if (epochMillis == null) {
    stringResource(R.string.last_export_never)
  } else {
    val formatter =
      DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withZone(ZoneId.systemDefault())
    stringResource(R.string.last_export_at, formatter.format(Instant.ofEpochMilli(epochMillis)))
  }

@Composable
private fun OrganizingCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  hint: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
    )
    Spacer(Modifier.width(16.dp))
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(title, style = MaterialTheme.typography.titleSmall)
      Text(
        hint,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Icon(
      imageVector = Icons.Rounded.ChevronRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

/** Secondary settings groups sit directly on paper with a single closing hairline. */
@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
  Column(modifier = Modifier.fillMaxWidth()) { content() }
  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun SettingsSection(title: String, hint: String, content: @Composable () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      SectionHeading(title)
      Text(
        text = hint,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    content()
  }
}

@Composable
private fun ChoiceRow(
  title: String,
  subtitle: String? = null,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RadioButton(selected = selected, onClick = null)
    Spacer(Modifier.width(12.dp))
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(text = title, style = MaterialTheme.typography.titleSmall)
      if (subtitle != null) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun ToggleRow(
  title: String,
  hint: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
        .then(modifier)
        .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(text = title, style = MaterialTheme.typography.titleSmall)
      Text(
        text = hint,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = null,
    )
  }
}

@Composable
private fun lockTimeoutTitle(timeout: LockTimeout): String =
  stringResource(
    when (timeout) {
      LockTimeout.IMMEDIATE -> R.string.lock_immediate
      LockTimeout.FIFTEEN_SECONDS -> R.string.lock_15_seconds
      LockTimeout.THIRTY_SECONDS -> R.string.lock_30_seconds
      LockTimeout.ONE_MINUTE -> R.string.lock_1_minute
      LockTimeout.FIVE_MINUTES -> R.string.lock_5_minutes
    }
  )

@Composable
private fun currencyName(currency: Currency): String =
  stringResource(
    if (currency.code == "INR") R.string.currency_inr_name else R.string.currency_usd_name
  )

@Composable
private fun groupingTitle(grouping: Grouping?): String =
  stringResource(
    when (grouping) {
      null -> R.string.grouping_automatic
      Grouping.INDIAN -> R.string.grouping_indian
      Grouping.WESTERN -> R.string.grouping_western
    }
  )

@Composable
private fun groupingSubtitle(grouping: Grouping?): String =
  stringResource(
    when (grouping) {
      null -> R.string.grouping_auto_hint
      Grouping.INDIAN -> R.string.grouping_indian_sample
      Grouping.WESTERN -> R.string.grouping_western_sample
    }
  )

@Composable
private fun themeTitle(mode: ThemeMode): String =
  stringResource(
    when (mode) {
      ThemeMode.LIGHT -> R.string.theme_light
      ThemeMode.SYSTEM -> R.string.theme_system
      ThemeMode.DARK -> R.string.theme_dark
    }
  )

@Composable
private fun themeSubtitle(mode: ThemeMode): String =
  stringResource(
    when (mode) {
      ThemeMode.LIGHT -> R.string.theme_light_hint
      ThemeMode.SYSTEM -> R.string.theme_system_hint
      ThemeMode.DARK -> R.string.theme_dark_hint
    }
  )

private fun hasDeviceCredential(context: android.content.Context): Boolean =
  context.getSystemService(KeyguardManager::class.java)?.isDeviceSecure == true

private fun shareText(context: android.content.Context, text: String) {
  val intent =
    Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
  context.startActivity(Intent.createChooser(intent, null))
}

@Preview(showBackground = true)
@Preview(
  name = "Dark",
  showBackground = true,
  uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
  name = "200% font",
  showBackground = true,
  widthDp = 360,
  heightDp = 1600,
  fontScale = 2f,
)
@Composable
private fun SettingsContentPreview() {
  ChiuTheme {
    CompositionLocalProvider(LocalPrivacy provides false) {
      Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        SettingsContent(
          preferences =
            UserPreferences(
              defaultCurrency = Currencies.INR,
              groupingOverride = null,
              themeMode = ThemeMode.SYSTEM,
            ),
          onCurrencyChange = {},
          onGroupingChange = {},
          onThemeChange = {},
          onWidgetThemeChange = {},
          onOpenCategories = {},
          onOpenTags = {},
          onOpenBills = {},
          onDeleteAll = {},
          onBiometricChange = {},
          onScreenProtectionChange = {},
          onHideInRecentsChange = {},
          onLockTimeoutChange = {},
          onRequireAuthChange = {},
          onNotificationsChange = {},
          onExportCsv = {},
          crashLog = null,
          onShareCrashLog = {},
          exportState = ExportState.Idle,
          exportFileName = null,
          dataResetState = DataResetState.Idle,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
  }
}
