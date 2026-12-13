package com.chiu.finance.domain.export

/** Platform-free contract for writing a CSV export to a user-selected document. */
interface DataExporter {
  suspend fun exportCsv(uri: String)
}
