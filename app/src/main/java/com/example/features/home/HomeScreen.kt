package com.example.features.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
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
import com.example.design_system.components.AppGlassIconButton
import com.example.design_system.components.AppTopBar
import com.example.design_system.components.DocumentCard
import com.example.design_system.components.DocumentTypeBadge
import com.example.design_system.components.EmptyState
import com.example.design_system.components.FutureCapabilitySheet
import com.example.design_system.components.SectionHeader
import com.example.design_system.theme.LocalStudioGlassConfig
import com.example.design_system.theme.StudioColors
import com.example.design_system.theme.StudioMotion
import com.example.design_system.theme.StudioShapes
import com.example.design_system.theme.StudioSpacing
import com.example.domain.model.DocumentItem
import com.example.domain.model.QuickActionType
import java.util.Calendar

@Composable
fun HomeScreen(
  viewModel: HomeViewModel,
  onOpenSearch: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenScanner: () -> Unit,
  onOpenEditor: (String?) -> Unit,
  onSeeAllRecent: () -> Unit,
  onSeeAllFavorites: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  val greetingRes = remember {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    when {
      hour < 12 -> R.string.home_greeting_morning
      hour < 18 -> R.string.home_greeting_afternoon
      else -> R.string.home_greeting_evening
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("home_dashboard_list"),
      contentPadding = PaddingValues(bottom = StudioSpacing.FloatingBottomClearance),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      item(key = "top_bar") {
        Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
          AppTopBar(
            title = stringResource(R.string.home_title),
            subtitle = stringResource(greetingRes),
            actions = {
              AppGlassIconButton(
                icon = Icons.Filled.Settings,
                contentDescription = stringResource(R.string.home_profile_settings_cd),
                onClick = onOpenSettings,
                size = 44.dp,
                testTag = "home_settings_button",
              )
            },
          )
        }
      }

      item(key = "welcome_and_search") {
        Column(
          modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = StudioSpacing.ScreenHorizontal),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = stringResource(R.string.home_welcome_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          HomeSearchEntryBar(
            onClick = onOpenSearch,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      item(key = "quick_actions") {
        Column(
          modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = StudioSpacing.ScreenHorizontal)
            .padding(top = StudioSpacing.SectionGap),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SectionHeader(title = stringResource(R.string.home_section_quick_actions))

          QuickActionsGrid(
            onActionClick = { action ->
              when (action) {
                QuickActionType.SCAN_DOCUMENT -> onOpenScanner()
                QuickActionType.EDIT_PDF -> onOpenEditor(uiState.recentDocuments.firstOrNull()?.id)
                else -> viewModel.onUnimplementedQuickAction(action)
              }
            },
          )
        }
      }

      if (uiState.favoriteDocuments.isNotEmpty()) {
        item(key = "favorites_section") {
          Column(
            modifier = Modifier
              .widthIn(max = 720.dp)
              .fillMaxWidth()
              .padding(top = StudioSpacing.SectionGap),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            SectionHeader(
              title = stringResource(R.string.home_section_favorites),
              actionLabel = stringResource(R.string.home_see_all),
              onActionClick = onSeeAllFavorites,
              actionTestTag = "home_see_all_favorites",
              modifier = Modifier.padding(horizontal = StudioSpacing.ScreenHorizontal),
            )

            LazyRow(
              contentPadding = PaddingValues(horizontal = StudioSpacing.ScreenHorizontal),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(uiState.favoriteDocuments, key = { "fav_${it.id}" }) { doc ->
                FavoriteCompactCard(
                  document = doc,
                  onClick = {
                    viewModel.onDocumentOpened(doc.id)
                    onOpenEditor(doc.id)
                  },
                )
              }
            }
          }
        }
      }

      item(key = "recent_header") {
        Box(
          modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = StudioSpacing.ScreenHorizontal)
            .padding(top = StudioSpacing.SectionGap, bottom = 12.dp),
        ) {
          SectionHeader(
            title = stringResource(R.string.home_section_recent),
            actionLabel = if (uiState.recentDocuments.isNotEmpty()) stringResource(R.string.home_see_all) else null,
            onActionClick = onSeeAllRecent,
            actionTestTag = "home_see_all_recent",
          )
        }
      }

      if (uiState.recentDocuments.isEmpty()) {
        item(key = "recent_empty") {
          Box(
            modifier = Modifier
              .widthIn(max = 720.dp)
              .fillMaxWidth()
              .padding(horizontal = StudioSpacing.ScreenHorizontal),
          ) {
            EmptyState(
              icon = Icons.Outlined.Description,
              title = stringResource(R.string.recent_empty_title),
              message = stringResource(R.string.recent_empty_message),
              actionLabel = stringResource(R.string.action_scan_document),
              onAction = onOpenScanner,
              actionTestTag = "home_empty_scan_button",
            )
          }
        }
      } else {
        items(uiState.recentDocuments, key = { it.id }) { doc ->
          Box(
            modifier = Modifier
              .widthIn(max = 720.dp)
              .fillMaxWidth()
              .padding(horizontal = StudioSpacing.ScreenHorizontal, vertical = 5.dp),
          ) {
            DocumentCard(
              document = doc,
              onClick = {
                viewModel.onDocumentOpened(doc.id)
                onOpenEditor(doc.id)
              },
              onToggleFavorite = { viewModel.onToggleFavorite(doc.id) },
            )
          }
        }
      }
    }

    val notice = uiState.activeNotice
    val isOrganizeNotice = notice?.title == "Organize Pages"
    FutureCapabilitySheet(
      notice = notice,
      onDismiss = viewModel::dismissNotice,
      primaryActionLabel = if (isOrganizeNotice) stringResource(R.string.future_module_open_editor) else null,
      onPrimaryAction = if (isOrganizeNotice) {
        { onOpenEditor(uiState.recentDocuments.firstOrNull()?.id) }
      } else {
        null
      },
    )
  }
}

