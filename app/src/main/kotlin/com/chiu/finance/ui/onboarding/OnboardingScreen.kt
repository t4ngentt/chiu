package com.chiu.finance.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.AmountInput
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.GroupedAmountVisualTransformation
import com.chiu.finance.core.ui.effectiveGrouping
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.motion.ChiuMotion
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.theme.LocalChiuColors

@Composable
fun OnboardingScreen(
  viewModel: OnboardingViewModel,
  modifier: Modifier = Modifier,
  onRequestBiometric: (onSuccess: () -> Unit, onFailure: () -> Unit) -> Unit =
    { success, _ -> success() },
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  when (val current = state) {
    is OnboardingUiState.Show ->
      OnboardingLayout(
        content = current.content,
        onThemeChange = viewModel::selectTheme,
        onCurrencyChange = viewModel::selectCurrency,
        onGroupingChange = viewModel::selectGrouping,
        onNext = viewModel::next,
        onBack = viewModel::back,
        onSkip = viewModel::skip,
        onNameChange = viewModel::onNameChange,
        onTypeChange = viewModel::onTypeChange,
        onOpeningChange = viewModel::onOpeningChange,
        onCreditLimitChange = viewModel::onCreditLimitChange,
        onStatementDayChange = viewModel::onStatementDayChange,
        onDueDayChange = viewModel::onDueDayChange,
        onMinimumPercentChange = viewModel::onMinimumPercentChange,
        onEmiAmountChange = viewModel::onEmiAmountChange,
        onTenureChange = viewModel::onTenureChange,
        onEmiDayChange = viewModel::onEmiDayChange,
        onAddAccount = viewModel::addAccount,
        onSkipAccount = viewModel::skipAccount,
        onFinish = viewModel::finish,
        onBiometricChange = { enabled ->
          if (enabled) {
            onRequestBiometric(
              { viewModel.setBiometricEnabled(true) },
              { viewModel.onBiometricFailed() },
            )
          } else {
            viewModel.setBiometricEnabled(false)
          }
        },
        modifier = modifier,
      )
    OnboardingUiState.Loading, OnboardingUiState.App ->
      Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
      ) {}
  }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun OnboardingLayout(
  content: OnboardingContent,
  onThemeChange: (ThemeMode) -> Unit,
  onCurrencyChange: (Currency) -> Unit,
  onGroupingChange: (Grouping?) -> Unit,
  onNext: () -> Unit,
  onBack: () -> Unit,
  onSkip: () -> Unit,
  onNameChange: (String) -> Unit,
  onTypeChange: (AccountType) -> Unit,
  onOpeningChange: (String) -> Unit,
  onAddAccount: () -> Unit,
  onSkipAccount: () -> Unit,
  onFinish: () -> Unit,
  onBiometricChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  onCreditLimitChange: (String) -> Unit = {},
  onStatementDayChange: (String) -> Unit = {},
  onDueDayChange: (String) -> Unit = {},
  onMinimumPercentChange: (String) -> Unit = {},
  onEmiAmountChange: (String) -> Unit = {},
  onTenureChange: (String) -> Unit = {},
  onEmiDayChange: (String) -> Unit = {},
) {
  BackHandler(enabled = content.step != OnboardingStep.WELCOME && !content.isSaving) {
    onBack()
  }
  val stepTransition = updateTransition(targetState = content.step, label = "onboarding-step")
  val shiftPx = with(LocalDensity.current) { ChiuMotion.shiftScreen.roundToPx() }
  val scrollState = rememberScrollState()
  LaunchedEffect(content.step) { scrollState.scrollTo(0) }
  ChiuTheme(themeMode = content.themeMode) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      Column(modifier = Modifier.fillMaxSize().imePadding()) {
        Column(
          modifier =
            Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState)
        ) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (content.step == OnboardingStep.WELCOME) {
              Spacer(Modifier.size(48.dp))
            } else {
              IconButton(onClick = onBack) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = stringResource(R.string.onboarding_back),
                )
              }
            }
            ProgressDots(content.step)
            Spacer(Modifier.weight(1f))
            if (content.step == OnboardingStep.WELCOME || content.step == OnboardingStep.CURRENCY) {
              TextButton(onClick = onSkip) { Text(stringResource(R.string.onboarding_skip)) }
            } else {
              Spacer(Modifier.size(48.dp))
            }
          }

          stepTransition.AnimatedContent(
            transitionSpec = {
              val forward = targetState.ordinal > initialState.ordinal
              (slideInHorizontally(ChiuMotion.screenIn()) { if (forward) shiftPx else -shiftPx } +
                fadeIn(ChiuMotion.micro())) togetherWith
                (slideOutHorizontally(ChiuMotion.screenOut()) { if (forward) -shiftPx else shiftPx } +
                  fadeOut(ChiuMotion.micro()))
            },
            modifier = Modifier.fillMaxWidth(),
          ) { step ->
            when (step) {
              OnboardingStep.WELCOME -> WelcomeStep(content.themeMode, onThemeChange)
              OnboardingStep.CURRENCY ->
                CurrencyStep(content, onCurrencyChange, onGroupingChange)
              OnboardingStep.ACCOUNT ->
                AccountStep(
                  content = content,
                  onNameChange = onNameChange,
                  onTypeChange = onTypeChange,
                  onOpeningChange = onOpeningChange,
                  onCreditLimitChange = onCreditLimitChange,
                  onStatementDayChange = onStatementDayChange,
                  onDueDayChange = onDueDayChange,
                  onMinimumPercentChange = onMinimumPercentChange,
                  onEmiAmountChange = onEmiAmountChange,
                  onTenureChange = onTenureChange,
                  onEmiDayChange = onEmiDayChange,
                )
              OnboardingStep.READY -> ReadyStep(content, onBiometricChange)
            }
          }
        }
        OnboardingFooter(
          step = content.step,
          isSaving = content.isSaving,
          transitioning =
            stepTransition.isRunning || stepTransition.currentState != content.step,
          onNext = onNext,
          onAddAccount = onAddAccount,
          onSkipAccount = onSkipAccount,
          onFinish = onFinish,
        )
      }
    }
  }
}

