package com.chiu.finance.ui.calendar

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.chiu.finance.ui.security.ChiuModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.chiu.finance.ui.components.ChiuTopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.GeometryPrivacyMasked
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.PrivacyGeometry
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.core.ui.maskedAmountLabel
import com.chiu.finance.ui.components.CategoryMark
import com.chiu.finance.ui.components.TagMarksRow
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.core.ui.effectiveGrouping
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.account.isTransferLeg
import com.chiu.finance.domain.calendar.CalendarCalculator
import com.chiu.finance.domain.calendar.CalendarDay
import com.chiu.finance.domain.calendar.CalendarMonth
import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.ui.components.ChiuEmptyState
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.motion.ChiuMotion
import com.chiu.finance.ui.theme.LocalChiuColors
import com.chiu.finance.ui.transactions.AddTransactionViewModel
import com.chiu.finance.ui.transactions.TransferDetailSheet
import com.chiu.finance.ui.theme.moneyRow
import com.chiu.finance.ui.theme.ChiuTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.math.ceil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
  viewModel: CalendarViewModel,
  onOpenAccounts: () -> Unit,
  modifier: Modifier = Modifier,
  initialMonth: YearMonth? = null,
  onEditTransaction: (Transaction) -> Unit = {},
  onAddExpense: (LocalDate) -> Unit = {},
  onOpenBills: () -> Unit = {},
  addTransactionViewModel: AddTransactionViewModel? = null,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val allTransactions =
    if (addTransactionViewModel != null) {
      addTransactionViewModel.allTransactions.collectAsStateWithLifecycle().value
    } else {
      emptyList()
    }
  val accounts =
    if (addTransactionViewModel != null) {
      addTransactionViewModel.accounts.collectAsStateWithLifecycle().value
    } else {
      emptyList()
    }

  /** Applies the month carried by navigation once per entry, surviving rotation. */
  var entryMonthApplied by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(initialMonth) {
    if (!entryMonthApplied) {
      if (initialMonth != null) viewModel.openMonth(initialMonth) else viewModel.today()
      entryMonthApplied = true
    }
  }

  Scaffold(
    modifier = modifier,
    topBar = {
      ChiuTopAppBar(
        title = { Text(stringResource(R.string.dock_calendar)) },
        actions = { PrivacyToggleButton() },
      )
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { padding ->
    when (val current = state) {
      CalendarUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      CalendarUiState.Error ->
        Box(Modifier.fillMaxSize().padding(padding).padding(32.dp), contentAlignment = Alignment.Center) {
          ChiuErrorState(onRetry = viewModel::retry)
        }
      is CalendarUiState.Empty ->
        ChiuEmptyState(
          icon = ChiuIcons.calendar,
          title = stringResource(R.string.calendar_empty_title, current.currency.code),
          body = stringResource(R.string.calendar_empty_body),
          actionLabel = stringResource(R.string.add_account),
          onAction = onOpenAccounts,
          modifier = Modifier.fillMaxSize().padding(padding),
        )
      is CalendarUiState.Content ->
        CalendarContent(
          state = current,
          onPrevious = viewModel::previous,
          onNext = viewModel::next,
          onToday = viewModel::today,
          onEditTransaction = onEditTransaction,
          onAddExpense = onAddExpense,
          onOpenBills = onOpenBills,
          allTransactions = allTransactions,
          accounts = accounts,
          onDeleteTransfer = { addTransactionViewModel?.deleteTransfer(it) },
          modifier = Modifier.padding(padding),
        )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarContent(
  state: CalendarUiState.Content,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onToday: () -> Unit,
  modifier: Modifier = Modifier,
  onEditTransaction: (Transaction) -> Unit = {},
  onAddExpense: (LocalDate) -> Unit = {},
  onOpenBills: () -> Unit = {},
  allTransactions: List<Transaction> = emptyList(),
  accounts: List<Account> = emptyList(),
  onDeleteTransfer: (String) -> Unit = {},
) {
  var selectedEpochDay by rememberSaveable { mutableStateOf<Long?>(null) }
  var selectedTransferGroupId by rememberSaveable { mutableStateOf<String?>(null) }
  val selectedDay = selectedEpochDay?.let(LocalDate::ofEpochDay)
  val locale = LocalConfiguration.current.locales[0]
  val shiftPx = with(LocalDensity.current) { ChiuMotion.shiftScreen.roundToPx() }
  val monthLabel =
    remember(state.month.yearMonth, locale) {
      state.month.yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
  ) {
    Column(
      modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      MonthHeader(monthLabel, onPrevious, onNext)
      MonthSummary(state, monthLabel, onToday)
    }
    Spacer(Modifier.height(16.dp))
    AnimatedContent(
      targetState = state.month,
      contentKey = { it.yearMonth },
      transitionSpec = {
        val forward = targetState.yearMonth > initialState.yearMonth
        (slideInHorizontally(ChiuMotion.screenIn()) {
            if (forward) shiftPx else -shiftPx
          } + fadeIn(ChiuMotion.micro())) togetherWith
          (slideOutHorizontally(ChiuMotion.screenOut()) {
            if (forward) -shiftPx else shiftPx
          } + fadeOut(ChiuMotion.micro()))
      },
      label = "calendar-month",
    ) { month ->
      MonthCard(
        month = month,
        today = state.today,
        locale = locale,
        dueByDay = state.dueByDay,
        selectedDate = selectedDay,
        onDayClick = { selectedEpochDay = it.toEpochDay() },
        modifier = Modifier.padding(horizontal = 8.dp),
      )
    }
    Spacer(Modifier.height(120.dp))
  }

  val day = selectedDay
  if (day != null) {
    val selected = state.month.days.firstOrNull { it.date == day }
    if (selected != null) {
      val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
      val scope = rememberCoroutineScope()
      ChiuModalBottomSheet(
        onDismissRequest = { selectedEpochDay = null },
        sheetState = sheetState,
      ) {
        DaySheetContent(
          date = selected.date,
          day = selected,
          rows = state.rowsByDay[selected.date].orEmpty(),
          due = state.dueByDay[selected.date].orEmpty(),
          currency = state.month.currency,
          onOpen = { row ->
            scope.launch {
              runCatching { sheetState.hide() }
              selectedEpochDay = null
              if (row.transaction.isTransferLeg) {
                selectedTransferGroupId = row.transaction.transferGroupId
              } else {
                onEditTransaction(row.transaction)
              }
            }
          },
          onAddExpense = {
            scope.launch {
              runCatching { sheetState.hide() }
              selectedEpochDay = null
              onAddExpense(selected.date)
            }
          },
          onOpenDue = {
            scope.launch {
              runCatching { sheetState.hide() }
              selectedEpochDay = null
              onOpenBills()
            }
          },
        )
      }
    } else {
      LaunchedEffect(day) { selectedEpochDay = null }
    }
  }

  selectedTransferGroupId?.let { groupId ->
    val legs = allTransactions.filter { it.transferGroupId == groupId && it.isTransferLeg }
    val hasBothLegs =
      legs.any { it.type == TransactionType.TRANSFER_OUT } &&
        legs.any { it.type == TransactionType.TRANSFER_IN }
    if (hasBothLegs) {
      TransferDetailSheet(
        legs = legs,
        accounts = accounts,
        onDismiss = { selectedTransferGroupId = null },
        onDelete = onDeleteTransfer,
      )
    } else {
      LaunchedEffect(groupId) { selectedTransferGroupId = null }
    }
  }
}

@Composable
private fun MonthHeader(monthLabel: String, onPrevious: () -> Unit, onNext: () -> Unit) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    IconButton(onClick = onPrevious) {
      Icon(
        imageVector = ChiuIcons.chevronLeft,
        contentDescription = stringResource(R.string.previous_period),
      )
    }
    Surface(
      modifier = Modifier.weight(1f),
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = androidx.compose.foundation.BorderStroke(
        1.dp,
        MaterialTheme.colorScheme.outlineVariant,
      ),
    ) {
      Text(
        text = monthLabel,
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
}

@Composable
private fun MonthSummary(
  state: CalendarUiState.Content,
  monthLabel: String,
  onToday: () -> Unit,
) {
  val muted = MaterialTheme.colorScheme.onSurfaceVariant
  val primary = MaterialTheme.colorScheme.primary

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (state.month.monthSpendMinorUnits > 0L) {
          Text(
            text = stringResource(R.string.calendar_spent_in, monthLabel),
            style = MaterialTheme.typography.bodySmall,
            color = muted,
          )
          AmountText(
            amountMinorUnits = state.month.monthSpendMinorUnits,
            currency = state.month.currency,
            style = MaterialTheme.typography.headlineSmall,
          )
        } else {
          Text(
            text = stringResource(R.string.calendar_no_spending, monthLabel),
            style = MaterialTheme.typography.bodyMedium,
            color = muted,
          )
        }
      }
      if (!state.isCurrentMonth) {
        TextButton(onClick = onToday) { Text(stringResource(R.string.calendar_today)) }
      }
    }
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = stringResource(R.string.calendar_less),
        style = MaterialTheme.typography.labelSmall,
        color = muted,
      )
      listOf(
        LocalChiuColors.current.heatLow,
        LocalChiuColors.current.heatMid,
        LocalChiuColors.current.heatHigh,
      ).forEach { step ->
        Box(
          modifier =
            Modifier.size(12.dp)
              .clip(RoundedCornerShape(3.dp))
              .background(step)
              .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(3.dp),
              )
        )
      }
      Text(
        text = stringResource(R.string.calendar_more),
        style = MaterialTheme.typography.labelSmall,
        color = muted,
      )
    }
    Text(
      text = stringResource(R.string.calendar_tap_hint),
      style = MaterialTheme.typography.bodySmall,
      color = muted,
    )
  }
}

