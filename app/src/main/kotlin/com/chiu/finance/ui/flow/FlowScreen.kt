package com.chiu.finance.ui.flow

import android.content.res.Configuration

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.chiu.finance.ui.components.ChiuTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.content.res.ResourcesCompat
import com.chiu.finance.R
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.PrivacyToggleButton
import com.chiu.finance.core.ui.maskedAmountLabel
import com.chiu.finance.domain.report.FlowLink
import com.chiu.finance.domain.report.FlowNode
import com.chiu.finance.domain.report.FlowReport
import com.chiu.finance.domain.report.FlowRow
import com.chiu.finance.ui.charts.EmptyChart
import com.chiu.finance.ui.charts.MaskedGeometryPlaceholder
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.dashboard.DashboardUiState
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.report.flowReportSummary
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.motion.ChiuMotion
import com.chiu.finance.ui.theme.LocalChiuColors
import com.chiu.finance.ui.theme.moneyInline
import com.chiu.finance.ui.theme.moneyRow

import com.chiu.finance.ui.icons.ChiuIcons
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowScreen(
  viewModel: DashboardViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  onOpenRow: (FlowRow) -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    modifier = modifier,
    topBar = {
      ChiuTopAppBar(
        title = { Text(stringResource(R.string.flow_title)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(ChiuIcons.back, contentDescription = stringResource(R.string.back))
          }
        },
        actions = { PrivacyToggleButton() },
      )
    },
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
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          Text(stringResource(R.string.flow_empty))
        }
      is DashboardUiState.Content ->
        FlowContent(
          report = state.flow,
          periodLabel = state.report.period.label,
          onPrevious = viewModel::previous,
          onNext = viewModel::next,
          onOpenRow = onOpenRow,
          modifier = Modifier.padding(padding),
        )
    }
  }
}

@Composable
private fun FlowContent(
  report: FlowReport,
  periodLabel: String,
  modifier: Modifier,
  onPrevious: () -> Unit = {},
  onNext: () -> Unit = {},
  onOpenRow: (FlowRow) -> Unit = {},
) {
  val hidden = LocalPrivacy.current
  val density = LocalDensity.current
  var tableExpanded by rememberSaveable(report.currency.code, periodLabel) {
    mutableStateOf(false)
  }
  val maxNodes = maxOf(report.incomeNodes.size, report.expenseNodes.size).coerceAtLeast(1)
  val blockHeight = with(density) { 12.sp.toDp() * 2 + 10.dp }
  val diagramHeight = maxOf(340.dp, blockHeight * maxNodes + 24.dp)
  val tableState = stringResource(if (tableExpanded) R.string.expanded else R.string.collapsed)
  val summary = flowReportSummary(periodLabel, report)

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Card(modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onPrevious) {
            Icon(
              imageVector = Icons.Rounded.ChevronLeft,
              contentDescription = stringResource(R.string.previous_period),
            )
          }
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = stringResource(R.string.flow_heading),
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = periodLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onNext) {
            Icon(
              imageVector = Icons.Rounded.ChevronRight,
              contentDescription = stringResource(R.string.next_period),
            )
          }
        }
        Text(
          text = if (hidden) stringResource(R.string.amounts_hidden) else summary,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          FlowTotal(
            label = stringResource(R.string.in_label),
            amountMinorUnits = report.totalInMinorUnits,
            currency = report.currency,
          )
          FlowTotal(
            label = stringResource(R.string.out_label),
            amountMinorUnits = report.totalOutMinorUnits,
            currency = report.currency,
          )
        }
        if (report.totalMinorUnits == 0L) {
          EmptyChart(
            title = stringResource(R.string.flow_empty),
            body = stringResource(R.string.no_spending_body),
          )
        } else if (density.fontScale >= 1.5f) {
          FlowRowsFallback(report, onOpenRow)
        } else {
          SankeyDiagram(report, summary, Modifier.fillMaxWidth().height(diagramHeight))
        }
        if (report.totalMinorUnits != 0L) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          TextButton(
            onClick = { tableExpanded = !tableExpanded },
            modifier = Modifier.semantics { stateDescription = tableState },
          ) {
            Text(stringResource(R.string.flow_table_title))
          }
          AnimatedVisibility(
            visible = tableExpanded,
            enter = expandVertically(ChiuMotion.inlineIn()) + fadeIn(ChiuMotion.micro()),
            exit = shrinkVertically(ChiuMotion.inlineOut()) + fadeOut(ChiuMotion.micro()),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              report.rows.forEach { row ->
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clickable { onOpenRow(row) }
                      .heightIn(min = 48.dp)
                      .padding(horizontal = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "${row.from} → ${row.to}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  AmountText(
                    amountMinorUnits = row.amountMinorUnits,
                    currency = report.currency,
                    style = MaterialTheme.typography.moneyInline,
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
private fun FlowRowsFallback(report: FlowReport, onOpenRow: (FlowRow) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    report.rows.forEach { row ->
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clickable { onOpenRow(row) }
            .heightIn(min = 48.dp)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = row.from,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
          )
          Text(
            text = row.to,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
          )
        }
        Spacer(Modifier.width(8.dp))
        AmountText(
          amountMinorUnits = row.amountMinorUnits,
          currency = report.currency,
          style = MaterialTheme.typography.moneyInline,
        )
      }
    }
  }
}

