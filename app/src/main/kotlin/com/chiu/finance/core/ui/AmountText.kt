package com.chiu.finance.core.ui

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chiu.finance.R
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.core.money.MoneyFormatter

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
  val privacy =
    if (hidden) {
      Modifier.clearAndSetSemantics { contentDescription = hiddenDescription }
    } else {
      Modifier
    }
  // Starts at the target on first composition, so a cold start with privacy on is
  // blurred immediately; only later changes animate.
  val blurRadius by
    animateFloatAsState(
      targetValue = if (content.blurred) 8f else 0f,
      animationSpec = tween(durationMillis = 180),
      label = "amountBlur",
    )
  val blur = if (blurRadius > 0.01f) Modifier.blur(blurRadius.dp) else Modifier

  Text(
    text = content.text,
    modifier = modifier.then(privacy).then(blur),
    style = style,
    color = color,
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
