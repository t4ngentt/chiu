package com.chiu.finance.core.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.chiu.finance.R

import com.chiu.finance.ui.icons.ChiuIcons
/**
 * Whether money values are masked app-wide.
 *
 * Defaults to masked: a cold start, a preview, or any host that forgot to provide the
 * stored preference fails closed instead of flashing balances.
 */
val LocalPrivacy = staticCompositionLocalOf { true }

/** The app-wide hide/reveal action. A no-op outside the main shell. */
val LocalPrivacyToggle = staticCompositionLocalOf<() -> Unit> { {} }

/**
 * The one eye toggle used in the main top bars. The icon reflects the current state;
 * the content description names the action.
 */
@Composable
fun PrivacyToggleButton(
  modifier: Modifier = Modifier,
  hidden: Boolean = LocalPrivacy.current,
  onToggle: () -> Unit = LocalPrivacyToggle.current,
) {
  IconButton(onClick = onToggle, modifier = modifier) {
    Icon(
      imageVector = if (hidden) ChiuIcons.visibilityOff else ChiuIcons.visibility,
      contentDescription =
        stringResource(if (hidden) R.string.show_amounts else R.string.hide_amounts),
    )
  }
}