@Composable
private fun OnboardingFooter(
  step: OnboardingStep,
  isSaving: Boolean,
  transitioning: Boolean,
  onNext: () -> Unit,
  onAddAccount: () -> Unit,
  onSkipAccount: () -> Unit,
  onFinish: () -> Unit,
) {
  Surface(color = MaterialTheme.colorScheme.background) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .imePadding()
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      when (step) {
        OnboardingStep.WELCOME ->
          Button(
            onClick = onNext,
            enabled = !transitioning,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(stringResource(R.string.onboarding_get_started))
          }
        OnboardingStep.CURRENCY ->
          Button(
            onClick = onNext,
            enabled = !transitioning,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(stringResource(R.string.onboarding_continue))
          }
        OnboardingStep.ACCOUNT -> {
          Button(
            onClick = onAddAccount,
            enabled = !isSaving && !transitioning,
            modifier = Modifier.fillMaxWidth(),
          ) {
            if (isSaving) {
              ButtonSpinner()
            }
            Text(
              stringResource(
                if (isSaving) R.string.saving else R.string.onboarding_add_account
              )
            )
          }
          TextButton(
            onClick = onSkipAccount,
            enabled = !isSaving && !transitioning,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(stringResource(R.string.onboarding_skip_for_now))
          }
        }
        OnboardingStep.READY ->
          Button(
            onClick = onFinish,
            enabled = !isSaving && !transitioning,
            modifier = Modifier.fillMaxWidth(),
          ) {
            if (isSaving) {
              ButtonSpinner()
            }
            Text(
              stringResource(
                if (isSaving) R.string.saving else R.string.onboarding_start_tracking
              )
            )
          }
      }
    }
  }
}