@Composable
private fun MonthCard(
  month: CalendarMonth,
  today: LocalDate,
  locale: Locale,
  onDayClick: (LocalDate) -> Unit,
  modifier: Modifier = Modifier,
  dueByDay: Map<LocalDate, List<CalendarDue>> = emptyMap(),
  selectedDate: LocalDate? = null,
) {
  val weekStart = WeekFields.of(locale).firstDayOfWeek
  val weekdays = (0..6).map { weekStart.plus(it.toLong()) }
  val offset = CalendarCalculator.leadingBlanks(month.yearMonth, weekStart)
  val cells =
    buildList {
      repeat(offset) { add(null) }
      addAll(month.days)
      while (size % 7 != 0) add(null)
    }

  Card(modifier = modifier.fillMaxWidth()) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 12.dp),
    ) {
      val narrow = maxWidth < 48.dp * 7
      val gridWidth = if (narrow) 48.dp * 7 else minOf(maxWidth, 448.dp)
      val scroll = rememberScrollState()
      Box(
        modifier =
          Modifier.fillMaxWidth().then(
            if (narrow) Modifier.horizontalScroll(scroll) else Modifier
          ),
        contentAlignment = if (narrow) Alignment.TopStart else Alignment.TopCenter,
      ) {
        Column(
          modifier = Modifier.width(gridWidth),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEach { day ->
              Text(
                text = day.getDisplayName(java.time.format.TextStyle.NARROW, locale),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
          cells.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
              week.forEach { day ->
                if (day == null) {
                  Spacer(Modifier.weight(1f).aspectRatio(1f))
                } else {
                  DayCell(
                    day = day,
                    maxDaySpendMinorUnits = month.maxDaySpendMinorUnits,
                    currency = month.currency,
                    isToday = day.date == today,
                    hasDue = dueByDay[day.date].orEmpty().isNotEmpty(),
                    isSelected = selectedDate == day.date,
                    onClick = { onDayClick(day.date) },
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RowScope.DayCell(
  day: CalendarDay,
  maxDaySpendMinorUnits: Long,
  currency: Currency,
  isToday: Boolean,
  hasDue: Boolean = false,
  isSelected: Boolean = false,
  onClick: () -> Unit,
) {
  val locale = LocalConfiguration.current.locales[0]
  val hidden = LocalPrivacy.current
  val heat = PrivacyGeometry.maskHeatLevel(heatLevel(day.spendMinorUnits, maxDaySpendMinorUnits), hidden)
  val colors = LocalChiuColors.current
  val primary = MaterialTheme.colorScheme.primary
  val todayRing = colors.todayRing
  val heatColor =
    when (heat) {
      1 -> colors.heatLow
      2 -> colors.heatMid
      3 -> colors.heatHigh
      else -> Color.Transparent
    }
  val grouping = effectiveGrouping(currency, LocalGrouping.current)
  val dateLabel = day.date.format(DateTimeFormatter.ofPattern("d MMMM", locale))
  val spendLabel =
    if (hidden) maskedAmountLabel(currency)
    else MoneyFormatter.format(day.spendMinorUnits, currency, grouping = grouping)
  val description =
    buildString {
      append(
        if (day.spendMinorUnits > 0L) {
          stringResource(R.string.calendar_day_with_spend, dateLabel, spendLabel)
        } else {
          stringResource(R.string.calendar_day_no_spend, dateLabel)
        }
      )
      append(", ")
      append(
        pluralStringResource(
          R.plurals.calendar_day_event_count,
          day.eventCount,
          day.eventCount,
        )
      )
      if (isToday) {
        append(", ")
        append(stringResource(R.string.calendar_today))
      }
      if (hasDue) {
        append(", ")
        append(stringResource(R.string.calendar_bill_due))
      }
    }

  Box(
    modifier =
      Modifier.weight(1f)
        .aspectRatio(1f)
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(12.dp))
        .then(
          if (isSelected) {
            Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
          } else {
            Modifier
          }
        )
        .clickable(onClick = onClick)
        .testTag("calendar-day-${day.date}")
        .semantics(mergeDescendants = true) {
          contentDescription = description
          this[GeometryPrivacyMasked] = hidden
        }
        .padding(2.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(heatColor)
          .then(
            if (isToday) {
              Modifier.border(1.5.dp, todayRing, RoundedCornerShape(12.dp))
            } else {
              Modifier
            }
          ),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = day.date.dayOfMonth.toString(),
        style = MaterialTheme.typography.bodyMedium,
      )
      if (hasDue) {
        Box(
          modifier =
            Modifier.align(Alignment.BottomCenter)
              .padding(bottom = 4.dp)
              .size(5.dp)
              .border(1.dp, primary, CircleShape)
              .testTag("calendar-due-${day.date}"),
        )
      }
    }
  }
}

@Composable
internal fun DaySheetContent(
  date: LocalDate,
  day: CalendarDay,
  rows: List<CalendarRow>,
  currency: Currency,
  modifier: Modifier = Modifier,
  due: List<CalendarDue> = emptyList(),
  onOpen: (CalendarRow) -> Unit = {},
  onAddExpense: (() -> Unit)? = null,
  onOpenDue: (() -> Unit)? = null,
) {
  val locale = LocalConfiguration.current.locales[0]
  val net = rows.sumOf { signedMinorUnits(it.transaction) }

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Text(
      text = date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale)),
      style = MaterialTheme.typography.titleLarge,
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      DayStat(stringResource(R.string.calendar_spent), day.spendMinorUnits, currency)
      DayStat(stringResource(R.string.calendar_net), net, currency)
    }
    if (onAddExpense != null) {
      Button(
        onClick = onAddExpense,
        modifier = Modifier.fillMaxWidth().testTag("day-add-expense"),
      ) {
        Text(
          stringResource(
            R.string.calendar_add_expense,
            date.format(DateTimeFormatter.ofPattern("d MMMM", locale)),
          )
        )
      }
    }
    if (due.isNotEmpty()) {
      Text(
        text = stringResource(R.string.calendar_due_heading),
        style = MaterialTheme.typography.titleSmall,
      )
      due.forEach { item ->
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .then(
                if (onOpenDue != null) {
                  Modifier.clickable(onClick = onOpenDue).heightIn(min = 48.dp)
                } else {
                  Modifier
                }
              )
              .testTag("calendar-due-row-${item.occurrence.id}"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(item.bill.name, style = MaterialTheme.typography.titleSmall)
            Text(
              item.account.name,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          AmountText(
            amountMinorUnits = item.occurrence.amountMinorUnits,
            currency = item.account.currency,
            style = MaterialTheme.typography.moneyRow,
          )
        }
      }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    if (rows.isEmpty()) {
      Text(
        text = stringResource(R.string.calendar_no_transactions),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    } else {
      rows.forEach { row -> DayTransactionRow(row, currency, onClick = { onOpen(row) }) }
    }
  }
}

@Composable
private fun DayStat(label: String, amountMinorUnits: Long, currency: Currency) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    AmountText(
      amountMinorUnits = amountMinorUnits,
      currency = currency,
      style = MaterialTheme.typography.moneyRow,
    )
  }
}

@Composable
private fun DayTransactionRow(row: CalendarRow, currency: Currency, onClick: () -> Unit = {}) {
  val isTransfer = row.transaction.isTransferLeg
  val categoryName = row.category?.name ?: stringResource(R.string.uncategorized)
  val title =
    row.transaction.merchant
      ?: if (isTransfer) stringResource(R.string.transfer) else categoryName
  val supporting =
    if (isTransfer) {
      row.account.name +
        " · " +
        stringResource(
          if (row.transaction.type == TransactionType.TRANSFER_OUT) R.string.transfer_out
          else R.string.transfer_in
        )
    } else {
      buildString {
        append(row.account.name)
        if (categoryName != title) {
          append(" · ")
          append(categoryName)
        }
        if (row.transaction.spendClass == SpendClass.P2P) {
          append(" · ")
          append(stringResource(R.string.p2p_short))
        }
      }
    }

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CategoryMark(
      category =
        row.category
          ?: if (isTransfer) {
            Category(
              id = "transfer",
              name = "Transfer",
              kind = CategoryKind.EXPENSE,
              icon = "transfer",
              color = "#5B616B",
            )
          } else {
            null
          }
    )
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = supporting,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false),
        )
        if (!isTransfer && row.tags.isNotEmpty()) {
          Spacer(Modifier.width(4.dp))
          TagMarksRow(tags = row.tags)
        }
      }
    }
    Spacer(Modifier.width(8.dp))
    AmountText(
      amountMinorUnits = signedMinorUnits(row.transaction),
      currency = currency,
      style = MaterialTheme.typography.moneyRow,
    )
  }
}