@Composable
private fun FlowTotal(label: String, amountMinorUnits: Long, currency: Currency) {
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

/**
 * A two-column Sankey: income sources on the left, outflow categories on the right.
 * Labels live in reserved gutters outside the bands, sorted into non-overlapping two-line
 * blocks. Bands use the destination node's stable color; the data table is the accessible
 * fallback and drill-down surface.
 */
@Composable
private fun SankeyDiagram(report: FlowReport, summary: String, modifier: Modifier) {
  val primary = MaterialTheme.colorScheme.primary
  val labelColor = MaterialTheme.colorScheme.onSurface
  val muted = MaterialTheme.colorScheme.onSurfaceVariant
  val palette = LocalChiuColors.current.chartPalette
  val typeface = ResourcesCompat.getFont(LocalContext.current, R.font.ibm_plex_sans_medium)
  val total = report.totalMinorUnits.coerceAtLeast(1)
  val hidden = LocalPrivacy.current
  val chartDescription = if (hidden) stringResource(R.string.amounts_hidden) else summary
  if (hidden) {
    MaskedGeometryPlaceholder(modifier = modifier, description = chartDescription)
    return
  }
  val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val categoryIds =
    report.expenseNodes.filter { it.id != "saved" && it.id != "deficit" }.map { it.id }.sorted()
  val savedColor = primary
  val nodeColors =
    report.expenseNodes.associate { node ->
      val color =
        if (node.id == "saved" || node.id == "deficit") {
          savedColor
        } else {
          val index = categoryIds.indexOf(node.id).coerceAtLeast(0)
          palette[index % palette.size]
        }
      node.id to color
    }

  Canvas(
    modifier =
      modifier.semantics {
        contentDescription = chartDescription
      }
  ) {
    val nodeWidth = 10.dp.toPx()
    val gap = 12.dp.toPx()
    val labelGap = 8.dp.toPx()
    val lineGap = 2.dp.toPx()
    val labelTextSize = 12.sp.toPx()
    val blockHeight = labelTextSize * 2 + lineGap
    val blockSpacing = 4.dp.toPx()
    val corner = CornerRadius(3.dp.toPx())

    val labelPaint =
      android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = labelColor.toArgb()
        this.textSize = labelTextSize
        this.typeface = typeface
      }
    val amountPaint =
      android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = muted.toArgb()
        this.textSize = labelTextSize
        this.typeface = typeface
      }

    val left = report.incomeNodes
    val right = report.expenseNodes
    fun amountText(amount: Long): String =
      if (hidden) maskedAmountLabel(report.currency)
      else MoneyFormatter.format(amount, report.currency)

    val leftWidth =
      (left.maxOfOrNull { node ->
        maxOf(labelPaint.measureText(node.label), amountPaint.measureText(amountText(node.amountMinorUnits)))
      } ?: 0f)
        .coerceAtMost(size.width * 0.34f)
    val rightWidth =
      (right.maxOfOrNull { node ->
        maxOf(labelPaint.measureText(node.label), amountPaint.measureText(amountText(node.amountMinorUnits)))
      } ?: 0f)
        .coerceAtMost(size.width * 0.34f)
    val leftNodeX = leftWidth + labelGap
    val rightNodeX = size.width - rightWidth - labelGap - nodeWidth
    val bandStart = leftNodeX + nodeWidth
    val bandEnd = rightNodeX

    val leftAvailable = (size.height - gap * (left.size - 1).coerceAtLeast(0)).coerceAtLeast(1f)
    val rightAvailable = (size.height - gap * (right.size - 1).coerceAtLeast(0)).coerceAtLeast(1f)
    val leftHeights = left.map { it.amountMinorUnits.toFloat() / total * leftAvailable }
    val rightHeights = right.map { it.amountMinorUnits.toFloat() / total * rightAvailable }
    val leftTops = runningTops(leftHeights, gap)
    val rightTops = runningTops(rightHeights, gap)

    val leftIndex = left.withIndex().associate { it.value.id to it.index }
    val rightIndex = right.withIndex().associate { it.value.id to it.index }
    val leftUsed = FloatArray(left.size)
    val rightUsed = FloatArray(right.size)

    report.links.forEach { link ->
      val leftNode = leftIndex[link.fromId] ?: return@forEach
      val rightNode = rightIndex[link.toId] ?: return@forEach
      val thickness =
        (link.amountMinorUnits.toFloat() / total *
            minOf(leftHeights[leftNode], rightHeights[rightNode]))
          .coerceAtLeast(1.5f)
      val x1 = bandStart
      val x2 = bandEnd
      val y1 = leftTops[leftNode] + leftUsed[leftNode] + thickness / 2
      val y2 = rightTops[rightNode] + rightUsed[rightNode] + thickness / 2
      leftUsed[leftNode] += thickness
      rightUsed[rightNode] += thickness
      val path =
        Path().apply {
          moveTo(x1, y1)
          cubicTo(x1 + (x2 - x1) * 0.45f, y1, x1 + (x2 - x1) * 0.55f, y2, x2, y2)
        }
      drawPath(
        path,
        nodeColors[right[rightNode].id]!!.copy(alpha = if (dark) 0.45f else 0.32f),
        style = Stroke(width = thickness, cap = StrokeCap.Round),
      )
    }

    left.forEachIndexed { index, node ->
      drawRoundRect(
        color = primary,
        topLeft = Offset(leftNodeX, leftTops[index]),
        size = Size(nodeWidth, leftHeights[index]),
        cornerRadius = corner,
      )
    }
    right.forEachIndexed { index, node ->
      drawRoundRect(
        color = nodeColors[node.id] ?: palette[index % palette.size],
        topLeft = Offset(rightNodeX, rightTops[index]),
        size = Size(nodeWidth, rightHeights[index]),
        cornerRadius = corner,
      )
    }

    fun drawLabelBlock(
      text: String,
      amount: String,
      top: Float,
      rightAligned: Boolean,
      x: Float,
      maxWidth: Float,
    ) {
      val shownLabel = ellipsize(text, labelPaint, maxWidth)
      val shownAmount = ellipsize(amount, amountPaint, maxWidth)
      val baseline = top + labelTextSize
      if (rightAligned) {
        drawContext.canvas.nativeCanvas.drawText(
          shownLabel,
          x - labelPaint.measureText(shownLabel),
          baseline,
          labelPaint,
        )
        drawContext.canvas.nativeCanvas.drawText(
          shownAmount,
          x - amountPaint.measureText(shownAmount),
          baseline + labelTextSize + lineGap,
          amountPaint,
        )
      } else {
        drawContext.canvas.nativeCanvas.drawText(shownLabel, x, baseline, labelPaint)
        drawContext.canvas.nativeCanvas.drawText(
          shownAmount,
          x,
          baseline + labelTextSize + lineGap,
          amountPaint,
        )
      }
    }

    var leftCursor = 0f
    left.forEachIndexed { index, node ->
      val center = leftTops[index] + leftHeights[index] / 2
      val desiredTop = center - blockHeight / 2
      val top = maxOf(desiredTop, leftCursor).coerceAtMost((size.height - blockHeight).coerceAtLeast(0f))
      drawLabelBlock(
        text = node.label,
        amount = amountText(node.amountMinorUnits),
        top = top,
        rightAligned = true,
        x = leftNodeX - labelGap,
        maxWidth = leftWidth,
      )
      leftCursor = top + blockHeight + blockSpacing
    }

    var rightCursor = 0f
    right.forEachIndexed { index, node ->
      val center = rightTops[index] + rightHeights[index] / 2
      val desiredTop = center - blockHeight / 2
      val top = maxOf(desiredTop, rightCursor).coerceAtMost((size.height - blockHeight).coerceAtLeast(0f))
      drawLabelBlock(
        text = node.label,
        amount = amountText(node.amountMinorUnits),
        top = top,
        rightAligned = false,
        x = rightNodeX + nodeWidth + labelGap,
        maxWidth = rightWidth,
      )
      rightCursor = top + blockHeight + blockSpacing
    }
  }
}

