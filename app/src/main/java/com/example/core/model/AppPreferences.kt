package com.example.core.model

enum class AppThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

data class AppPreferences(
  val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
  val reduceTransparency: Boolean = false,
  val highContrast: Boolean = false,
  val defaultGridView: Boolean = false,
  val showSampleWorkspace: Boolean = true,
)