@Composable
private fun HomeSearchEntryBar(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glassConfig = LocalStudioGlassConfig.current
  Surface(
    modifier = modifier
      .testTag("home_search_entry")
      .minimumInteractiveComponentSize(),
    shape = StudioShapes.Button,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (glassConfig.highContrast) 1.25.dp else 1.dp,
      color = MaterialTheme.colorScheme.outlineVariant,
    ),
    shadowElevation = if (glassConfig.isDarkTheme) 0.dp else 2.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Search,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = stringResource(R.string.home_search_placeholder),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

private data class QuickActionSpec(
  val type: QuickActionType,
  val titleRes: Int,
  val subtitleRes: Int,
  val icon: ImageVector,
  val accentColor: Color,
)

@Composable
private fun QuickActionsGrid(
  onActionClick: (QuickActionType) -> Unit,
) {
  val specs = remember {
    listOf(
      QuickActionSpec(
        type = QuickActionType.SCAN_DOCUMENT,
        titleRes = R.string.action_scan_document,
        subtitleRes = R.string.action_scan_document_sub,
        icon = Icons.Filled.DocumentScanner,
        accentColor = StudioColors.AccentSapphire,
      ),
      QuickActionSpec(
        type = QuickActionType.CREATE_PDF,
        titleRes = R.string.action_create_pdf,
        subtitleRes = R.string.action_create_pdf_sub,
        icon = Icons.Filled.NoteAdd,
        accentColor = StudioColors.AccentIndigo,
      ),
      QuickActionSpec(
        type = QuickActionType.EDIT_PDF,
        titleRes = R.string.action_edit_pdf,
        subtitleRes = R.string.action_edit_pdf_sub,
        icon = Icons.Filled.EditNote,
        accentColor = StudioColors.AccentRose,
      ),
      QuickActionSpec(
        type = QuickActionType.ORGANIZE_PAGES,
        titleRes = R.string.action_organize_pages,
        subtitleRes = R.string.action_organize_pages_sub,
        icon = Icons.Filled.ViewCarousel,
        accentColor = StudioColors.AccentAmber,
      ),
      QuickActionSpec(
        type = QuickActionType.COMPRESS_PDF,
        titleRes = R.string.action_compress_pdf,
        subtitleRes = R.string.action_compress_pdf_sub,
        icon = Icons.Filled.Compress,
        accentColor = StudioColors.AccentEmerald,
      ),
      QuickActionSpec(
        type = QuickActionType.CONVERT_DOCUMENTS,
        titleRes = R.string.action_convert_documents,
        subtitleRes = R.string.action_convert_documents_sub,
        icon = Icons.Filled.SwapHoriz,
        accentColor = StudioColors.AccentSlate,
      ),
    )
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    specs.chunked(2).forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowItems.forEach { spec ->
          QuickActionTile(
            spec = spec,
            onClick = { onActionClick(spec.type) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun QuickActionTile(
  spec: QuickActionSpec,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.965f else 1f,
    animationSpec = StudioMotion.tactileSpring(),
    label = "quick_action_scale",
  )
  val glassConfig = LocalStudioGlassConfig.current

  Surface(
    modifier = modifier
      .testTag("quick_action_${spec.type.id}")
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      },
    shape = StudioShapes.Card,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (glassConfig.highContrast) 1.25.dp else 1.dp,
      color = MaterialTheme.colorScheme.outlineVariant,
    ),
    shadowElevation = if (glassConfig.isDarkTheme) 0.dp else 2.dp,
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(spec.accentColor.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = spec.icon,
            contentDescription = null,
            tint = spec.accentColor,
            modifier = Modifier.size(21.dp),
          )
        }

        if (!spec.type.isImplementedRoute) {
          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .padding(horizontal = 7.dp, vertical = 3.dp),
          ) {
            Text(
              text = "P2",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(spec.titleRes),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = stringResource(spec.subtitleRes),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun FavoriteCompactCard(
  document: DocumentItem,
  onClick: () -> Unit,
) {
  val glassConfig = LocalStudioGlassConfig.current
  Surface(
    modifier = Modifier
      .width(214.dp)
      .testTag("home_favorite_card_${document.id}"),
    shape = StudioShapes.Card,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (glassConfig.highContrast) 1.25.dp else 1.dp,
      color = MaterialTheme.colorScheme.outlineVariant,
    ),
    shadowElevation = if (glassConfig.isDarkTheme) 0.dp else 2.dp,
  ) {
    Column(
      modifier = Modifier
        .clickable(role = Role.Button, onClick = onClick)
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        DocumentTypeBadge(type = document.type)
        Icon(
          imageVector = Icons.Filled.Star,
          contentDescription = null,
          tint = StudioColors.AccentAmber,
          modifier = Modifier.size(16.dp),
        )
      }

      Text(
        text = document.title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Text(
        text = "${document.folderName} • ${document.pageCount}p",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
