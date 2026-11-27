package com.example.features.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.result.FutureCapabilityNotice
import com.example.design_system.components.AppGlassButton
import com.example.design_system.components.AppGlassIconButton
import com.example.design_system.components.AppGlassSurface
import com.example.design_system.components.AppGlassToolbar
import com.example.design_system.components.FutureCapabilitySheet
import com.example.design_system.components.StudioBackdropCanvas
import com.example.design_system.theme.LocalStudioBackdrop
import com.example.design_system.theme.LocalStudioGlassConfig
import com.example.design_system.theme.StudioGlassStyle
import com.example.design_system.theme.StudioShapes
import com.example.design_system.theme.StudioSpacing
import com.example.editor.EditorPagePlaceholder
import com.example.editor.EditorTool
import com.example.editor.EditorWorkspaceState
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.glassEffectContainer
import io.github.itshedimisawi.vitro.rememberGlassBackdrop

@Composable
fun PdfEditorScreen(
  documentId: String?,
  viewModel: PdfEditorViewModel,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val workspace = uiState.workspace
  val localBackdrop = rememberGlassBackdrop()
  val glassConfig = LocalStudioGlassConfig.current

  LaunchedEffect(documentId) {
    viewModel.bindDocument(documentId)
  }

  CompositionLocalProvider(LocalStudioBackdrop provides localBackdrop) {
    Box(
      modifier = modifier
        .fillMaxSize()
        .testTag("pdf_editor_screen"),
    ) {
      // Document canvas backdrop sampled by floating Liquid Glass editor toolbars
      Box(
        modifier = Modifier
          .fillMaxSize()
          .let { if (glassConfig.useLiquidGlass) it.glassBackdrop(localBackdrop) else it },
      ) {
        StudioBackdropCanvas()

        EditorPagePreviewCanvas(
          workspace = workspace,
          onRequestEditAction = { viewModel.requestEngineAction(it) },
          modifier = Modifier.fillMaxSize(),
        )
      }

      // Top floating Liquid Glass bar (Navigation + Document Info + Export/Organize)
      Row(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .statusBarsPadding()
          .padding(horizontal = StudioSpacing.md, vertical = StudioSpacing.sm)
          .widthIn(max = 760.dp)
          .fillMaxWidth()
          .let { if (glassConfig.useLiquidGlass) it.glassEffectContainer(spacing = 8.dp) else it },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AppGlassIconButton(
          icon = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = stringResource(R.string.nav_back),
          onClick = onNavigateBack,
          size = 46.dp,
          testTag = "editor_back_button",
        )

        AppGlassSurface(
          modifier = Modifier.weight(1f),
          shape = StudioShapes.Pill,
          style = StudioGlassStyle.REGULAR,
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = workspace.documentTitle,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${stringResource(R.string.editor_page_indicator, workspace.currentPage, workspace.totalPages)}  •  ${workspace.zoomPercent}%",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        AppGlassIconButton(
          icon = Icons.Filled.GridView,
          contentDescription = stringResource(R.string.editor_organize_title),
          onClick = viewModel::togglePageOrganizer,
          size = 46.dp,
          emphasized = workspace.showPageOrganizer,
          testTag = "editor_organizer_toggle",
        )

        AppGlassIconButton(
          icon = Icons.Filled.Share,
          contentDescription = "Export PDF (Phase 2)",
          onClick = { viewModel.requestEngineAction("Export & Flatten PDF") },
          size = 46.dp,
          testTag = "editor_export_button",
        )
      }

      // Bottom floating Liquid Glass controls: Page Navigator + Collapsible Organizer + Editing Toolbar
      Column(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .navigationBarsPadding()
          .padding(horizontal = StudioSpacing.md, vertical = StudioSpacing.sm)
          .widthIn(max = 640.dp)
          .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Collapsible Page Organization Strip
        AnimatedVisibility(
          visible = workspace.showPageOrganizer,
          enter = expandVertically() + fadeIn(),
          exit = shrinkVertically() + fadeOut(),
        ) {
          AppGlassSurface(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("editor_page_organizer_strip"),
            shape = StudioShapes.Card,
            style = StudioGlassStyle.REGULAR,
            contentPadding = PaddingValues(vertical = 12.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(R.string.editor_organize_title),
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Reorder / Split • Phase 2",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                items(workspace.pages, key = { it.pageNumber }) { page ->
                  PageThumbnailCard(
                    page = page,
                    isCurrent = page.pageNumber == workspace.currentPage,
                    onClick = { viewModel.selectPage(page.pageNumber) },
                  )
                }
              }
            }
          }
        }

        // Page step & zoom micro-toolbar
        Row(
          modifier = Modifier
            .let { if (glassConfig.useLiquidGlass) it.glassEffectContainer(spacing = 8.dp) else it },
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          AppGlassToolbar {
            SmallToolbarIconButton(
              icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
              contentDescription = "Previous page",
              enabled = workspace.currentPage > 1,
              onClick = viewModel::previousPage,
              testTag = "editor_prev_page",
            )
            Text(
              text = "${workspace.currentPage} / ${workspace.totalPages}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 6.dp),
            )
            SmallToolbarIconButton(
              icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = "Next page",
              enabled = workspace.currentPage < workspace.totalPages,
              onClick = viewModel::nextPage,
              testTag = "editor_next_page",
            )
          }

          AppGlassToolbar {
            SmallToolbarIconButton(
              icon = Icons.Filled.Remove,
              contentDescription = "Zoom out",
              enabled = workspace.zoomPercent > 50,
              onClick = { viewModel.adjustZoom(-25) },
              testTag = "editor_zoom_out",
            )
            Text(
              text = "${workspace.zoomPercent}%",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 4.dp),
            )
            SmallToolbarIconButton(
              icon = Icons.Filled.Add,
              contentDescription = "Zoom in",
              enabled = workspace.zoomPercent < 200,
              onClick = { viewModel.adjustZoom(25) },
              testTag = "editor_zoom_in",
            )
          }
        }

        // Primary Floating Liquid Glass Annotation & Editing Toolbar
        AppGlassSurface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("editor_bottom_toolbar"),
          shape = StudioShapes.BottomBar,
          style = StudioGlassStyle.REGULAR,
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            EditorTool.entries.forEach { tool ->
              EditorToolButton(
                tool = tool,
                selected = workspace.activeTool == tool,
                onClick = { viewModel.selectTool(tool) },
              )
            }
          }
        }
      }

      val notice = if (uiState.showEngineNotice) {
        FutureCapabilityNotice(
          title = uiState.activeActionLabel ?: stringResource(R.string.editor_not_implemented_title),
          moduleName = "pdf + editor modules",
          description = stringResource(R.string.editor_not_implemented_body),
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
private fun EditorPagePreviewCanvas(
  workspace: EditorWorkspaceState,
  onRequestEditAction: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val currentMeta = workspace.pages.firstOrNull { it.pageNumber == workspace.currentPage }
  val scaleFactor = (workspace.zoomPercent / 100f).coerceIn(0.65f, 1.35f)
  val glassConfig = LocalStudioGlassConfig.current

  Column(
    modifier = modifier
      .verticalScroll(rememberScrollState())
      .padding(top = 112.dp, bottom = 220.dp, start = 20.dp, end = 20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      modifier = Modifier
        .widthIn(max = 460.dp)
        .fillMaxWidth()
        .aspectRatio(0.72f)
        .graphicsLayer {
          scaleX = scaleFactor
          scaleY = scaleFactor
        }
        .testTag("editor_document_sheet"),
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(
        width = if (glassConfig.highContrast) 1.5.dp else 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
      ),
      shadowElevation = if (glassConfig.isDarkTheme) 2.dp else 10.dp,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
              Text(
                text = stringResource(R.string.editor_canvas_badge),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Text(
              text = "P.${workspace.currentPage}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Text(
            text = workspace.documentTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )

          Text(
            text = currentMeta?.let { "${it.sectionLabel}  •  ${it.dimensionsLabel}" }
              ?: "A4 • 595 × 842 pt",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          // Clean typographic wireframe lines representing a future rendered PDF page
          Spacer(modifier = Modifier.height(4.dp))
          DocumentWireframeLine(widthFraction = 0.92f)
          DocumentWireframeLine(widthFraction = 0.84f)
          DocumentWireframeLine(widthFraction = 0.96f)
          DocumentWireframeLine(widthFraction = 0.68f)

          Spacer(modifier = Modifier.height(8.dp))

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "Active Tool: ${workspace.activeTool.label}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = stringResource(R.string.editor_canvas_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "PDF Engine: Pending",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          AppGlassButton(
            text = "Inspect ${workspace.activeTool.label}",
            onClick = { onRequestEditAction("${workspace.activeTool.label} Tool") },
            emphasized = true,
            testTag = "editor_inspect_tool_button",
          )
        }
      }
    }
  }
}

@Composable
private fun DocumentWireframeLine(widthFraction: Float) {
  Box(
    modifier = Modifier
      .fillMaxWidth(widthFraction)
      .height(10.dp)
      .clip(CircleShape)
      .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
  )
}

@Composable
private fun PageThumbnailCard(
  page: EditorPagePlaceholder,
  isCurrent: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .size(width = 64.dp, height = 84.dp)
      .testTag("editor_page_thumb_${page.pageNumber}"),
    shape = RoundedCornerShape(12.dp),
    color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (isCurrent) 2.dp else 1.dp,
      color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .clickable(role = Role.Tab, onClick = onClick)
        .padding(8.dp),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(0.75f)
            .height(4.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)),
        )
        Box(
          modifier = Modifier
            .fillMaxWidth(0.95f)
            .height(3.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)),
        )
        Box(
          modifier = Modifier
            .fillMaxWidth(0.60f)
            .height(3.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)),
        )
      }

      Text(
        text = "${page.pageNumber}",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun EditorToolButton(
  tool: EditorTool,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val icon = editorToolIcon(tool)
  val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

  Column(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clip(StudioShapes.CardSmall)
      .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent)
      .testTag("editor_tool_${tool.name.lowercase()}")
      .clickable(role = Role.Tab, onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = tool.label,
      tint = tint,
      modifier = Modifier.size(20.dp),
    )
    Text(
      text = tool.label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
      ),
      color = tint,
      maxLines = 1,
    )
  }
}

@Composable
private fun SmallToolbarIconButton(
  icon: ImageVector,
  contentDescription: String,
  enabled: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Box(
    modifier = Modifier
      .testTag(testTag)
      .size(36.dp)
      .clip(CircleShape)
      .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
      modifier = Modifier.size(18.dp),
    )
  }
}

private fun editorToolIcon(tool: EditorTool): ImageVector = when (tool) {
  EditorTool.SELECT -> Icons.Filled.NearMe
  EditorTool.ANNOTATE -> Icons.Filled.Edit
  EditorTool.HIGHLIGHT -> Icons.Filled.BorderColor
  EditorTool.TEXT -> Icons.Filled.TextFields
  EditorTool.SIGN -> Icons.Filled.Draw
  EditorTool.ORGANIZE -> Icons.Filled.GridView
}
