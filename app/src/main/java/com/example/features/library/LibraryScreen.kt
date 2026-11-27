package com.example.features.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.design_system.components.AppGlassChip
import com.example.design_system.components.AppGlassIconButton
import com.example.design_system.components.AppTopBar
import com.example.design_system.components.DocumentCard
import com.example.design_system.components.EmptyState
import com.example.design_system.components.SectionHeader
import com.example.design_system.theme.LocalStudioGlassConfig
import com.example.design_system.theme.StudioColors
import com.example.design_system.theme.StudioShapes
import com.example.design_system.theme.StudioSpacing
import com.example.domain.model.DocumentFolder
import com.example.domain.model.DocumentSortOption
import com.example.domain.model.DocumentType

@Composable
fun LibraryScreen(
  viewModel: LibraryViewModel,
  focusSearch: Boolean,
  initialFolderId: String?,
  onOpenEditor: (String) -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var sortMenuExpanded by remember { mutableStateOf(false) }
  val searchFocusRequester = remember { FocusRequester() }

  LaunchedEffect(initialFolderId) {
    viewModel.setInitialFolder(initialFolderId)
  }

  LaunchedEffect(focusSearch) {
    if (focusSearch) {
      runCatching { searchFocusRequester.requestFocus() }
    }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("library_document_list"),
    contentPadding = PaddingValues(bottom = StudioSpacing.FloatingBottomClearance),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item(key = "top_bar") {
      Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
        AppTopBar(
          title = stringResource(R.string.library_title),
          subtitle = "${uiState.documents.size} documents",
          actions = {
            AppGlassIconButton(
              icon = if (uiState.isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Filled.GridView,
              contentDescription = stringResource(
                if (uiState.isGridView) R.string.library_view_list else R.string.library_view_grid
              ),
              onClick = viewModel::toggleViewMode,
              size = 44.dp,
              testTag = "library_view_toggle_button",
            )
            AppGlassIconButton(
              icon = Icons.Filled.Settings,
              contentDescription = stringResource(R.string.home_profile_settings_cd),
              onClick = onOpenSettings,
              size = 44.dp,
              testTag = "library_settings_button",
            )
          },
        )
      }
    }

    item(key = "search_bar") {
      Box(
        modifier = Modifier
          .widthIn(max = 760.dp)
          .fillMaxWidth()
          .padding(horizontal = StudioSpacing.ScreenHorizontal),
      ) {
        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = viewModel::updateSearchQuery,
          modifier = Modifier
            .fillMaxWidth()
            .focusRequester(searchFocusRequester)
            .testTag("library_search_input"),
          placeholder = {
            Text(
              text = stringResource(R.string.home_search_placeholder),
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          trailingIcon = {
            if (uiState.searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { viewModel.updateSearchQuery("") },
                modifier = Modifier.testTag("library_search_clear_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = stringResource(R.string.cd_clear_search),
                )
              }
            }
          },
          singleLine = true,
          shape = StudioShapes.Button,
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
        )
      }
    }

    item(key = "folders_strip") {
      Column(
        modifier = Modifier
          .widthIn(max = 760.dp)
          .fillMaxWidth()
          .padding(top = StudioSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SectionHeader(
          title = stringResource(R.string.library_folders),
          actionLabel = if (uiState.selectedFolderId != null) stringResource(R.string.library_all_documents) else null,
          onActionClick = { viewModel.selectFolder(null) },
          modifier = Modifier.padding(horizontal = StudioSpacing.ScreenHorizontal),
        )

        LazyRow(
          contentPadding = PaddingValues(horizontal = StudioSpacing.ScreenHorizontal),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(uiState.folders, key = { it.id }) { folder ->
            FolderTile(
              folder = folder,
              selected = uiState.selectedFolderId == folder.id,
              onClick = { viewModel.selectFolder(folder.id) },
            )
          }
        }
      }
    }

    item(key = "filters_and_sort") {
      Row(
        modifier = Modifier
          .widthIn(max = 760.dp)
          .fillMaxWidth()
          .padding(top = StudioSpacing.lg, bottom = StudioSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LazyRow(
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(start = StudioSpacing.ScreenHorizontal, end = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item(key = "type_all") {
            AppGlassChip(
              label = "All",
              selected = uiState.selectedTypeFilter == null,
              onClick = { viewModel.selectTypeFilter(null) },
              testTag = "filter_type_all",
            )
          }
          items(
            listOf(DocumentType.PDF, DocumentType.SCAN, DocumentType.DOCX, DocumentType.MARKDOWN),
            key = { it.name },
          ) { type ->
            AppGlassChip(
              label = type.badgeLabel,
              selected = uiState.selectedTypeFilter == type,
              onClick = { viewModel.selectTypeFilter(type) },
              testTag = "filter_type_${type.name.lowercase()}",
            )
          }
        }

        Box(modifier = Modifier.padding(end = StudioSpacing.ScreenHorizontal)) {
          AppGlassChip(
            label = uiState.sortOption.label,
            selected = false,
            leadingIcon = Icons.AutoMirrored.Filled.Sort,
            onClick = { sortMenuExpanded = true },
            testTag = "library_sort_button",
          )
          DropdownMenu(
            expanded = sortMenuExpanded,
            onDismissRequest = { sortMenuExpanded = false },
          ) {
            DocumentSortOption.entries.forEach { option ->
              DropdownMenuItem(
                text = {
                  Text(
                    text = option.label,
                    fontWeight = if (option == uiState.sortOption) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (option == uiState.sortOption) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                  )
                },
                onClick = {
                  viewModel.updateSortOption(option)
                  sortMenuExpanded = false
                },
              )
            }
          }
        }
      }
    }

    if (uiState.documents.isEmpty()) {
      item(key = "empty_library") {
        Box(
          modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .padding(horizontal = StudioSpacing.ScreenHorizontal, vertical = 12.dp),
        ) {
          EmptyState(
            icon = Icons.Outlined.FolderOpen,
            title = stringResource(R.string.library_empty_title),
            message = stringResource(R.string.library_empty_message),
            actionLabel = if (uiState.hasActiveFilters) stringResource(R.string.library_clear_filters) else null,
            onAction = if (uiState.hasActiveFilters) viewModel::clearFilters else null,
            actionTestTag = "library_clear_filters_button",
          )
        }
      }
    } else if (uiState.isGridView) {
      val rows = uiState.documents.chunked(2)
      items(rows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
        Row(
          modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .padding(horizontal = StudioSpacing.ScreenHorizontal, vertical = 5.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          pair.forEach { doc ->
            DocumentCard(
              document = doc,
              isGrid = true,
              onClick = {
                viewModel.onDocumentOpened(doc.id)
                onOpenEditor(doc.id)
              },
              onToggleFavorite = { viewModel.onToggleFavorite(doc.id) },
              modifier = Modifier.weight(1f),
            )
          }
          if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    } else {
      items(uiState.documents, key = { it.id }) { doc ->
        Box(
          modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .padding(horizontal = StudioSpacing.ScreenHorizontal, vertical = 5.dp),
        ) {
          DocumentCard(
            document = doc,
            isGrid = false,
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
}

@Composable
private fun FolderTile(
  folder: DocumentFolder,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val accent = when (folder.accentKey) {
    "sapphire" -> StudioColors.AccentSapphire
    "indigo" -> StudioColors.AccentIndigo
    "emerald" -> StudioColors.AccentEmerald
    else -> StudioColors.AccentSlate
  }
  val glassConfig = LocalStudioGlassConfig.current

  Surface(
    modifier = Modifier
      .width(138.dp)
      .testTag("folder_tile_${folder.id}"),
    shape = StudioShapes.CardSmall,
    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (selected || glassConfig.highContrast) 1.25.dp else 1.dp,
      color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    ),
  ) {
    Column(
      modifier = Modifier
        .clickable(role = Role.Button, onClick = onClick)
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Folder,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(19.dp),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = folder.name,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (folder.itemCount == 1) "1 file" else "${folder.itemCount} files",
          style = MaterialTheme.typography.labelSmall,
          color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
