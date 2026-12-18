package com.chiu.finance.ui.charts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiu.finance.R
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.core.ui.GeometryPrivacyMasked
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.core.ui.PrivacyGeometry
import com.chiu.finance.domain.report.TrendPoint
import com.chiu.finance.ui.motion.ChiuMotion
import com.chiu.finance.ui.theme.LocalChiuColors
import com.chiu.finance.ui.theme.moneySmall
import com.chiu.finance.ui.theme.sectionTitle
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import java.time.format.DateTimeFormatter
import java.util.Locale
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
        Text(text = title, style = MaterialTheme.typography.sectionTitle)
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
        style = MaterialTheme.typography.displayLarge,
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
          summary =
            pluralStringResource(
              R.plurals.sparkline_points_summary,
              sparkline.size,
              label,
              sparkline.size,
            ),
          modifier = Modifier.fillMaxWidth().height(52.dp),
          color = hero.heroAccent,
        )
      }
    }
  }
}

/** Neutral, shape-free placeholder used whenever privacy mode must hide chart geometry. */
@Composable
fun MaskedGeometryPlaceholder(modifier: Modifier = Modifier, description: String) {
  Box(
    modifier =
      modifier.background(LocalChiuColors.current.progressTrack, RoundedCornerShape(16.dp))
        .semantics {
          contentDescription = description
          this[GeometryPrivacyMasked] = true
        }
  )
}

/** A tiny trend cue; the exact values live in the surrounding text. */
@Composable
fun Sparkline(
  points: List<TrendPoint>,
  summary: String,
  modifier: Modifier = Modifier,
  color: Color = MaterialTheme.colorScheme.primary,
) {
  val hidden = LocalPrivacy.current
  val chartDescription = if (hidden) stringResource(R.string.amounts_hidden) else summary
  val neutral = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
  Canvas(
    modifier =
      modifier.semantics {
        contentDescription = chartDescription
        this[GeometryPrivacyMasked] = hidden
      }
  ) {
    if (hidden) {
      val y = size.height * 0.6f
      drawLine(
        color = neutral,
        start = Offset(0f, y),
        end = Offset(size.width, y),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
      )
      return@Canvas
    }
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
  val hidden = LocalPrivacy.current
  val chartDescription = if (hidden) stringResource(R.string.amounts_hidden) else summary
  if (hidden) {
    MaskedGeometryPlaceholder(
      modifier = modifier.fillMaxWidth().height(150.dp),
      description = chartDescription,
    )
  } else {
    val producer = androidx.compose.runtime.remember { CartesianChartModelProducer() }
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
        this[GeometryPrivacyMasked] = false
      },
      animationSpec = ChiuMotion.chart(),
      animateIn = false,
    )
  }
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
  val hidden = LocalPrivacy.current
  val animated by
    animateFloatAsState(
      targetValue = PrivacyGeometry.maskFraction(fraction, hidden),
      animationSpec = ChiuMotion.chart(),
    )
  val shownFraction = if (hidden) 0f else animated
  val interactive = onClick != null
  Column(
    modifier =
      modifier.fillMaxWidth()
        .semantics { this[GeometryPrivacyMasked] = hidden }
        .then(if (interactive) Modifier.heightIn(min = 48.dp) else Modifier)
        .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick)),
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
        style = MaterialTheme.typography.moneySmall,
      )
    }
    Box(
      modifier =
        Modifier.fillMaxWidth().height(6.dp).background(
          LocalChiuColors.current.progressTrack,
          RoundedCornerShape(3.dp),
        )
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth(shownFraction).height(6.dp).background(
            color,
            RoundedCornerShape(3.dp),
          )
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

/**
 * Expandable complete data table for a trend chart. Collapsed by default to keep the ledger
 * calm; expanded content lists every plotted point (and any supplied summary rows).
 */
@Composable
fun TrendDataDisclosure(
  points: List<TrendPoint>,
  currency: Currency,
  modifier: Modifier = Modifier,
  extraRows: List<DataTableRow> = emptyList(),
) {
  var expanded by rememberSaveable { mutableStateOf(false) }
  val formatter = remember { DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()) }
  val state = stringResource(if (expanded) R.string.expanded else R.string.collapsed)
  Column(modifier = modifier.fillMaxWidth()) {
    TextButton(
      onClick = { expanded = !expanded },
      modifier = Modifier.semantics { stateDescription = state },
    ) {
      Text(stringResource(R.string.flow_table_title))
    }
    AnimatedVisibility(
      visible = expanded,
      enter = expandVertically(ChiuMotion.inlineIn()) + fadeIn(ChiuMotion.micro()),
      exit = shrinkVertically(ChiuMotion.inlineOut()) + fadeOut(ChiuMotion.micro()),
    ) {
      DataTable(
        rows =
          extraRows +
            points.map { point ->
              DataTableRow(point.date.format(formatter), point.amountMinorUnits)
            },
        currency = currency,
      )
    }
  }
}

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

