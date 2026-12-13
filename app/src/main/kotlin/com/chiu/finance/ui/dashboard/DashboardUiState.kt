package com.chiu.finance.ui.dashboard

import com.chiu.finance.domain.dues.UpcomingDues
import com.chiu.finance.domain.report.CurrencyReport
import com.chiu.finance.domain.report.DashboardReport
import com.chiu.finance.domain.report.FlowReport
import com.chiu.finance.domain.report.NetWorthReport

enum class DashboardRange {
  MONTH,
  YEAR,
  CUSTOM,
}

sealed interface DashboardUiState {
  data object Loading : DashboardUiState

  data object Empty : DashboardUiState

  data class Content(
    val report: DashboardReport,
    val selected: CurrencyReport,
    val flow: FlowReport,
    val dues: UpcomingDues? = null,
    val netWorth: NetWorthReport,
  ) : DashboardUiState

  data object Error : DashboardUiState
}
