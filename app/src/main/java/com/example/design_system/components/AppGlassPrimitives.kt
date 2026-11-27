package com.example.design_system.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.design_system.theme.LocalStudioBackdrop
import com.example.design_system.theme.LocalStudioGlassConfig
import com.example.design_system.theme.StudioColors
import com.example.design_system.theme.StudioElevation
import com.example.design_system.theme.StudioGlassMaterials
import com.example.design_system.theme.StudioGlassStyle
import com.example.design_system.theme.StudioMotion
import com.example.design_system.theme.StudioShapes
import com.example.design_system.theme.StudioSpacing
import io.github.itshedimisawi.vitro.GlassBackdrop
import io.github.itshedimisawi.vitro.glassEffect
import io.github.itshedimisawi.vitro.glassEffectContainer
import io.github.itshedimisawi.vitro.rememberGlassEffectState

/**
 * Centralized Liquid Glass surface backed by Vitro 0.1.0 (`Modifier.glassEffect`).
 * Automatically switches to a high-legibility solid elevated surface when the user enables
 * Reduce Transparency, or when rendered outside a `GlassBackdrop`.
 */
@Composable
fun AppGlassSurface(
  modifier: Modifier = Modifier,
  shape: CornerBasedShape = StudioShapes.Card,
  style: StudioGlassStyle = StudioGlassStyle.REGULAR,
  backdrop: GlassBackdrop? = LocalStudioBackdrop.current,
  interactionSource: MutableInteractionSource? = null,
  contentPadding: PaddingValues = PaddingValues(0.dp),
  content: @Composable BoxScope.() -> Unit,
) {
  val glassConfig = LocalStudioGlassConfig.current
  val accentColor = MaterialTheme.colorScheme.primary

  val useVitro = glassConfig.useLiquidGlass && backdrop != null

  if (useVitro) {
    val glassMaterial = remember(style, glassConfig.isDarkTheme, accentColor) {
      StudioGlassMaterials.resolve(
        style = style,
        isDarkTheme = glassConfig.isDarkTheme,
        accentTint = accentColor,
      )
    }
    val glassState = rememberGlassEffectState()
    val borderBrush = remember(glassConfig.isDarkTheme, glassConfig.highContrast) {
      if (glassConfig.highContrast) {
        Brush.linearGradient(
          listOf(
            if (glassConfig.isDarkTheme) Color.White.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.35f),
            if (glassConfig.isDarkTheme) Color.White.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.18f),
          )
        )
      } else {
        Brush.verticalGradient(
          listOf(
            if (glassConfig.isDarkTheme) StudioColors.DarkGlassRimTop else StudioColors.LightGlassRimTop,
            if (glassConfig.isDarkTheme) StudioColors.DarkGlassRimBottom else StudioColors.LightGlassRimBottom,
          )
        )
      }
    }

    Box(
      modifier = modifier
        .glassEffect(
          backdrop = backdrop!!,
          glass = glassMaterial,
          shape = shape,
          state = glassState,
          interactionSource = interactionSource,
        )
        .border(
          width = if (glassConfig.highContrast) 1.25.dp else 0.75.dp,
          brush = borderBrush,
          shape = shape,
        )
        .padding(contentPadding),
      content = content,
    )
  } else {
    val fallbackBg = when {
      style == StudioGlassStyle.TINTED_ACCENT -> MaterialTheme.colorScheme.primaryContainer
      glassConfig.isDarkTheme -> StudioColors.DarkGlassSolidFallback
      else -> StudioColors.LightGlassSolidFallback
    }
    val borderColor = if (glassConfig.highContrast) {
      MaterialTheme.colorScheme.outline
    } else {
      MaterialTheme.colorScheme.outlineVariant
    }

    Box(
      modifier = modifier
        .shadow(
          elevation = StudioElevation.GlassFloating,
          shape = shape,
          ambientColor = Color.Black.copy(alpha = 0.14f),
          spotColor = Color.Black.copy(alpha = 0.16f),
        )
        .clip(shape)
        .background(fallbackBg)
        .border(
          width = if (glassConfig.highContrast) 1.5.dp else 1.dp,
          color = borderColor,
          shape = shape,
        )
        .padding(contentPadding),
      content = content,
    )
  }
}

