package com.chiu.finance.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.chiu.finance.domain.account.AccountType

/** One icon family (Rounded), one meaning per icon. */
object ChiuIcons {

  fun category(icon: String?): ImageVector =
    when (icon) {
      "food" -> Icons.Rounded.Restaurant
      "groceries" -> Icons.Rounded.LocalGroceryStore
      "coffee" -> Icons.Rounded.LocalCafe
      "dining" -> Icons.Rounded.LunchDining
      "home" -> Icons.Rounded.Home
      "rent" -> Icons.Rounded.Key
      "transport" -> Icons.Rounded.DirectionsCar
      "fuel" -> Icons.Rounded.LocalGasStation
      "flight" -> Icons.Rounded.Flight
      "shopping" -> Icons.Rounded.ShoppingBag
      "clothing" -> Icons.Rounded.Checkroom
      "bills" -> Icons.Rounded.ReceiptLong
      "utilities" -> Icons.Rounded.Bolt
      "phone" -> Icons.Rounded.Phone
      "internet" -> Icons.Rounded.Wifi
      "health" -> Icons.Rounded.Favorite
      "fitness" -> Icons.Rounded.FitnessCenter
      "pharmacy" -> Icons.Rounded.LocalPharmacy
      "entertainment" -> Icons.Rounded.Movie
      "play" -> Icons.Rounded.Movie
      "music" -> Icons.Rounded.MusicNote
      "games" -> Icons.Rounded.SportsEsports
      "education" -> Icons.Rounded.School
      "books" -> Icons.Rounded.MenuBook
      "work" -> Icons.Rounded.Work
      "salary" -> Icons.Rounded.Payments
      "freelance" -> Icons.Rounded.BusinessCenter
      "interest" -> Icons.Rounded.TrendingUp
      "gift" -> Icons.Rounded.CardGiftcard
      "savings" -> Icons.Rounded.Savings
      "pets" -> Icons.Rounded.Pets
      "kids" -> Icons.Rounded.ChildCare
      "travel" -> Icons.Rounded.FlightTakeoff
      "insurance" -> Icons.Rounded.Shield
      "tax" -> Icons.Rounded.AccountBalance
      "fees" -> Icons.Rounded.Percent
      "subscriptions" -> Icons.Rounded.Subscriptions
      "charity" -> Icons.Rounded.VolunteerActivism
      "repairs" -> Icons.Rounded.Build
      "personal_care" -> Icons.Rounded.ContentCut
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

  val expense: ImageVector = Icons.Rounded.RemoveCircleOutline
  val income: ImageVector = Icons.Rounded.AddCircleOutline
  val check: ImageVector = Icons.Rounded.Check
  val transfer: ImageVector = Icons.Rounded.SwapHoriz
  val accounts: ImageVector = Icons.Rounded.AccountBalanceWallet
  val home: ImageVector = Icons.Rounded.Home
  val transactions: ImageVector = Icons.Rounded.ReceiptLong
  val plan: ImageVector = Icons.Rounded.DonutLarge
  val bills: ImageVector = Icons.Rounded.EventRepeat
  val calendar: ImageVector = Icons.Rounded.CalendarMonth
  val back: ImageVector = Icons.AutoMirrored.Rounded.ArrowBack
  val add: ImageVector = Icons.Rounded.Add
  val edit: ImageVector = Icons.Rounded.Edit
  val settings: ImageVector = Icons.Rounded.Settings
  val more: ImageVector = Icons.Rounded.MoreVert
  val search: ImageVector = Icons.Rounded.Search
  val filter: ImageVector = Icons.Rounded.FilterList
  val checklist: ImageVector = Icons.Rounded.Checklist
  val up: ImageVector = Icons.Rounded.KeyboardArrowUp
  val down: ImageVector = Icons.Rounded.KeyboardArrowDown
  val visibility: ImageVector = Icons.Rounded.Visibility
  val visibilityOff: ImageVector = Icons.Rounded.VisibilityOff
  val chevronLeft: ImageVector = Icons.Rounded.ChevronLeft
  val chevronRight: ImageVector = Icons.Rounded.ChevronRight
  val errorOutline: ImageVector = Icons.Rounded.ErrorOutline
  val calculator: ImageVector = Icons.Rounded.Calculate
  val backspace: ImageVector = Icons.AutoMirrored.Rounded.Backspace
  val close: ImageVector = Icons.Rounded.Close
  val attachment: ImageVector = Icons.Rounded.AttachFile
  val image: ImageVector = Icons.Rounded.Image
  val document: ImageVector = Icons.Rounded.Description
}
