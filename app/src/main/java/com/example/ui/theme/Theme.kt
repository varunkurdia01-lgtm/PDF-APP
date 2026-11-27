package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.example.core.model.AppPreferences
import com.example.core.model.AppThemeMode
import com.example.design_system.theme.DocumentStudioTheme

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  DocumentStudioTheme(
    preferences = AppPreferences(
      themeMode = if (darkTheme) AppThemeMode.DARK else AppThemeMode.LIGHT,
    ),
    content = content,
  )
}
