package com.chiu.finance.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.chiu.finance.R
import com.chiu.finance.ui.security.ChiuDropdownMenu

/**
 * Month-day picker shared by onboarding card/loan terms and bill editors. A blank value keeps
 * the field label visible; selecting a day updates the stored "1".."31" value.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayOfMonthPicker(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  label: String? = null,
  isError: Boolean = false,
) {
  var expanded by rememberSaveable { mutableStateOf(false) }
  val day = value.toIntOrNull()?.takeIf { it in 1..31 }
  val tagKey = label ?: "unlabelled"
  val display =
    when {
      label == null ->
        when {
          day == null -> stringResource(R.string.bills_choose_day)
          value == "31" -> stringResource(R.string.bills_last_day)
          else -> stringResource(R.string.bills_day_selected, value)
        }
      day == null -> label
      else -> stringResource(R.string.picker_day_with_label, label, day)
    }
  Box(modifier = modifier) {
    OutlinedButton(
      onClick = { expanded = true },
      modifier = Modifier.fillMaxWidth().testTag("day-picker-$tagKey"),
      colors =
        if (isError) {
          ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error,
          )
        } else {
          ButtonDefaults.outlinedButtonColors()
        },
    ) {
      Text(
        text = display,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
    ChiuDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      (1..30).forEach { choice ->
        androidx.compose.material3.DropdownMenuItem(
          text = { Text(choice.toString()) },
          onClick = {
            onValueChange(choice.toString())
            expanded = false
          },
        )
      }
      androidx.compose.material3.DropdownMenuItem(
        text = {
          Text(
            if (label == null) stringResource(R.string.bills_last_day) else "31",
          )
        },
        onClick = {
          onValueChange("31")
          expanded = false
        },
      )
    }
  }
}
