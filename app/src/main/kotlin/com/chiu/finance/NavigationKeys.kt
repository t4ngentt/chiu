package com.chiu.finance

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Home : NavKey

@Serializable data object Accounts : NavKey

@Serializable data object Settings : NavKey

@Serializable data object Transactions : NavKey

@Serializable data object Budgets : NavKey

@Serializable data object Calendar : NavKey

@Serializable data object Flow : NavKey

@Serializable data class Ledger(val accountId: String) : NavKey

@Serializable data object CategorySettings : NavKey