@Composable
fun AppGlassButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  emphasized: Boolean = false,
  enabled: Boolean = true,
  testTag: String? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.965f else 1f,
    animationSpec = StudioMotion.tactileSpring(),
    label = "glass_button_scale",
  )

  val style = if (emphasized) StudioGlassStyle.TINTED_ACCENT else StudioGlassStyle.REGULAR_INTERACTIVE
  val contentColor = when {
    !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    emphasized -> MaterialTheme.colorScheme.primary
    else -> MaterialTheme.colorScheme.onSurface
  }

  val baseModifier = modifier
    .let { if (testTag != null) it.testTag(testTag) else it }
    .graphicsLayer {
      scaleX = scale
      scaleY = scale
      alpha = if (enabled) 1f else 0.55f
    }
    .minimumInteractiveComponentSize()
    .defaultMinSize(minHeight = 48.dp)

  AppGlassSurface(
    modifier = baseModifier
      .clip(StudioShapes.Pill)
      .clickable(
        enabled = enabled,
        role = Role.Button,
        interactionSource = interactionSource,
        indication = ripple(bounded = true),
        onClick = onClick,
      ),
    shape = StudioShapes.Pill,
    style = style,
    interactionSource = interactionSource,
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
  ) {
    CompositionLocalProvider(LocalContentColor provides contentColor) {
      Row(
        modifier = Modifier.align(Alignment.Center),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
          text = text,
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun AppGlassIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 48.dp,
  emphasized: Boolean = false,
  enabled: Boolean = true,
  testTag: String? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.92f else 1f,
    animationSpec = StudioMotion.tactileSpring(),
    label = "glass_icon_button_scale",
  )

  val tint = when {
    !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    emphasized -> MaterialTheme.colorScheme.primary
    else -> MaterialTheme.colorScheme.onSurface
  }

  AppGlassSurface(
    modifier = modifier
      .let { if (testTag != null) it.testTag(testTag) else it }
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
        alpha = if (enabled) 1f else 0.5f
      }
      .size(size)
      .minimumInteractiveComponentSize()
      .semantics { this.contentDescription = contentDescription }
      .clip(CircleShape)
      .clickable(
        enabled = enabled,
        role = Role.Button,
        interactionSource = interactionSource,
        indication = ripple(bounded = true),
        onClick = onClick,
      ),
    shape = CircleShape,
    style = if (emphasized) StudioGlassStyle.TINTED_ACCENT else StudioGlassStyle.REGULAR_INTERACTIVE,
    interactionSource = interactionSource,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier
        .align(Alignment.Center)
        .size(21.dp),
    )
  }
}

@Composable
fun AppGlassChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  testTag: String? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.95f else 1f,
    animationSpec = StudioMotion.tactileSpring(),
    label = "glass_chip_scale",
  )
  val glassConfig = LocalStudioGlassConfig.current

  val bgColor = if (selected) {
    MaterialTheme.colorScheme.primary
  } else {
    MaterialTheme.colorScheme.surface
  }
  val contentColor = if (selected) {
    MaterialTheme.colorScheme.onPrimary
  } else {
    MaterialTheme.colorScheme.onSurfaceVariant
  }

  Surface(
    modifier = modifier
      .let { if (testTag != null) it.testTag(testTag) else it }
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .minimumInteractiveComponentSize()
      .defaultMinSize(minHeight = 38.dp),
    shape = StudioShapes.Chip,
    color = bgColor,
    contentColor = contentColor,
    border = BorderStroke(
      width = if (glassConfig.highContrast) 1.25.dp else 1.dp,
      color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    ),
    shadowElevation = if (selected) 4.dp else 0.dp,
  ) {
    Row(
      modifier = Modifier
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true),
          role = Role.Button,
          onClick = onClick,
        )
        .padding(horizontal = 14.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        ),
        maxLines = 1,
      )
    }
  }
}

@Composable
fun AppGlassToolbar(
  modifier: Modifier = Modifier,
  horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(6.dp),
  content: @Composable RowScope.() -> Unit,
) {
  val glassConfig = LocalStudioGlassConfig.current
  val containerModifier = if (glassConfig.useLiquidGlass) {
    modifier.glassEffectContainer(spacing = 8.dp)
  } else {
    modifier
  }

  AppGlassSurface(
    modifier = containerModifier,
    shape = StudioShapes.Toolbar,
    style = StudioGlassStyle.REGULAR,
    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = horizontalArrangement,
      content = content,
    )
  }
}

@Composable
fun AppGlassSheet(
  visible: Boolean,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(StudioMotion.navFadeSpec()),
    exit = fadeOut(StudioMotion.navFadeSpec()),
    modifier = modifier.fillMaxSize(),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.34f))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        ),
      contentAlignment = Alignment.BottomCenter,
    ) {
      AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
          animationSpec = StudioMotion.sheetSpring(),
          initialOffsetY = { it / 2 },
        ) + fadeIn(StudioMotion.navFadeSpec()),
        exit = slideOutVertically(
          animationSpec = StudioMotion.sheetSpring(),
          targetOffsetY = { it / 2 },
        ) + fadeOut(StudioMotion.navFadeSpec()),
      ) {
        AppGlassSurface(
          modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = StudioSpacing.md, vertical = StudioSpacing.sm)
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
          shape = StudioShapes.Sheet,
          style = StudioGlassStyle.SHEET,
          contentPadding = PaddingValues(horizontal = 22.dp, vertical = 20.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Box(
              modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(width = 38.dp, height = 4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.32f)),
            )
            Spacer(modifier = Modifier.height(16.dp))
            content()
          }
        }
      }
    }
  }
}
