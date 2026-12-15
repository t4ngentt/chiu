package com.chiu.finance.ui.charts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiu.finance.R
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.domain.report.TrendPoint
import com.chiu.finance.ui.motion.ChiuMotion
import com.chiu.finance.ui.theme.LocalChiuColors
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import kotlin.math.max

/** A titled insight with its plain-language takeaway. */
@Composable
fun ChartCard(
  title: String,
  takeaway: String,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Card(modifier = modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
          text = takeaway,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      content()
    }
  }
}

@Composable
fun KpiCard(
  label: String,
  amountMinorUnits: Long,
  currency: Currency,
  modifier: Modifier = Modifier,
  deltaText: String? = null,
  deltaColor: Color? = null,
  sparkline: List<TrendPoint> = emptyList(),
) {
  val hero = LocalChiuColors.current
  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = hero.heroSurface),
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = hero.heroMuted,
      )
      AmountText(
        amountMinorUnits = amountMinorUnits,
        currency = currency,
        style = MaterialTheme.typography.displayMedium.copy(fontSize = 40.sp, lineHeight = 46.sp),
        color = if (amountMinorUnits < 0) hero.heroNegative else hero.onHero,
      )
      if (deltaText != null) {
        Text(
          text = deltaText,
          style = MaterialTheme.typography.bodySmall,
          color = deltaColor ?: hero.heroMuted,
        )
      }
      if (sparkline.size > 1) {
        Sparkline(
          points = sparkline,
          summary = "$label trend",
          modifier = Modifier.fillMaxWidth().height(52.dp),
          color = hero.heroAccent,
        )
      }
    }
  }
}

/** A tiny trend cue; the exact values live in the surrounding text. */
@Composable
fun Sparkline(
  points: List<TrendPoint>,
  summary: String,
  modifier: Modifier = Modifier,
  color: Color = MaterialTheme.colorScheme.primary,
) {
  Canvas(modifier = modifier.semantics { contentDescription = summary }) {
    if (points.size < 2) return@Canvas
    val minAmount = points.minOf { it.amountMinorUnits }
    val maxAmount = points.maxOf { it.amountMinorUnits }
    val range = (maxAmount - minAmount).coerceAtLeast(1L)
    val stepX = size.width / (points.size - 1)
    val line = Path()
    points.forEachIndexed { index, point ->
      val x = index * stepX
      val y = size.height - ((point.amountMinorUnits - minAmount).toFloat() / range) * size.height
      if (index == 0) line.moveTo(x, y) else line.lineTo(x, y)
    }
    val fill =
      Path().apply {
        addPath(line)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
      }
    drawPath(fill, color.copy(alpha = 0.12f))
    drawPath(line, color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
  }
}

/** A labelled single-series trend. Bars start at zero; axes are intentionally absent. */
@Composable
fun TrendChart(
  points: List<TrendPoint>,
  summary: String,
  modifier: Modifier = Modifier,
  startAtZero: Boolean = true,
) {
  val producer = androidx.compose.runtime.remember { CartesianChartModelProducer() }
  val hidden = LocalPrivacy.current
  val chartDescription = if (hidden) stringResource(R.string.amounts_hidden) else summary
  val minY =
    if (startAtZero) 0.0
    else points.minOfOrNull { it.amountMinorUnits.toDouble() } ?: 0.0
  androidx.compose.runtime.LaunchedEffect(points) {
    producer.runTransaction {
      lineSeries { series(points.map { it.amountMinorUnits }) }
    }
  }
  CartesianChartHost(
    chart =
      rememberCartesianChart(
        rememberLineCartesianLayer(
          rangeProvider = CartesianLayerRangeProvider.fixed(minY = minY)
        )
      ),
    modelProducer = producer,
    modifier = modifier.fillMaxWidth().height(150.dp).semantics {
      contentDescription = chartDescription
    },
    animationSpec = ChiuMotion.chart(),
    animateIn = false,
  )
}

/** Ranked category row: proportional bar, name, amount. */
@Composable
fun CategoryBarRow(
  name: String,
  amountMinorUnits: Long,
  currency: Currency,
  fraction: Float,
  modifier: Modifier = Modifier,
  color: Color = MaterialTheme.colorScheme.primary,
  onClick: (() -> Unit)? = null,
) {
  val animated by
    animateFloatAsState(targetValue = fraction.coerceIn(0f, 1f), animationSpec = ChiuMotion.chart())
  val interactive = onClick != null
  Column(
    modifier =
      modifier.fillMaxWidth().then(
        if (interactive) Modifier.heightIn(min = 48.dp) else Modifier
      ).then(
        if (onClick == null) Modifier
        else Modifier.clickable(onClick = onClick)
      ),
    verticalArrangement =
      if (interactive) Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
      else Arrangement.spacedBy(4.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = name,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Spacer(Modifier.width(12.dp))
      AmountText(
        amountMinorUnits = amountMinorUnits,
        currency = currency,
        style = MaterialTheme.typography.bodyMedium,
      )
    }
    Box(
      modifier =
        Modifier.fillMaxWidth().height(6.dp).background(
          MaterialTheme.colorScheme.surfaceVariant,
          RoundedCornerShape(3.dp),
        )
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth(animated).height(6.dp).background(color, RoundedCornerShape(3.dp))
      )
    }
  }
}

@Composable
fun EmptyChart(
  title: String,
  body: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Column(
    modifier = modifier.fillMaxWidth().padding(vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = body,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (actionLabel != null && onAction != null) {
      androidx.compose.material3.TextButton(onClick = onAction) { Text(actionLabel) }
    }
  }
}

data class DataTableRow(val label: String, val amountMinorUnits: Long)

/** The accessible data-table equivalent of a chart; amounts stay inside AmountText. */
@Composable
fun DataTable(
  rows: List<DataTableRow>,
  currency: Currency,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
    rows.forEach { row ->
      Row(Modifier.fillMaxWidth()) {
        Text(
          text = row.label,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
        AmountText(
          amountMinorUnits = row.amountMinorUnits,
          currency = currency,
          style = MaterialTheme.typography.bodySmall,
        )
      }
    }
  }
}

