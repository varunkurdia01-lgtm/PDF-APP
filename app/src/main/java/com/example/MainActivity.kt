package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.model.AppPreferences
import com.example.core.model.AppThemeMode
import com.example.design_system.theme.DocumentStudioTheme
import com.example.ui.AppContainer

class MainActivity : ComponentActivity() {

  private val appContainer: AppContainer by lazy(LazyThreadSafetyMode.NONE) {
    AppContainer(applicationContext)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      val preferences by appContainer.preferencesRepository.preferences.collectAsStateWithLifecycle(
        initialValue = AppPreferences(),
      )
      val systemDark = isSystemInDarkTheme()
      val isDark = when (preferences.themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
      }

      DisposableEffect(isDark) {
        enableEdgeToEdge(
          statusBarStyle = SystemBarStyle.auto(
            lightScrim = Color.TRANSPARENT,
            darkScrim = Color.TRANSPARENT,
          ) { isDark },
          navigationBarStyle = SystemBarStyle.auto(
            lightScrim = Color.TRANSPARENT,
            darkScrim = Color.TRANSPARENT,
          ) { isDark },
        )
        onDispose {}
      }

      DocumentStudioTheme(preferences = preferences) {
        DocumentStudioApp(appContainer = appContainer)
      }
    }
  }
}
