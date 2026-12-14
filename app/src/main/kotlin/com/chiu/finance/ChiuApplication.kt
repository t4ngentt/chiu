package com.chiu.finance

import android.app.Application
import com.chiu.finance.core.logging.CrashLogger
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ChiuApplication : Application() {
  override fun onCreate() {
    super.onCreate()
    CrashLogger.install(this)
  }
}
