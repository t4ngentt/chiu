package com.chiu.finance.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.chiu.finance.domain.account.AccountType

/** One icon family (Rounded), one meaning per icon. */
object ChiuIcons {

  fun category(icon: String?): ImageVector =
    when (icon) {
      "food" -> Icons.Rounded.Restaurant
      "home" -> Icons.Rounded.Home
      "transport" -> Icons.Rounded.DirectionsCar
      "shopping" -> Icons.Rounded.ShoppingBag
      "bills" -> Icons.Rounded.ReceiptLong
      "health" -> Icons.Rounded.Favorite
      "play" -> Icons.Rounded.Movie
      "education" -> Icons.Rounded.School
      "salary" -> Icons.Rounded.Payments
      "freelance" -> Icons.Rounded.Work
      "interest" -> Icons.Rounded.TrendingUp
      "gift" -> Icons.Rounded.CardGiftcard
      "transfer" -> Icons.Rounded.SwapHoriz
      else -> Icons.Rounded.Category
    }

  fun account(type: AccountType): ImageVector =
    when (type) {
      AccountType.BANK -> Icons.Rounded.AccountBalance
      AccountType.CASH -> Icons.Rounded.Payments
      AccountType.WALLET -> Icons.Rounded.AccountBalanceWallet
      AccountType.CREDIT_CARD -> Icons.Rounded.CreditCard
      AccountType.LOAN -> Icons.Rounded.RequestQuote
    }

  val expense: ImageVector = Icons.Rounded.ArrowOutward
  val income: ImageVector = Icons.Rounded.ArrowDownward
  val check: ImageVector = Icons.Rounded.Check
  val transfer: ImageVector = Icons.Rounded.SwapHoriz
  val accounts: ImageVector = Icons.Rounded.AccountBalanceWallet
  val home: ImageVector = Icons.Rounded.Home
  val transactions: ImageVector = Icons.Rounded.ReceiptLong
  val budgets: ImageVector = Icons.Rounded.DonutLarge
  val calendar: ImageVector = Icons.Rounded.CalendarMonth
}
