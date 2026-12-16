package com.chiu.finance.core.ui

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.chiu.finance.R
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.ui.motion.ChiuMotion

/** What [AmountText] should render, decided without any Compose or Android dependency. */
data class AmountTextContent(val text: String, val blurred: Boolean)

/**
 * Resolves display text and blur for an amount.
 *
 * Privacy mode must never make the value disappear from accessibility while still being
 * readable on screen, and it must not leak on API levels without Compose blur (26-30).
 * On those versions the value is masked instead.
 */
fun amountTextContent(
  amountMinorUnits: Long,
  currency: Currency,
  showMinorUnits: Boolean,
  hidden: Boolean,
  supportsBlur: Boolean,
  grouping: Grouping = currency.defaultGrouping,
): AmountTextContent {
  val formatted = MoneyFormatter.format(amountMinorUnits, currency, showMinorUnits, grouping)
  return when {
    !hidden -> AmountTextContent(formatted, blurred = false)
    supportsBlur -> AmountTextContent(formatted, blurred = true)
    else -> AmountTextContent("${currency.symbol}••••••", blurred = false)
  }
}

/**
 * A fixed 8dp blur is not enough for a 36sp hero amount, especially at 200% font scale.
 * Scale the radius with the rendered type size, with a floor and a cap.
 */
fun amountBlurRadius(fontSizeSp: Float, fontScale: Float): Float =
  (fontSizeSp * fontScale * 0.4f).coerceIn(8f, 32f)

/** Canvas-only money cannot be blurred; privacy mode replaces it with this mask. */
fun maskedAmountLabel(currency: Currency): String = "${currency.symbol}••••"

/**
 * Privacy hide must land on the same frame; only reveal may ease in. This pure helper keeps
 * the hide path independent of animation progress so tests can pin it.
 */
fun amountBlurRadiusAt(targetRadius: Float, hidden: Boolean, revealProgress: Float): Float =
  if (hidden) targetRadius else targetRadius * (1f - revealProgress.coerceIn(0f, 1f))

/**
 * Privacy reveal may ease in only when the value was genuinely hidden before. A visible amount
 * composed for the first time (screen entry, lazy row scroll, sheet open) must stay sharp.
 */
fun shouldAnimateAmountReveal(wasHidden: Boolean, hidden: Boolean): Boolean =
  wasHidden && !hidden

/** Test-visible blur state for [AmountText]; ignored by accessibility services. */
val AmountBlurred = SemanticsPropertyKey<Boolean>("AmountBlurred")

/**
 * The only component allowed to render money. It delegates formatting to
 * [MoneyFormatter] and hides the value in privacy mode.
 */
@Composable
fun AmountText(
  amountMinorUnits: Long,
  currency: Currency,
  modifier: Modifier = Modifier,
  showMinorUnits: Boolean = false,
  hidden: Boolean = LocalPrivacy.current,
  grouping: Grouping = effectiveGrouping(currency, LocalGrouping.current),
  style: TextStyle = LocalTextStyle.current,
  color: Color = Color.Unspecified,
) {
  val content =
    remember(amountMinorUnits, currency, showMinorUnits, hidden, grouping) {
      amountTextContent(
        amountMinorUnits = amountMinorUnits,
        currency = currency,
        showMinorUnits = showMinorUnits,
        hidden = hidden,
        supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
        grouping = grouping,
      )
    }
  val hiddenDescription = stringResource(R.string.amount_hidden)
  // Starts at the target on first composition, so a cold start with privacy on is
  // blurred immediately. Hiding snaps in the same frame; only a real hidden -> visible
  // transition may fade in. Visible amounts are never blurred on first composition or scroll.
  val density = LocalDensity.current
  val baseFontSizeSp = if (style.fontSize.isSpecified) style.fontSize.value else 16f
  val targetRadius = amountBlurRadius(baseFontSizeSp, density.fontScale)
  val reveal = remember { Animatable(if (content.blurred) 0f else 1f) }
  var wasHidden by remember { mutableStateOf(content.blurred) }
  LaunchedEffect(content.blurred) {
    when {
      shouldAnimateAmountReveal(wasHidden, content.blurred) -> {
        reveal.snapTo(0f)
        reveal.animateTo(1f, animationSpec = ChiuMotion.micro())
      }
      content.blurred -> reveal.snapTo(0f)
      else -> reveal.snapTo(1f)
    }
    wasHidden = content.blurred
  }
  val blurRadius =
    amountBlurRadiusAt(
      targetRadius = targetRadius,
      hidden = content.blurred,
      revealProgress = reveal.value,
    )
  val blur =
    if (blurRadius > 0.01f) {
      Modifier.blur(blurRadius.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
    } else {
      Modifier
    }
  val isBlurred = blurRadius > 0.01f
  val semantics =
    if (hidden) {
      Modifier.clearAndSetSemantics {
        contentDescription = hiddenDescription
        this[AmountBlurred] = isBlurred
      }
    } else {
      Modifier.semantics { this[AmountBlurred] = isBlurred }
    }
  val minFontSize = amountFitMinFontSize(baseFontSizeSp)

  Text(
    text = content.text,
    modifier = modifier.then(blur).then(semantics),
    style = style,
    color = color,
    maxLines = 2,
    softWrap = true,
    autoSize =
      TextAutoSize.StepBased(
        minFontSize = minFontSize.sp,
        maxFontSize = baseFontSizeSp.sp,
        stepSize = 0.5.sp,
      ),
  )
}

@Preview(showBackground = true)
@Composable
fun AmountTextVisiblePreview() {
  MaterialTheme {
    AmountText(1_23_45_600, Currencies.INR, showMinorUnits = true, hidden = false)
  }
}

@Preview(showBackground = true)
@Composable
fun AmountTextHiddenPreview() {
  MaterialTheme { AmountText(1_23_45_600, Currencies.INR, showMinorUnits = true, hidden = true) }
}

@Preview(showBackground = true)
@Composable
fun AmountTextUsdPreview() {
  MaterialTheme {
    AmountText(1_23_456_789, Currencies.USD, showMinorUnits = true, hidden = false)
  }
}

@Preview(name = "Large blur", widthDp = 400, heightDp = 200, showBackground = true, fontScale = 2f)
@Composable
fun AmountTextLargeBlurPreview() {
  MaterialTheme {
    AmountText(
      amountMinorUnits = 1_23_456_78,
      currency = Currencies.INR,
      showMinorUnits = true,
      hidden = true,
      style = MaterialTheme.typography.displaySmall,
    )
  }
}

@Preview(
  name = "Blur edges",
  widthDp = 600,
  heightDp = 320,
  showBackground = true,
  fontScale = 2f,
)
@Composable
fun AmountTextBlurEdgePreview() {
  MaterialTheme {
    Box(
      modifier = Modifier.fillMaxSize().padding(80.dp),
      contentAlignment = Alignment.Center,
    ) {
      AmountText(
        amountMinorUnits = 1_23_456_78,
        currency = Currencies.INR,
        showMinorUnits = true,
        hidden = true,
        style = MaterialTheme.typography.displaySmall,
      )
    }
  }
}
