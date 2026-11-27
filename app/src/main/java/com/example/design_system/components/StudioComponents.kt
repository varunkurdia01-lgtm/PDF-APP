package com.example.design_system.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.TextSnippet
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.result.FutureCapabilityNotice
import com.example.core.util.formatFileSize
import com.example.design_system.theme.LocalStudioGlassConfig
import com.example.design_system.theme.StudioColors
import com.example.design_system.theme.StudioMotion
import com.example.design_system.theme.StudioShapes
import com.example.design_system.theme.StudioSpacing
import com.example.domain.model.DocumentItem
import com.example.domain.model.DocumentType

/**
 * Subtle editorial canvas backdrop behind all screens.
 * Soft ambient chromatic tones give Vitro's real-time AGSL edge refraction and dispersion
 * rich optical cues without ever compromising text contrast on content surfaces.
 */
@Composable
fun StudioBackdropCanvas(
  modifier: Modifier = Modifier,
) {
  val glassConfig = LocalStudioGlassConfig.current
  val baseColor = MaterialTheme.colorScheme.background
  val orbPrimary = if (glassConfig.isDarkTheme) StudioColors.DarkAmbientOrbPrimary else StudioColors.LightAmbientOrbPrimary
  val orbSecondary = if (glassConfig.isDarkTheme) StudioColors.DarkAmbientOrbSecondary else StudioColors.LightAmbientOrbSecondary
  val orbTertiary = if (glassConfig.isDarkTheme) StudioColors.DarkAmbientOrbTertiary else StudioColors.LightAmbientOrbTertiary
  val orbAlpha = if (glassConfig.highContrast) 0.18f else if (glassConfig.isDarkTheme) 0.65f else 0.72f

  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(baseColor),
  ) {
    val w = size.width
    val h = size.height

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(orbPrimary.copy(alpha = orbAlpha), Color.Transparent),
        center = Offset(w * 0.85f, h * 0.10f),
        radius = w * 0.75f,
      ),
      center = Offset(w * 0.85f, h * 0.10f),
      radius = w * 0.75f,
    )

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(orbSecondary.copy(alpha = orbAlpha * 0.85f), Color.Transparent),
        center = Offset(w * 0.12f, h * 0.88f),
        radius = w * 0.68f,
      ),
      center = Offset(w * 0.12f, h * 0.88f),
      radius = w * 0.68f,
    )

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(orbTertiary.copy(alpha = orbAlpha * 0.70f), Color.Transparent),
        center = Offset(w * 0.88f, h * 0.78f),
        radius = w * 0.56f,
      ),
      center = Offset(w * 0.88f, h * 0.78f),
      radius = w * 0.56f,
    )
  }
}

@Composable
fun AppTopBar(
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  onNavigateBack: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .statusBarsPadding()
      .padding(horizontal = StudioSpacing.ScreenHorizontal, vertical = StudioSpacing.sm),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (onNavigateBack != null) {
      AppGlassIconButton(
        icon = Icons.AutoMirrored.Rounded.ArrowBack,
        contentDescription = stringResource(R.string.nav_back),
        onClick = onNavigateBack,
        size = 44.dp,
        testTag = "top_bar_back_button",
      )
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = if (onNavigateBack == null) {
          MaterialTheme.typography.headlineLarge
        } else {
          MaterialTheme.typography.titleLarge
        },
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
      content = actions,
    )
  }
}

@Composable
fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
  actionTestTag: String? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )

    if (actionLabel != null && onActionClick != null) {
      Box(
        modifier = Modifier
          .let { if (actionTestTag != null) it.testTag(actionTestTag) else it }
          .minimumInteractiveComponentSize()
          .clip(StudioShapes.Pill)
          .clickable(role = Role.Button, onClick = onActionClick)
          .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
fun DocumentCard(
  document: DocumentItem,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
  isGrid: Boolean = false,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.98f else 1f,
    animationSpec = StudioMotion.tactileSpring(),
    label = "document_card_scale",
  )
  val glassConfig = LocalStudioGlassConfig.current
  val openDescription = stringResource(R.string.cd_open_document, document.title)

  Surface(
    modifier = modifier
      .testTag("document_card_${document.id}")
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .semantics { contentDescription = openDescription },
    shape = StudioShapes.Card,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (glassConfig.highContrast) 1.25.dp else 1.dp,
      color = MaterialTheme.colorScheme.outlineVariant,
    ),
    shadowElevation = if (glassConfig.isDarkTheme) 0.dp else 2.dp,
  ) {
    if (isGrid) {
      DocumentCardGridBody(
        document = document,
        interactionSource = interactionSource,
        onClick = onClick,
        onToggleFavorite = onToggleFavorite,
      )
    } else {
      DocumentCardListBody(
        document = document,
        interactionSource = interactionSource,
        onClick = onClick,
        onToggleFavorite = onToggleFavorite,
      )
    }
  }
}

