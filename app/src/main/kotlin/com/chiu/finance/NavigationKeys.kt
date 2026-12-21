package com.chiu.finance

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Home : NavKey

@Serializable data object Accounts : NavKey

@Serializable data object Settings : NavKey

@Serializable data object Transactions : NavKey

@Serializable data object Budgets : NavKey

@Serializable data class Calendar(val year: Int? = null, val month: Int? = null) : NavKey

@Serializable data object Flow : NavKey

@Serializable data object Compare : NavKey

@Serializable data object NetWorth : NavKey

@Serializable data object Bills : NavKey

@Serializable data class Ledger(val accountId: String) : NavKey

@Serializable data object CategorySettings : NavKey

@Serializable data object TagSettings : NavKey