@Composable
private fun ButtonSpinner() {
  CircularProgressIndicator(
    modifier = Modifier.size(18.dp),
    strokeWidth = 2.dp,
    color = MaterialTheme.colorScheme.onPrimary,
  )
  Spacer(Modifier.width(8.dp))
}

@Composable
private fun ProgressDots(step: OnboardingStep) {
  val label =
    stringResource(
      R.string.onboarding_step_progress,
      step.ordinal + 1,
      OnboardingStep.entries.size,
    )
  Row(
    modifier =
      Modifier.padding(horizontal = 12.dp)
        .semantics(mergeDescendants = true) { contentDescription = label },
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    OnboardingStep.entries.forEach { entry ->
      val active = entry == step
      val width by animateDpAsState(
        targetValue = if (active) 20.dp else 6.dp,
        animationSpec = ChiuMotion.inlineIn(),
        label = "onboarding-dot",
      )
      Box(
        modifier =
          Modifier.size(width = width, height = 6.dp)
            .clip(CircleShape)
            .background(
              if (active) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
            )
      )
    }
  }
}

@Composable
private fun WelcomeStep(
  themeMode: ThemeMode,
  onThemeChange: (ThemeMode) -> Unit,
) {
  Column {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(min = 260.dp)
          .background(LocalChiuColors.current.forest),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(32.dp),
      ) {
        Image(
          painter = painterResource(R.drawable.ic_launcher_foreground),
          contentDescription = null,
          colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(LocalChiuColors.current.onHero),
          modifier = Modifier.size(64.dp),
        )
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.titleLarge,
          color = LocalChiuColors.current.onHero,
          textAlign = TextAlign.Center,
        )
        Text(
          text = stringResource(R.string.onboarding_welcome_title),
          style = MaterialTheme.typography.headlineLarge,
          color = LocalChiuColors.current.onHero,
          textAlign = TextAlign.Center,
        )
        Text(
          text = stringResource(R.string.onboarding_welcome_body),
          style = MaterialTheme.typography.bodyMedium,
          color = LocalChiuColors.current.heroMuted,
          textAlign = TextAlign.Center,
        )
      }
    }
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(stringResource(R.string.appearance), style = MaterialTheme.typography.titleMedium)
      val largeText = LocalDensity.current.fontScale >= 1.5f
      if (largeText) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          ThemeMode.entries.forEach { mode ->
            ThemeCard(
              mode = mode,
              selected = themeMode == mode,
              onClick = { onThemeChange(mode) },
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      } else {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ThemeMode.entries.forEach { mode ->
            ThemeCard(
              mode = mode,
              selected = themeMode == mode,
              onClick = { onThemeChange(mode) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ThemeCard(
  mode: ThemeMode,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val label =
    when (mode) {
      ThemeMode.LIGHT -> stringResource(R.string.theme_light)
      ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
      ThemeMode.DARK -> stringResource(R.string.theme_dark)
    }
  Surface(
    modifier =
      modifier
        .selectable(
          selected = selected,
          role = Role.RadioButton,
          onClick = onClick,
        )
        .then(
          if (selected) {
            Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
          } else {
            Modifier.border(
              1.dp,
              MaterialTheme.colorScheme.outlineVariant,
              RoundedCornerShape(16.dp),
            )
          }
        ),
    shape = RoundedCornerShape(16.dp),
    color =
      if (selected) LocalChiuColors.current.sage else MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      if (selected) {
        Icon(
          imageVector = ChiuIcons.check,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
          tint = MaterialTheme.colorScheme.primary,
        )
      } else {
        Spacer(Modifier.height(16.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CurrencyStep(
  content: OnboardingContent,
  onCurrencyChange: (Currency) -> Unit,
  onGroupingChange: (Grouping?) -> Unit,
) {
  Column(
    modifier = Modifier.padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    StepTitle(
      stringResource(R.string.onboarding_currency_title),
      stringResource(R.string.onboarding_currency_body),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Currencies.all.forEach { currency ->
        Surface(
          shape = RoundedCornerShape(16.dp),
          color =
            if (content.currency == currency) LocalChiuColors.current.sage
            else MaterialTheme.colorScheme.surface,
          border =
            androidx.compose.foundation.BorderStroke(
              if (content.currency == currency) 1.5.dp else 1.dp,
              if (content.currency == currency) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier =
            Modifier.fillMaxWidth().selectable(
              selected = content.currency == currency,
              role = Role.RadioButton,
              onClick = { onCurrencyChange(currency) },
            ),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${currency.code} · ${currency.symbol}",
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.weight(1f),
            )
            RadioButton(selected = content.currency == currency, onClick = null)
          }
        }
      }
    }
    Text(stringResource(R.string.onboarding_grouping_title), style = MaterialTheme.typography.titleSmall)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      GroupingChoice(
        label = stringResource(R.string.onboarding_grouping_auto),
        selected = content.grouping == null,
        onClick = { onGroupingChange(null) },
      )
      GroupingChoice(
        label = stringResource(R.string.grouping_indian),
        selected = content.grouping == Grouping.INDIAN,
        onClick = { onGroupingChange(Grouping.INDIAN) },
      )
      GroupingChoice(
        label = stringResource(R.string.grouping_western),
        selected = content.grouping == Grouping.WESTERN,
        onClick = { onGroupingChange(Grouping.WESTERN) },
      )
    }
    Card(modifier = Modifier.fillMaxWidth()) {
      Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.preview),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val grouping = effectiveGrouping(content.currency, content.grouping)
        AmountText(
          amountMinorUnits = 1_00_00_000,
          currency = content.currency,
          grouping = grouping,
          style = MaterialTheme.typography.headlineSmall,
        )
      }
    }
  }
}

@Composable
private fun GroupingChoice(label: String, selected: Boolean, onClick: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color =
      if (selected) LocalChiuColors.current.sage else MaterialTheme.colorScheme.surface,
    border =
      androidx.compose.foundation.BorderStroke(
        if (selected) 1.5.dp else 1.dp,
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier =
      Modifier.fillMaxWidth().selectable(
        selected = selected,
        role = Role.RadioButton,
        onClick = onClick,
      ),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
      RadioButton(selected = selected, onClick = null)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountStep(
  content: OnboardingContent,
  onNameChange: (String) -> Unit,
  onTypeChange: (AccountType) -> Unit,
  onOpeningChange: (String) -> Unit,
  onCreditLimitChange: (String) -> Unit,
  onStatementDayChange: (String) -> Unit,
  onDueDayChange: (String) -> Unit,
  onMinimumPercentChange: (String) -> Unit,
  onEmiAmountChange: (String) -> Unit,
  onTenureChange: (String) -> Unit,
  onEmiDayChange: (String) -> Unit,
) {
  val openingGrouping = effectiveGrouping(content.currency, content.grouping)
  val openingVisual =
    remember(openingGrouping) { GroupedAmountVisualTransformation(openingGrouping) }
  Column(
    modifier = Modifier.padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    StepTitle(
      stringResource(R.string.onboarding_account_title),
      stringResource(R.string.onboarding_account_body),
    )
    OutlinedTextField(
      value = content.name,
      onValueChange = onNameChange,
      label = { Text(stringResource(R.string.account_name)) },
      isError = content.error == OnboardingError.NameRequired,
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      AccountType.entries.forEach { type ->
        val selected = content.type == type
        Surface(
          shape = RoundedCornerShape(12.dp),
          color =
            if (selected) LocalChiuColors.current.sage else MaterialTheme.colorScheme.surface,
          border =
            androidx.compose.foundation.BorderStroke(
              if (selected) 1.5.dp else 1.dp,
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier =
            Modifier.fillMaxWidth().selectable(
              selected = selected,
              role = Role.RadioButton,
              onClick = { onTypeChange(type) },
            ),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = typeLabel(type),
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.weight(1f),
            )
            RadioButton(selected = selected, onClick = null)
          }
        }
      }
    }
    OutlinedTextField(
      value = content.openingInput,
      onValueChange = {
        onOpeningChange(AmountInput.sanitize(it, content.currency.minorUnits))
      },
      label = { Text(stringResource(R.string.onboarding_opening_balance)) },
      prefix = { Text(content.currency.symbol) },
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
      visualTransformation = openingVisual,
      isError = content.error == OnboardingError.InvalidOpening,
      modifier = Modifier.fillMaxWidth(),
    )
    if (content.type == AccountType.CREDIT_CARD) {
      Text(
        stringResource(R.string.billing_cycle),
        style = MaterialTheme.typography.labelLarge,
      )
      OutlinedTextField(
        value = content.creditLimitInput,
        onValueChange = {
          onCreditLimitChange(AmountInput.sanitize(it, content.currency.minorUnits))
        },
        label = { Text(stringResource(R.string.credit_limit)) },
        prefix = { Text(content.currency.symbol) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        visualTransformation = openingVisual,
        isError = content.error == OnboardingError.InvalidDetails,
        modifier = Modifier.fillMaxWidth(),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = content.statementDayInput,
          onValueChange = onStatementDayChange,
          label = { Text(stringResource(R.string.statement_day)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          isError = content.error == OnboardingError.InvalidDetails,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = content.dueDayInput,
          onValueChange = onDueDayChange,
          label = { Text(stringResource(R.string.payment_due_day)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          isError = content.error == OnboardingError.InvalidDetails,
          modifier = Modifier.weight(1f),
        )
      }
      OutlinedTextField(
        value = content.minimumPercentInput,
        onValueChange = onMinimumPercentChange,
        label = { Text(stringResource(R.string.minimum_due_percent)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        isError = content.error == OnboardingError.InvalidDetails,
        modifier = Modifier.fillMaxWidth(),
      )
    }
    if (content.type == AccountType.LOAN) {
      Text(stringResource(R.string.loan_terms), style = MaterialTheme.typography.labelLarge)
      OutlinedTextField(
        value = content.emiAmountInput,
        onValueChange = {
          onEmiAmountChange(AmountInput.sanitize(it, content.currency.minorUnits))
        },
        label = { Text(stringResource(R.string.emi_amount)) },
        prefix = { Text(content.currency.symbol) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        visualTransformation = openingVisual,
        isError = content.error == OnboardingError.InvalidDetails,
        modifier = Modifier.fillMaxWidth(),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = content.tenureInput,
          onValueChange = onTenureChange,
          label = { Text(stringResource(R.string.tenure_months)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          isError = content.error == OnboardingError.InvalidDetails,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = content.emiDayInput,
          onValueChange = onEmiDayChange,
          label = { Text(stringResource(R.string.emi_day)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          isError = content.error == OnboardingError.InvalidDetails,
          modifier = Modifier.weight(1f),
        )
      }
    }
    content.error?.let {
      Text(
        text = onboardingError(it),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
      )
      if (it == OnboardingError.SaveFailed) {
        Text(
          text = stringResource(R.string.onboarding_save_failed_hint),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun ReadyStep(
  content: OnboardingContent,
  onBiometricChange: (Boolean) -> Unit,
) {
  Column(
    modifier = Modifier.padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Box(
      modifier =
        Modifier.size(72.dp)
          .clip(CircleShape)
          .background(LocalChiuColors.current.sage),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = ChiuIcons.check,
        contentDescription = null,
        modifier = Modifier.size(32.dp),
        tint = MaterialTheme.colorScheme.primary,
      )
    }
    Text(stringResource(R.string.onboarding_ready_title), style = MaterialTheme.typography.headlineMedium)
    Text(
      text = stringResource(R.string.onboarding_ready_body),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Card(modifier = Modifier.fillMaxWidth()) {
      Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SummaryRow(
          stringResource(R.string.onboarding_summary_currency),
          "${content.currency.code} · ${content.currency.symbol}",
        )
        SummaryRow(
          stringResource(R.string.onboarding_summary_account),
          content.createdAccountName ?: stringResource(R.string.onboarding_no_account),
        )
      }
    }
    Card(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .toggleable(
              value = content.biometricEnabled,
              role = Role.Switch,
              onValueChange = onBiometricChange,
            )
            .testTag("onboarding-biometric")
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.onboarding_biometric_title),
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text = stringResource(R.string.onboarding_biometric_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = content.biometricEnabled,
          onCheckedChange = null,
        )
      }
    }
    if (content.biometricError) {
      Text(
        text = stringResource(R.string.onboarding_biometric_error),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
      )
    }
    content.error?.let {
      Text(
        text = onboardingError(it),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
      )
    }
  }
}

@Composable
private fun SummaryRow(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.titleSmall)
  }
}

@Composable
private fun StepTitle(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(title, style = MaterialTheme.typography.headlineMedium)
    Text(
      text = body,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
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

@Composable
private fun onboardingError(error: OnboardingError): String =
  stringResource(
    when (error) {
      OnboardingError.NameRequired -> R.string.onboarding_error_name
      OnboardingError.InvalidOpening -> R.string.onboarding_error_opening
      OnboardingError.InvalidDetails -> R.string.onboarding_error_details
      OnboardingError.SaveFailed -> R.string.onboarding_error_save
      OnboardingError.PreferencesFailed -> R.string.onboarding_error_preferences
    }
  )

@Preview(showBackground = true, heightDp = 900)
@Preview(
  name = "200% font",
  showBackground = true,
  widthDp = 360,
  heightDp = 1200,
  fontScale = 2f,
)
@Composable
private fun OnboardingWelcomePreview() {
  OnboardingLayout(
    content = OnboardingContent(step = OnboardingStep.WELCOME),
    onThemeChange = {},
    onCurrencyChange = {},
    onGroupingChange = {},
    onNext = {},
    onBack = {},
    onSkip = {},
    onNameChange = {},
    onTypeChange = {},
    onOpeningChange = {},
    onAddAccount = {},
    onSkipAccount = {},
    onFinish = {},
    onBiometricChange = {},
  )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun OnboardingWelcomeDarkPreview() {
  OnboardingLayout(
    content = OnboardingContent(step = OnboardingStep.WELCOME, themeMode = ThemeMode.DARK),
    onThemeChange = {},
    onCurrencyChange = {},
    onGroupingChange = {},
    onNext = {},
    onBack = {},
    onSkip = {},
    onNameChange = {},
    onTypeChange = {},
    onOpeningChange = {},
    onAddAccount = {},
    onSkipAccount = {},
    onFinish = {},
    onBiometricChange = {},
  )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun OnboardingCurrencyPreview() {
  OnboardingLayout(
    content = OnboardingContent(step = OnboardingStep.CURRENCY),
    onThemeChange = {},
    onCurrencyChange = {},
    onGroupingChange = {},
    onNext = {},
    onBack = {},
    onSkip = {},
    onNameChange = {},
    onTypeChange = {},
    onOpeningChange = {},
    onAddAccount = {},
    onSkipAccount = {},
    onFinish = {},
    onBiometricChange = {},
  )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun OnboardingAccountPreview() {
  OnboardingLayout(
    content = OnboardingContent(step = OnboardingStep.ACCOUNT),
    onThemeChange = {},
    onCurrencyChange = {},
    onGroupingChange = {},
    onNext = {},
    onBack = {},
    onSkip = {},
    onNameChange = {},
    onTypeChange = {},
    onOpeningChange = {},
    onAddAccount = {},
    onSkipAccount = {},
    onFinish = {},
    onBiometricChange = {},
  )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun OnboardingReadyPreview() {
  OnboardingLayout(
    content = OnboardingContent(step = OnboardingStep.READY, createdAccountName = "HDFC Savings"),
    onThemeChange = {},
    onCurrencyChange = {},
    onGroupingChange = {},
    onNext = {},
    onBack = {},
    onSkip = {},
    onNameChange = {},
    onTypeChange = {},
    onOpeningChange = {},
    onAddAccount = {},
    onSkipAccount = {},
    onFinish = {},
    onBiometricChange = {},
  )
}
