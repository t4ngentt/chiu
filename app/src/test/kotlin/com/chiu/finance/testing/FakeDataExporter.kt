package com.chiu.finance.testing

import com.chiu.finance.domain.export.DataExporter

class FakeDataExporter : DataExporter {

  val exportedUris = mutableListOf<String>()
  var fail = false

  override suspend fun exportCsv(uri: String) {
    exportedUris += uri
    if (fail) error("Simulated export failure")
  }
}
