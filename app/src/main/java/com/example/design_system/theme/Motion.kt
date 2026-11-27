package com.example.design_system.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntOffset

object StudioMotion {
  fun <T> tactileSpring(): SpringSpec<T> = spring(
    dampingRatio = 0.78f,
    stiffness = Spring.StiffnessMediumLow,
  )

  fun <T> glassTabSpring(): SpringSpec<T> = spring(
    dampingRatio = 0.82f,
    stiffness = Spring.StiffnessMedium,
  )

  fun <T> sheetSpring(): SpringSpec<T> = spring(
    dampingRatio = 0.86f,
    stiffness = Spring.StiffnessMediumLow,
  )

  fun navFadeSpec(): TweenSpec<Float> = tween(durationMillis = 220)

  fun navSlideSpec(): TweenSpec<IntOffset> = tween(durationMillis = 260)
}
