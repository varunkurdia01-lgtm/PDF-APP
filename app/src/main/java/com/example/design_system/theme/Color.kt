package com.example.design_system.theme

import androidx.compose.ui.graphics.Color

object StudioColors {
  // Light Palette — Clean Alabaster & Sophisticated Ink
  val LightCanvas = Color(0xFFF4F6FA)
  val LightCanvasSubtle = Color(0xFFEBF0F7)
  val LightSurface = Color(0xFFFFFFFF)
  val LightSurfaceSecondary = Color(0xFFF7F9FC)
  val LightSurfaceElevated = Color(0xFFFFFFFF)
  val LightInkPrimary = Color(0xFF0B0E14)
  val LightInkSecondary = Color(0xFF475061)
  val LightInkTertiary = Color(0xFF6B7689)
  val LightOutline = Color(0xFFDCE2EC)
  val LightOutlineSubtle = Color(0xFFE8ECF3)

  // Light High Contrast Overrides
  val LightHighContrastInk = Color(0xFF000000)
  val LightHighContrastOutline = Color(0xFF8C97AB)

  // Dark Palette — Deep Obsidian & Luminous Porcelain
  val DarkCanvas = Color(0xFF0A0C12)
  val DarkCanvasSubtle = Color(0xFF10141F)
  val DarkSurface = Color(0xFF141824)
  val DarkSurfaceSecondary = Color(0xFF1B2030)
  val DarkSurfaceElevated = Color(0xFF1F2536)
  val DarkInkPrimary = Color(0xFFF5F7FB)
  val DarkInkSecondary = Color(0xFFA7B1C4)
  val DarkInkTertiary = Color(0xFF7B869C)
  val DarkOutline = Color(0xFF2B3347)
  val DarkOutlineSubtle = Color(0xFF212738)

  // Dark High Contrast Overrides
  val DarkHighContrastInk = Color(0xFFFFFFFF)
  val DarkHighContrastOutline = Color(0xFF687591)

  // Restrained Accent Palette (iOS-inspired precision sapphire & tonal accents)
  val AccentSapphire = Color(0xFF0A66FF)
  val AccentSapphireLight = Color(0xFF4DA3FF)
  val AccentSapphireContainerLight = Color(0xFFE7F0FF)
  val AccentSapphireContainerDark = Color(0xFF142A4F)

  val AccentIndigo = Color(0xFF4F5BFF)
  val AccentEmerald = Color(0xFF0E9F6E)
  val AccentAmber = Color(0xFFD9820B)
  val AccentRose = Color(0xFFD9385A)
  val AccentSlate = Color(0xFF5A657A)

  // Ambient subtle backdrop orbs (used behind Liquid Glass surfaces so optical refraction is crisp)
  val LightAmbientOrbPrimary = Color(0xFFD6E6FF)
  val LightAmbientOrbSecondary = Color(0xFFE6E1FF)
  val LightAmbientOrbTertiary = Color(0xFFD7F2EC)

  val DarkAmbientOrbPrimary = Color(0xFF162B52)
  val DarkAmbientOrbSecondary = Color(0xFF241B47)
  val DarkAmbientOrbTertiary = Color(0xFF102E33)

  // Fallback & Specular Glass Tints
  val LightGlassTint = Color(0xA8FFFFFF)
  val LightGlassSolidFallback = Color(0xF5FFFFFF)
  val LightGlassRimTop = Color(0xE6FFFFFF)
  val LightGlassRimBottom = Color(0x45C5D2E8)

  val DarkGlassTint = Color(0x94161B29)
  val DarkGlassSolidFallback = Color(0xF5171C2B)
  val DarkGlassRimTop = Color(0x66FFFFFF)
  val DarkGlassRimBottom = Color(0x286B86C4)
}