private fun runningTops(heights: List<Float>, gap: Float): List<Float> {
  var y = 0f
  return heights.map { height ->
    val top = y
    y += height + gap
    top
  }
}

private fun ellipsize(text: String, paint: android.graphics.Paint, maxWidth: Float): String {
  if (maxWidth <= 0f || paint.measureText(text) <= maxWidth) return text
  val suffix = "…"
  var end = text.length
  while (end > 1 && paint.measureText(text, 0, end) + paint.measureText(suffix) > maxWidth) {
    end--
  }
  return text.substring(0, end).trimEnd() + suffix
}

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
private fun FlowContentPreview() {
  val currency = Currencies.INR
  val report =
    FlowReport(
      currency = currency,
      totalInMinorUnits = 50_00_000,
      totalOutMinorUnits = 30_00_000,
      totalMinorUnits = 50_00_000,
      incomeNodes = listOf(FlowNode("income-salary", "Salary", 50_00_000)),
      expenseNodes =
        listOf(
          FlowNode("expense-rent", "Rent", 15_00_000),
          FlowNode("expense-food", "Food", 9_50_000),
          FlowNode("expense-transport", "Transport", 3_20_000),
          FlowNode("expense-shopping", "Shopping", 2_30_000),
          FlowNode("saved", "Saved", 20_00_000),
        ),
      links =
        listOf(
          FlowLink("income-salary", "Salary", "expense-rent", "Rent", 15_00_000),
          FlowLink("income-salary", "Salary", "expense-food", "Food", 9_50_000),
          FlowLink("income-salary", "Salary", "expense-transport", "Transport", 3_20_000),
          FlowLink("income-salary", "Salary", "expense-shopping", "Shopping", 2_30_000),
          FlowLink("income-salary", "Salary", "saved", "Saved", 20_00_000),
        ),
      rows =
        listOf(
          FlowRow("Salary", "Rent", 15_00_000),
          FlowRow("Salary", "Food", 9_50_000),
          FlowRow("Salary", "Transport", 3_20_000),
          FlowRow("Salary", "Shopping", 2_30_000),
          FlowRow("Salary", "Saved", 20_00_000),
        ),
    )
  ChiuTheme {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
      FlowContent(report, "Dec 2026", Modifier)
    }
  }
}