private fun signedMinorUnits(transaction: Transaction): Long =
  when (transaction.type) {
    TransactionType.EXPENSE, TransactionType.TRANSFER_OUT -> -transaction.amountMinorUnits
    TransactionType.INCOME, TransactionType.TRANSFER_IN -> transaction.amountMinorUnits
    TransactionType.TRANSFER -> 0L
  }

private fun heatLevel(spendMinorUnits: Long, maxDaySpendMinorUnits: Long): Int =
  if (spendMinorUnits <= 0L || maxDaySpendMinorUnits <= 0L) {
    0
  } else {
    ceil(3.0 * spendMinorUnits / maxDaySpendMinorUnits).toInt().coerceIn(1, 3)
  }

private fun heatAlpha(level: Int): Float = 0.12f + 0.10f * level

@Preview(showBackground = true, heightDp = 900)
@Preview(
  name = "Dark",
  showBackground = true,
  heightDp = 900,
  uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
  name = "200% font",
  showBackground = true,
  widthDp = 360,
  heightDp = 1200,
  fontScale = 2f,
)
@Composable
private fun CalendarContentPreview() {
  val month = previewMonth()
  val content =
    CalendarUiState.Content(
      month = month,
      rowsByDay = previewRows().groupBy { it.transaction.date },
      isCurrentMonth = true,
      today = LocalDate.of(2026, 12, 9),
    )
  ChiuTheme {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
      CalendarContent(content, onPrevious = {}, onNext = {}, onToday = {}, modifier = Modifier)
    }
  }
}

