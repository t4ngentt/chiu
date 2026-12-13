package com.chiu.finance.ui.flow

import android.content.res.Configuration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.chiu.finance.core.ui.maskedAmountLabel
import com.chiu.finance.domain.report.FlowLink
import com.chiu.finance.domain.report.FlowNode
import com.chiu.finance.domain.report.FlowReport
import com.chiu.finance.ui.charts.DataTable
import com.chiu.finance.ui.charts.DataTableRow
import com.chiu.finance.ui.charts.EmptyChart
import com.chiu.finance.ui.dashboard.DashboardUiState
import com.chiu.finance.ui.dashboard.DashboardViewModel
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.theme.LocalChiuColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowScreen(
  viewModel: DashboardViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    modifier = modifier,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text =
              (uiState as? DashboardUiState.Content)
                ?.let { "${stringResource(R.string.flow_title)} · ${it.report.period.label}" }
                ?: stringResource(R.string.flow_title)
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
          }
        },
      )
    },
  ) { padding ->
    when (val state = uiState) {
      DashboardUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      DashboardUiState.Error, DashboardUiState.Empty ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          Text(stringResource(R.string.flow_empty))
        }
      is DashboardUiState.Content ->
        FlowContent(
          report = state.flow,
          periodLabel = state.report.period.label,
          modifier = Modifier.padding(padding),
        )
    }
  }
}

@Composable
private fun FlowContent(report: FlowReport, periodLabel: String, modifier: Modifier) {
  val hidden = LocalPrivacy.current
  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Card(modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
        Text(
          text = if (hidden) stringResource(R.string.amounts_hidden) else report.summary,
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
        } else {
          SankeyDiagram(report, Modifier.fillMaxWidth().height(340.dp))
        }
      }
    }

    if (report.totalMinorUnits != 0L) {
      Card(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.flow_table_title),
            style = MaterialTheme.typography.titleSmall,
          )
          DataTable(
            rows = report.rows.map { DataTableRow("${it.from} → ${it.to}", it.amountMinorUnits) },
            currency = report.currency,
          )
        }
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
      style = MaterialTheme.typography.titleMedium,
    )
  }
}

/**
 * A two-column Sankey: income sources on the left, outflow categories on the right.
 * Bands are proportional to link amounts; the text below is the accessible data table.
 */
@Composable
private fun SankeyDiagram(report: FlowReport, modifier: Modifier) {
  val primary = MaterialTheme.colorScheme.primary
  val labelColor = MaterialTheme.colorScheme.onSurface
  val muted = MaterialTheme.colorScheme.onSurfaceVariant
  val palette = LocalChiuColors.current.chartPalette
  val typeface = ResourcesCompat.getFont(LocalContext.current, R.font.ibm_plex_sans_medium)
  val total = report.totalMinorUnits.coerceAtLeast(1)
  val hidden = LocalPrivacy.current
  val chartDescription = if (hidden) stringResource(R.string.amounts_hidden) else report.summary

  Canvas(
    modifier =
      modifier.semantics {
        contentDescription = chartDescription
      }
  ) {
    val nodeWidth = 10.dp.toPx()
    val gap = 14.dp.toPx()
    val labelGap = 8.dp.toPx()
    val labelTextSize = 12.sp.toPx()
    val labelSpacing = labelTextSize + 4.dp.toPx()
    val corner = CornerRadius(3.dp.toPx())

    val paint =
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
    val leftAvailable = (size.height - gap * (left.size - 1).coerceAtLeast(0)).coerceAtLeast(1f)
    val rightAvailable = (size.height - gap * (right.size - 1).coerceAtLeast(0)).coerceAtLeast(1f)
    val leftHeights = left.map { it.amountMinorUnits.toFloat() / total * leftAvailable }
    val rightHeights = right.map { it.amountMinorUnits.toFloat() / total * rightAvailable }
    val leftTops = runningTops(leftHeights, gap)
    val rightTops = runningTops(rightHeights, gap)
    val rightColors = right.mapIndexed { index, _ -> palette[index % palette.size] }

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
      val x1 = nodeWidth
      val x2 = size.width - nodeWidth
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
        rightColors[rightNode].copy(alpha = 0.32f),
        style = Stroke(width = thickness, cap = StrokeCap.Round),
      )
    }

    left.forEachIndexed { index, node ->
      drawRoundRect(
        color = primary,
        topLeft = Offset(0f, leftTops[index]),
        size = Size(nodeWidth, leftHeights[index]),
        cornerRadius = corner,
      )
      val baseline = leftTops[index] + labelTextSize + 2.dp.toPx()
      drawContext.canvas.nativeCanvas.drawText(
        node.label,
        nodeWidth + labelGap,
        baseline,
        paint,
      )
      drawContext.canvas.nativeCanvas.drawText(
        if (hidden) maskedAmountLabel(report.currency)
        else MoneyFormatter.format(node.amountMinorUnits, report.currency),
        nodeWidth + labelGap,
        baseline + labelSpacing,
        amountPaint,
      )
    }

    var lastLabelBaseline = -Float.MAX_VALUE
    right.forEachIndexed { index, node ->
      drawRoundRect(
        color = rightColors[index],
        topLeft = Offset(size.width - nodeWidth, rightTops[index]),
        size = Size(nodeWidth, rightHeights[index]),
        cornerRadius = corner,
      )
      val baseline =
        maxOf(rightTops[index] + labelTextSize, lastLabelBaseline + labelSpacing)
      lastLabelBaseline = baseline
      val text = node.label
      val textWidth = paint.measureText(text)
      drawContext.canvas.nativeCanvas.drawText(
        text,
        size.width - nodeWidth - labelGap - textWidth,
        baseline,
        paint,
      )
      val amount =
        if (hidden) maskedAmountLabel(report.currency)
        else MoneyFormatter.format(node.amountMinorUnits, report.currency)
      val amountWidth = amountPaint.measureText(amount)
      drawContext.canvas.nativeCanvas.drawText(
        amount,
        size.width - nodeWidth - labelGap - amountWidth,
        baseline + labelSpacing,
        amountPaint,
      )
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

@Preview(showBackground = true, heightDp = 900)
@Preview(
  name = "Dark",
  showBackground = true,
  heightDp = 900,
  uiMode = Configuration.UI_MODE_NIGHT_YES,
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
          com.chiu.finance.domain.report.FlowRow("Salary", "Rent", 15_00_000),
          com.chiu.finance.domain.report.FlowRow("Salary", "Food", 9_50_000),
          com.chiu.finance.domain.report.FlowRow("Salary", "Transport", 3_20_000),
          com.chiu.finance.domain.report.FlowRow("Salary", "Shopping", 2_30_000),
          com.chiu.finance.domain.report.FlowRow("Salary", "Saved", 20_00_000),
        ),
      summary = "In Dec 2026, ₹50,000 came in and ₹30,000 went out. Biggest outflow: Rent ₹15,000.",
    )
  ChiuTheme {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
      FlowContent(report, "Dec 2026", Modifier)
    }
  }
}
