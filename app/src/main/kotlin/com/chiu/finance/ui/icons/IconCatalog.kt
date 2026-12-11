package com.chiu.finance.ui.icons

import com.chiu.finance.R

/** One stable icon key and its localized label for the shared picker. */
data class IconChoice(val key: String, val labelRes: Int)

/** The 40-icon catalog shared by categories and tags. Keys are persisted, labels are not. */
val CategoryIconChoices: List<IconChoice> =
  listOf(
    IconChoice("food", R.string.icon_food),
    IconChoice("groceries", R.string.icon_groceries),
    IconChoice("coffee", R.string.icon_coffee),
    IconChoice("dining", R.string.icon_dining),
    IconChoice("home", R.string.icon_home),
    IconChoice("rent", R.string.icon_rent),
    IconChoice("transport", R.string.icon_transport),
    IconChoice("fuel", R.string.icon_fuel),
    IconChoice("flight", R.string.icon_flight),
    IconChoice("shopping", R.string.icon_shopping),
    IconChoice("clothing", R.string.icon_clothing),
    IconChoice("bills", R.string.icon_bills),
    IconChoice("utilities", R.string.icon_utilities),
    IconChoice("phone", R.string.icon_phone),
    IconChoice("internet", R.string.icon_internet),
    IconChoice("health", R.string.icon_health),
    IconChoice("fitness", R.string.icon_fitness),
    IconChoice("pharmacy", R.string.icon_pharmacy),
    IconChoice("entertainment", R.string.icon_entertainment),
    IconChoice("music", R.string.icon_music),
    IconChoice("games", R.string.icon_games),
    IconChoice("education", R.string.icon_education),
    IconChoice("books", R.string.icon_books),
    IconChoice("work", R.string.icon_work),
    IconChoice("salary", R.string.icon_salary),
    IconChoice("freelance", R.string.icon_freelance),
    IconChoice("interest", R.string.icon_interest),
    IconChoice("gift", R.string.icon_gift),
    IconChoice("savings", R.string.icon_savings),
    IconChoice("pets", R.string.icon_pets),
    IconChoice("kids", R.string.icon_kids),
    IconChoice("travel", R.string.icon_travel),
    IconChoice("insurance", R.string.icon_insurance),
    IconChoice("tax", R.string.icon_tax),
    IconChoice("fees", R.string.icon_fees),
    IconChoice("subscriptions", R.string.icon_subscriptions),
    IconChoice("charity", R.string.icon_charity),
    IconChoice("repairs", R.string.icon_repairs),
    IconChoice("personal_care", R.string.icon_personal_care),
    IconChoice("other", R.string.icon_other),
  )