@Preview(showBackground = true, heightDp = 700)
@Composable
private fun CalendarDaySheetPreview() {
  val day = previewMonth().days.first { it.date.dayOfMonth == 2 }
  ChiuTheme {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
      DaySheetContent(
        date = day.date,
        day = day,
        rows = previewRows(),
        currency = Currencies.INR,
        modifier = Modifier.padding(16.dp),
      )
    }
  }
}

private fun previewMonth(): CalendarMonth {
  val yearMonth = YearMonth.of(2026, 12)
  val spends =
    mapOf(
      2 to 30_00_000L,
      5 to 15_00_000L,
      7 to 0L,
      8 to 4_00_000L,
      12 to 22_00_000L,
      18 to 9_00_000L,
      25 to 6_00_000L,
      29 to 12_00_000L,
    )
  val days =
    (1..yearMonth.lengthOfMonth()).map { dayOfMonth ->
      val spend = spends[dayOfMonth] ?: 0L
      CalendarDay(
        date = yearMonth.atDay(dayOfMonth),
        spendMinorUnits = spend,
        eventCount = if (spend > 0) 2 else if (dayOfMonth == 7) 1 else 0,
      )
    }
  return CalendarMonth(
    yearMonth = yearMonth,
    currency = Currencies.INR,
    days = days,
    monthSpendMinorUnits = days.sumOf { it.spendMinorUnits },
    maxDaySpendMinorUnits = days.maxOf { it.spendMinorUnits },
  )
}

private fun previewRows(): List<CalendarRow> {
  val account =
    Account("bank", "HDFC Savings", AccountType.BANK, Currencies.INR, 0)
  val date = LocalDate.of(2026, 12, 2)
  return listOf(
    CalendarRow(
      transaction =
        Transaction(
          id = "food",
          accountId = account.id,
          categoryId = Categories.Food.id,
          amountMinorUnits = 30_00_000,
          type = TransactionType.EXPENSE,
          date = date,
          merchant = "Cafe Coffee Day",
        ),
      account = account,
      category = Categories.Food,
    ),
    CalendarRow(
      transaction =
        Transaction(
          id = "salary",
          accountId = account.id,
          categoryId = Categories.Salary.id,
          amountMinorUnits = 1_00_00_000,
          type = TransactionType.INCOME,
          date = date,
        ),
      account = account,
      category = Categories.Salary,
    ),
  )
}
