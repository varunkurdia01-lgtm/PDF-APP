package com.example.features.scanner

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.result.FutureCapabilityNotice
import com.example.design_system.components.AppGlassIconButton
import com.example.design_system.components.AppGlassSurface
import com.example.design_system.components.AppGlassToolbar
import com.example.design_system.components.FutureCapabilitySheet
import com.example.design_system.theme.LocalStudioBackdrop
import com.example.design_system.theme.LocalStudioGlassConfig
import com.example.design_system.theme.StudioColors
import com.example.design_system.theme.StudioGlassStyle
import com.example.design_system.theme.StudioMotion
import com.example.design_system.theme.StudioShapes
import com.example.design_system.theme.StudioSpacing
import com.example.scanner.ScanCaptureMode
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.glassEffectContainer
import io.github.itshedimisawi.vitro.rememberGlassBackdrop

@Composable
fun ScannerStudioScreen(
  viewModel: ScannerStudioViewModel,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val session = uiState.session
  val localBackdrop = rememberGlassBackdrop()
  val glassConfig = LocalStudioGlassConfig.current

  CompositionLocalProvider(LocalStudioBackdrop provides localBackdrop) {
    Box(
      modifier = modifier
        .fillMaxSize()
        .testTag("scanner_studio_screen"),
    ) {
      // Optical viewfinder studio backdrop sampled by the floating Liquid Glass controls
      ScannerViewfinderBackdrop(
        captureMode = session.captureMode,
        autoEdgeEnabled = session.autoEdgeDetectionEnabled,
        modifier = Modifier
          .fillMaxSize()
          .let { if (glassConfig.useLiquidGlass) it.glassBackdrop(localBackdrop) else it },
      )

      // Top floating Liquid Glass controls
      Row(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .statusBarsPadding()
          .padding(horizontal = StudioSpacing.md, vertical = StudioSpacing.sm)
          .widthIn(max = 600.dp)
          .fillMaxWidth()
          .let { if (glassConfig.useLiquidGlass) it.glassEffectContainer(spacing = 10.dp) else it },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AppGlassIconButton(
          icon = Icons.Filled.Close,
          contentDescription = stringResource(R.string.nav_close),
          onClick = onClose,
          size = 46.dp,
          testTag = "scanner_close_button",
        )

        AppGlassToolbar {
          ScannerControlChip(
            icon = Icons.Filled.CropFree,
            label = if (session.autoEdgeDetectionEnabled) "Auto" else "Manual",
            active = session.autoEdgeDetectionEnabled,
            onClick = viewModel::toggleAutoEdge,
            testTag = "scanner_auto_edge_toggle",
          )
          ScannerControlChip(
            icon = when (session.flashModeLabel) {
              "On" -> Icons.Filled.FlashOn
              "Off" -> Icons.Filled.FlashOff
              else -> Icons.Filled.FlashAuto
            },
            label = session.flashModeLabel,
            active = session.flashModeLabel != "Off",
            onClick = viewModel::cycleFlashMode,
            testTag = "scanner_flash_button",
          )
          ScannerControlChip(
            icon = Icons.Filled.Tune,
            label = session.tonePreset.label,
            active = true,
            onClick = viewModel::cycleTonePreset,
            testTag = "scanner_tone_button",
          )
        }
      }

      // Bottom floating Liquid Glass capture deck
      Column(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .navigationBarsPadding()
          .padding(horizontal = StudioSpacing.md, vertical = StudioSpacing.md)
          .widthIn(max = 560.dp)
          .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Capture mode selector pill
        AppGlassSurface(
          shape = StudioShapes.Pill,
          style = StudioGlassStyle.REGULAR,
          contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ScanCaptureMode.entries.forEach { mode ->
              val isSelected = mode == session.captureMode
              Box(
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .background(
                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                    else Color.Transparent
                  )
                  .testTag("scanner_mode_${mode.name.lowercase()}")
                  .clickable(role = Role.Tab) { viewModel.selectCaptureMode(mode) }
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = mode.label,
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                  ),
                  color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        // Capture action bar
        AppGlassSurface(
          modifier = Modifier.fillMaxWidth(),
          shape = StudioShapes.CardLarge,
          style = StudioGlassStyle.REGULAR,
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // Multi-page queue boundary badge
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Layers,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = stringResource(R.string.scanner_batch_queue),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text = "${session.queuedPages.size} pages • Phase 2",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            ScannerShutterButton(
              onClick = viewModel::onCaptureRequested,
              modifier = Modifier.testTag("scanner_shutter_button"),
            )

            Box(
              modifier = Modifier.weight(1f),
              contentAlignment = Alignment.CenterEnd,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                  .padding(horizontal = 10.dp, vertical = 6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "No Cam",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          }
        }
      }

      val notice = if (uiState.showPhaseTwoNotice) {
        FutureCapabilityNotice(
          title = stringResource(R.string.scanner_not_implemented_title),
          moduleName = "scanner module (CameraX deferred)",
          description = stringResource(R.string.scanner_not_implemented_body),
          plannedPhase = "Phase 2",
        )
      } else {
        null
      }

      FutureCapabilitySheet(
        notice = notice,
        onDismiss = viewModel::dismissNotice,
      )
    }
  }
}

@Composable
private fun ScannerViewfinderBackdrop(
  captureMode: ScanCaptureMode,
  autoEdgeEnabled: Boolean,
  modifier: Modifier = Modifier,
) {
  val frameAspectRatio = when (captureMode) {
    ScanCaptureMode.DOCUMENT -> 0.72f
    ScanCaptureMode.ID_CARD -> 1.48f
    ScanCaptureMode.BOOK -> 1.15f
    ScanCaptureMode.WHITEBOARD -> 1.35f
  }

  Box(
    modifier = modifier
      .background(
        Brush.verticalGradient(
          listOf(
            Color(0xFF0A0F1D),
            Color(0xFF10192D),
            Color(0xFF0A0E19),
          )
        )
      ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      // Subtle ambient studio illumination behind the Liquid Glass surfaces
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(StudioColors.AccentSapphire.copy(alpha = 0.28f), Color.Transparent),
          center = Offset(size.width * 0.22f, size.height * 0.16f),
          radius = size.width * 0.55f,
        ),
        center = Offset(size.width * 0.22f, size.height * 0.16f),
        radius = size.width * 0.55f,
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(StudioColors.AccentIndigo.copy(alpha = 0.24f), Color.Transparent),
          center = Offset(size.width * 0.80f, size.height * 0.82f),
          radius = size.width * 0.58f,
        ),
        center = Offset(size.width * 0.80f, size.height * 0.82f),
        radius = size.width * 0.58f,
      )
    }

    // Center optical document target frame
    Box(
      modifier = Modifier
        .padding(horizontal = 32.dp)
        .padding(bottom = 84.dp, top = 48.dp)
        .widthIn(max = 360.dp)
        .fillMaxWidth()
        .aspectRatio(frameAspectRatio),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cornerLen = 28.dp.toPx()
        val strokeWidth = 3.dp.toPx()
        val bracketColor = if (autoEdgeEnabled) StudioColors.AccentSapphireLight else Color.White.copy(alpha = 0.65f)

        // Subtle dashed boundary
        drawRoundRect(
          color = Color.White.copy(alpha = 0.14f),
          topLeft = Offset.Zero,
          size = Size(size.width, size.height),
          cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
          style = Stroke(
            width = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
          ),
        )

        // Top-left bracket
        drawLine(bracketColor, Offset(0f, cornerLen), Offset(0f, 0f), strokeWidth, StrokeCap.Round)
        drawLine(bracketColor, Offset(0f, 0f), Offset(cornerLen, 0f), strokeWidth, StrokeCap.Round)
        // Top-right bracket
        drawLine(bracketColor, Offset(size.width - cornerLen, 0f), Offset(size.width, 0f), strokeWidth, StrokeCap.Round)
        drawLine(bracketColor, Offset(size.width, 0f), Offset(size.width, cornerLen), strokeWidth, StrokeCap.Round)
        // Bottom-left bracket
        drawLine(bracketColor, Offset(0f, size.height - cornerLen), Offset(0f, size.height), strokeWidth, StrokeCap.Round)
        drawLine(bracketColor, Offset(0f, size.height), Offset(cornerLen, size.height), strokeWidth, StrokeCap.Round)
        // Bottom-right bracket
        drawLine(bracketColor, Offset(size.width - cornerLen, size.height), Offset(size.width, size.height), strokeWidth, StrokeCap.Round)
        drawLine(bracketColor, Offset(size.width, size.height - cornerLen), Offset(size.width, size.height), strokeWidth, StrokeCap.Round)
      }

      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .clip(CircleShape)
            .background(StudioColors.AccentSapphire.copy(alpha = 0.24f))
            .border(1.dp, StudioColors.AccentSapphireLight.copy(alpha = 0.45f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
          Text(
            text = "${stringResource(R.string.scanner_badge_foundation)}  •  ${captureMode.label}",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFD6E7FF),
          )
        }

        Text(
          text = stringResource(R.string.scanner_viewfinder_title),
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          textAlign = TextAlign.Center,
        )

        Text(
          text = stringResource(R.string.scanner_viewfinder_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.72f),
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun ScannerControlChip(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  active: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .testTag(testTag)
      .minimumInteractiveComponentSize()
      .clip(CircleShape)
      .background(
        if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent
      )
      .clickable(role = Role.Button, onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(16.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun ScannerShutterButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.90f else 1f,
    animationSpec = StudioMotion.tactileSpring(),
    label = "shutter_scale",
  )
  val cd = stringResource(R.string.scanner_capture_cd)

  Box(
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .size(64.dp)
      .minimumInteractiveComponentSize()
      .semantics { contentDescription = cd }
      .clip(CircleShape)
      .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(bounded = true),
        role = Role.Button,
        onClick = onClick,
      )
      .padding(5.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primary),
    )
  }
}
