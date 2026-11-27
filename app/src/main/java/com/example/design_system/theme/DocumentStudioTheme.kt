package com.example.design_system.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.example.core.model.AppPreferences
import com.example.core.model.AppThemeMode
import io.github.itshedimisawi.vitro.LocalGlassDarkTheme

private fun buildLightColorScheme(highContrast: Boolean) = lightColorScheme(
  primary = StudioColors.AccentSapphire,
  onPrimary = Color.White,
  primaryContainer = StudioColors.AccentSapphireContainerLight,
  onPrimaryContainer = Color(0xFF002B73),
  secondary = StudioColors.AccentIndigo,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFECEEFF),
  onSecondaryContainer = Color(0xFF1A2070),
  tertiary = StudioColors.AccentEmerald,
  onTertiary = Color.White,
  background = StudioColors.LightCanvas,
  onBackground = if (highContrast) StudioColors.LightHighContrastInk else StudioColors.LightInkPrimary,
  surface = StudioColors.LightSurface,
  onSurface = if (highContrast) StudioColors.LightHighContrastInk else StudioColors.LightInkPrimary,
  surfaceVariant = StudioColors.LightSurfaceSecondary,
  onSurfaceVariant = if (highContrast) StudioColors.LightInkPrimary else StudioColors.LightInkSecondary,
  outline = if (highContrast) StudioColors.LightHighContrastOutline else StudioColors.LightOutline,
  outlineVariant = if (highContrast) StudioColors.LightOutline else StudioColors.LightOutlineSubtle,
  error = StudioColors.AccentRose,
  onError = Color.White,
)

private fun buildDarkColorScheme(highContrast: Boolean) = darkColorScheme(
  primary = StudioColors.AccentSapphireLight,
  onPrimary = Color(0xFF031936),
  primaryContainer = StudioColors.AccentSapphireContainerDark,
  onPrimaryContainer = Color(0xFFD6E7FF),
  secondary = Color(0xFF9CA4FF),
  onSecondary = Color(0xFF10154A),
  secondaryContainer = Color(0xFF202552),
  onSecondaryContainer = Color(0xFFE0E2FF),
  tertiary = Color(0xFF3FD6A0),
  onTertiary = Color(0xFF022B1D),
  background = StudioColors.DarkCanvas,
  onBackground = if (highContrast) StudioColors.DarkHighContrastInk else StudioColors.DarkInkPrimary,
  surface = StudioColors.DarkSurface,
  onSurface = if (highContrast) StudioColors.DarkHighContrastInk else StudioColors.DarkInkPrimary,
  surfaceVariant = StudioColors.DarkSurfaceSecondary,
  onSurfaceVariant = if (highContrast) StudioColors.DarkInkPrimary else StudioColors.DarkInkSecondary,
  outline = if (highContrast) StudioColors.DarkHighContrastOutline else StudioColors.DarkOutline,
  outlineVariant = if (highContrast) StudioColors.DarkOutline else StudioColors.DarkOutlineSubtle,
  error = Color(0xFFFF6B8A),
  onError = Color(0xFF3B0411),
)

@Composable
fun DocumentStudioTheme(
  preferences: AppPreferences = AppPreferences(),
  content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val isDark = when (preferences.themeMode) {
    AppThemeMode.SYSTEM -> systemDark
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK -> true
  }

  val colorScheme = remember(isDark, preferences.highContrast) {
    if (isDark) buildDarkColorScheme(preferences.highContrast)
    else buildLightColorScheme(preferences.highContrast)
  }

  val glassConfig = remember(isDark, preferences.reduceTransparency, preferences.highContrast) {
    StudioGlassConfig(
      isDarkTheme = isDark,
      reduceTransparency = preferences.reduceTransparency,
      highContrast = preferences.highContrast,
    )
  }

  CompositionLocalProvider(
    LocalStudioGlassConfig provides glassConfig,
    LocalGlassDarkTheme provides isDark,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = StudioTypography,
      shapes = StudioShapes.MaterialShapes,
      content = content,
    )
  }
}