@Composable
private fun DocumentCardListBody(
  document: DocumentItem,
  interactionSource: MutableInteractionSource,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(bounded = true),
        role = Role.Button,
        onClick = onClick,
      )
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    DocumentPageThumb(document = document, compact = true)

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DocumentTypeBadge(type = document.type)
        Text(
          text = document.folderName,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Text(
        text = document.title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      Text(
        text = "${document.pageCount} pages  •  ${formatFileSize(document.fileSizeBytes)}  •  ${document.lastModifiedLabel}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    IconButton(
      onClick = onToggleFavorite,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("favorite_toggle_${document.id}"),
    ) {
      Icon(
        imageVector = if (document.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
        contentDescription = stringResource(R.string.cd_toggle_favorite),
        tint = if (document.isFavorite) StudioColors.AccentAmber else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun DocumentCardGridBody(
  document: DocumentItem,
  interactionSource: MutableInteractionSource,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(bounded = true),
        role = Role.Button,
        onClick = onClick,
      )
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      DocumentPageThumb(
        document = document,
        compact = false,
        modifier = Modifier.fillMaxWidth(),
      )
      IconButton(
        onClick = onToggleFavorite,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .minimumInteractiveComponentSize()
          .testTag("favorite_toggle_${document.id}"),
      ) {
        Icon(
          imageVector = if (document.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
          contentDescription = stringResource(R.string.cd_toggle_favorite),
          tint = if (document.isFavorite) StudioColors.AccentAmber else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      DocumentTypeBadge(type = document.type)
      Text(
        text = document.title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${document.pageCount}p • ${formatFileSize(document.fileSizeBytes)}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun DocumentPageThumb(
  document: DocumentItem,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  val accent = documentTypeColor(document.type)
  val thumbModifier = if (compact) {
    modifier.size(width = 48.dp, height = 60.dp)
  } else {
    modifier.height(104.dp)
  }

  Box(
    modifier = thumbModifier
      .clip(RoundedCornerShape(14.dp))
      .background(
        Brush.linearGradient(
          listOf(
            accent.copy(alpha = 0.14f),
            MaterialTheme.colorScheme.surfaceVariant,
          )
        )
      )
      .padding(10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = documentTypeIcon(document.type),
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(if (compact) 22.dp else 28.dp),
      )
      if (!compact) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = document.folderName,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun DocumentTypeBadge(
  type: DocumentType,
  modifier: Modifier = Modifier,
) {
  val accent = documentTypeColor(type)
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(6.dp))
      .background(accent.copy(alpha = 0.14f))
      .padding(horizontal = 6.dp, vertical = 2.dp),
  ) {
    Text(
      text = type.badgeLabel,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = accent,
    )
  }
}

@Composable
fun EmptyState(
  icon: ImageVector,
  title: String,
  message: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  actionTestTag: String? = null,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = StudioShapes.CardLarge,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 28.dp, vertical = 36.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(30.dp),
        )
      }

      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )

      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      if (actionLabel != null && onAction != null) {
        Spacer(modifier = Modifier.height(6.dp))
        AppGlassButton(
          text = actionLabel,
          onClick = onAction,
          emphasized = true,
          testTag = actionTestTag,
        )
      }
    }
  }
}

@Composable
fun FutureCapabilitySheet(
  notice: FutureCapabilityNotice?,
  onDismiss: () -> Unit,
  primaryActionLabel: String? = null,
  onPrimaryAction: (() -> Unit)? = null,
) {
  AppGlassSheet(
    visible = notice != null,
    onDismiss = onDismiss,
  ) {
    if (notice != null) {
      Box(
        modifier = Modifier
          .clip(StudioShapes.Chip)
          .background(MaterialTheme.colorScheme.primaryContainer)
          .padding(horizontal = 10.dp, vertical = 4.dp),
      ) {
        Text(
          text = "${stringResource(R.string.future_module_badge)}  •  ${notice.plannedPhase}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = notice.title,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = "Module boundary: ${notice.moduleName}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = notice.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(20.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
      ) {
        if (primaryActionLabel != null && onPrimaryAction != null) {
          AppGlassButton(
            text = primaryActionLabel,
            onClick = {
              onDismiss()
              onPrimaryAction()
            },
            emphasized = false,
            testTag = "future_sheet_secondary_action",
          )
        }
        AppGlassButton(
          text = stringResource(R.string.future_module_dismiss),
          onClick = onDismiss,
          emphasized = true,
          testTag = "future_sheet_dismiss_button",
        )
      }
    }
  }
}

fun documentTypeColor(type: DocumentType): Color = when (type) {
  DocumentType.PDF -> StudioColors.AccentRose
  DocumentType.SCAN -> StudioColors.AccentSapphire
  DocumentType.DOCX -> StudioColors.AccentIndigo
  DocumentType.MARKDOWN -> StudioColors.AccentEmerald
  DocumentType.IMAGE -> StudioColors.AccentAmber
}

fun documentTypeIcon(type: DocumentType): ImageVector = when (type) {
  DocumentType.PDF -> Icons.Outlined.PictureAsPdf
  DocumentType.SCAN -> Icons.Outlined.DocumentScanner
  DocumentType.DOCX -> Icons.Outlined.Description
  DocumentType.MARKDOWN -> Icons.Outlined.TextSnippet
  DocumentType.IMAGE -> Icons.Outlined.Image
}
