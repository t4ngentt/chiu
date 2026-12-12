package com.chiu.finance.testing

import com.chiu.finance.domain.preferences.LocalDataRepository

class FakeLocalDataRepository : LocalDataRepository {

  var deleteCalls = 0
  var fail = false

  override suspend fun deleteAll() {
    deleteCalls += 1
    if (fail) error("delete failed")
  }
}
