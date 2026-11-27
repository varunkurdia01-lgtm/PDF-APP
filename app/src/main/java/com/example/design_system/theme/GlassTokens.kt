/*
 * Liquid Glass Design System Integration
 *
 * Uses Vitro (io.github.itshedimisawi:vitro:0.1.0), licensed under the Apache License, Version 2.0.
 * Copyright Hedi Missaoui (https://github.com/itshedimisawi/vitro)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 */
package com.example.design_system.theme

import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import io.github.itshedimisawi.vitro.Glass
import io.github.itshedimisawi.vitro.GlassAppearance
import io.github.itshedimisawi.vitro.GlassBackdrop

@Immutable
data class StudioGlassConfig(
  val isDarkTheme: Boolean = false,
  val reduceTransparency: Boolean = false,
  val highContrast: Boolean = false,
) {
  val isFullAgslShaderSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

  val useLiquidGlass: Boolean
    get() = !reduceTransparency

  val engineStatusLabel: String
    get() = when {
      reduceTransparency -> "Solid High-Legibility Mode (Reduce Transparency On)"
      isFullAgslShaderSupported -> "Vitro 0.1.0 • Real-Time AGSL Liquid Glass (API ${Build.VERSION.SDK_INT})"
      else -> "Vitro 0.1.0 • Snapshot Glass Fallback (API ${Build.VERSION.SDK_INT})"
    }
}

enum class StudioGlassStyle {
  REGULAR,
  REGULAR_INTERACTIVE,
  CLEAR,
  TINTED_ACCENT,
  SHEET,
}

object StudioGlassMaterials {
  fun resolve(
    style: StudioGlassStyle,
    isDarkTheme: Boolean,
    accentTint: Color,
  ): Glass {
    val appearance = if (isDarkTheme) GlassAppearance.Dark else GlassAppearance.Light
    return when (style) {
      StudioGlassStyle.REGULAR ->
        Glass.Regular.copy(appearance = appearance)

      StudioGlassStyle.REGULAR_INTERACTIVE ->
        Glass.Regular.copy(appearance = appearance).interactive(true)

      StudioGlassStyle.CLEAR ->
        Glass.Clear.copy(appearance = appearance).dimmed(if (isDarkTheme) 0.18f else 0.08f)

      StudioGlassStyle.TINTED_ACCENT ->
        Glass.Regular
          .copy(appearance = appearance)
          .tint(accentTint.copy(alpha = if (isDarkTheme) 0.28f else 0.18f))
          .interactive(true)

      StudioGlassStyle.SHEET ->
        Glass.Regular
          .copy(appearance = appearance)
          .dimmed(if (isDarkTheme) 0.24f else 0.10f)
    }
  }
}

val LocalStudioGlassConfig = compositionLocalOf { StudioGlassConfig() }

val LocalStudioBackdrop = compositionLocalOf<GlassBackdrop?> { null }
