package com.example.design_system.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.design_system.theme.LocalStudioGlassConfig
import com.example.design_system.theme.StudioGlassStyle
import com.example.design_system.theme.StudioMotion
import com.example.design_system.theme.StudioShapes
import com.example.design_system.theme.StudioSpacing
import com.example.navigation.TopLevelDestination
import io.github.itshedimisawi.vitro.glassEffectContainer

/**
 * Floating iOS 26-inspired Liquid Glass bottom navigation capsule paired with a detached
 * circular Scanner Studio glass action pill inside a single `glassEffectContainer` GPU pass.
 */
@Composable
fun AppGlassBottomBar(
  currentDestination: TopLevelDestination,
  onSelectDestination: (TopLevelDestination) -> Unit,
  onOpenScanner: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glassConfig = LocalStudioGlassConfig.current
  val containerModifier = modifier
    .fillMaxWidth()
    .navigationBarsPadding()
    .padding(horizontal = StudioSpacing.md, vertical = 10.dp)

  Box(
    modifier = containerModifier,
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier
        .widthIn(max = 520.dp)
        .fillMaxWidth()
        .let { if (glassConfig.useLiquidGlass) it.glassEffectContainer(spacing = 12.dp) else it },
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AppGlassSurface(
        modifier = Modifier
          .weight(1f)
          .height(StudioSpacing.FloatingBottomBarHeight)
          .testTag("glass_bottom_nav_bar"),
        shape = StudioShapes.BottomBar,
        style = StudioGlassStyle.REGULAR,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TopLevelDestination.entries.forEach { destination ->
            GlassNavItem(
              destination = destination,
              isSelected = destination == currentDestination,
              onClick = { onSelectDestination(destination) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      AppGlassScanFab(
        onClick = onOpenScanner,
        modifier = Modifier.testTag("floating_scan_action_button"),
      )
    }
  }
}

@Composable
private fun GlassNavItem(
  destination: TopLevelDestination,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by animateFloatAsState(
    targetValue = when {
      isPressed -> 0.92f
      isSelected -> 1.02f
      else -> 1f
    },
    animationSpec = StudioMotion.glassTabSpring(),
    label = "nav_item_scale",
  )

  val pillColor by animateColorAsState(
    targetValue = if (isSelected) {
      MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    } else {
      Color.Transparent
    },
    animationSpec = StudioMotion.glassTabSpring(),
    label = "nav_item_pill",
  )

  val contentColor by animateColorAsState(
    targetValue = if (isSelected) {
      MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.onSurfaceVariant
    },
    animationSpec = StudioMotion.glassTabSpring(),
    label = "nav_item_tint",
  )

  val label = stringResource(destination.labelRes())
  val icon = destination.iconVector(selected = isSelected)

  Box(
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .minimumInteractiveComponentSize()
      .height(56.dp)
      .clip(StudioShapes.BottomBar)
      .background(pillColor)
      .testTag("nav_tab_${destination.baseRoute}")
      .semantics {
        selected = isSelected
        contentDescription = label
      }
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(bounded = true),
        role = Role.Tab,
        onClick = onClick,
      ),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = label,
        color = contentColor,
        style = MaterialTheme.typography.labelMedium.copy(
          fontSize = 11.sp,
          fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AppGlassScanFab(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.90f else 1f,
    animationSpec = StudioMotion.tactileSpring(),
    label = "scan_fab_scale",
  )
  val cd = stringResource(R.string.action_scan_document)

  AppGlassSurface(
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .size(62.dp)
      .minimumInteractiveComponentSize()
      .semantics { contentDescription = cd }
      .clip(CircleShape)
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(bounded = true),
        role = Role.Button,
        onClick = onClick,
      ),
    shape = CircleShape,
    style = StudioGlassStyle.TINTED_ACCENT,
    interactionSource = interactionSource,
  ) {
    Icon(
      imageVector = Icons.Filled.DocumentScanner,
      contentDescription = cd,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier
        .align(Alignment.Center)
        .size(24.dp),
    )
  }
}

private fun TopLevelDestination.labelRes(): Int = when (this) {
  TopLevelDestination.HOME -> R.string.nav_home
  TopLevelDestination.LIBRARY -> R.string.nav_library
  TopLevelDestination.RECENT -> R.string.nav_recent
  TopLevelDestination.FAVORITES -> R.string.nav_favorites
}

private fun TopLevelDestination.iconVector(selected: Boolean): ImageVector = when (this) {
  TopLevelDestination.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
  TopLevelDestination.LIBRARY -> if (selected) Icons.Filled.Folder else Icons.Outlined.Folder
  TopLevelDestination.RECENT -> if (selected) Icons.Filled.Schedule else Icons.Outlined.Schedule
  TopLevelDestination.FAVORITES -> if (selected) Icons.Filled.Star else Icons.Outlined.StarBorder
}
