package com.chiu.finance.domain.preferences

/** How the app resolves light and dark. Null means "follow the system" until chosen. */
enum class ThemeMode {
  LIGHT,
  SYSTEM,
  DARK,
}

fun ThemeMode?.isDark(systemDark: Boolean): Boolean =
  when (this) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM, null -> systemDark
  }
