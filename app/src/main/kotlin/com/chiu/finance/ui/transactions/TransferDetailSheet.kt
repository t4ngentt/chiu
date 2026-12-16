package com.chiu.finance.ui.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chiu.finance.R
import com.chiu.finance.core.ui.AmountText
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.account.isTransferLeg
import com.chiu.finance.ui.security.ChiuModalBottomSheet
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.launch

/**
 * One read-only transfer sheet shared by Transactions, Calendar and Ledger rows. Deleting a
 * transfer removes both legs atomically in the database via [onDelete].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferDetailSheet(
  legs: List<Transaction>,
  accounts: List<Account>,
  onDismiss: () -> Unit,
  onDelete: (String) -> Unit,
) {
  val transferLegs = legs.filter { it.isTransferLeg }
  val outLeg = transferLegs.firstOrNull { it.type == TransactionType.TRANSFER_OUT }
  val inLeg = transferLegs.firstOrNull { it.type == TransactionType.TRANSFER_IN }
  val from = outLeg?.let { leg -> accounts.firstOrNull { it.id == leg.accountId } }
  val to = inLeg?.let { leg -> accounts.firstOrNull { it.id == leg.accountId } }
  val groupId = outLeg?.transferGroupId
  if (outLeg == null || inLeg == null || from == null || to == null || groupId == null) return
  val scope = rememberCoroutineScope()
  val sheetState =
    androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ChiuModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp)
          .padding(bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = stringResource(R.string.transfer_details_title),
        style = MaterialTheme.typography.headlineSmall,
      )
      AmountText(
        amountMinorUnits = outLeg.amountMinorUnits,
        currency = from.currency,
        style = MaterialTheme.typography.headlineMedium,
      )
      TransferDetailRow(stringResource(R.string.transfer_from), from.name)
      TransferDetailRow(stringResource(R.string.transfer_to), to.name)
      TransferDetailRow(
        stringResource(R.string.transaction_date),
        outLeg.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)),
      )
      if (!outLeg.note.isNullOrBlank()) {
        TransferDetailRow(stringResource(R.string.note_optional), outLeg.note)
      }
      Text(
        text = stringResource(R.string.transfer_read_only_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Button(
        onClick = {
          scope.launch {
            runCatching { sheetState.hide() }
            onDismiss()
            onDelete(groupId)
          }
        },
        modifier = Modifier.fillMaxWidth(),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
      ) {
        Text(stringResource(R.string.delete_transfer))
      }
    }
  }
}

@Composable
private fun TransferDetailRow(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(text = value, style = MaterialTheme.typography.bodyMedium)
  }
}
