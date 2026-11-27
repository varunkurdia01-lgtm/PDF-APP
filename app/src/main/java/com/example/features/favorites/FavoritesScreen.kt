package com.example.features.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.design_system.components.AppGlassChip
import com.example.design_system.components.AppGlassIconButton
import com.example.design_system.components.AppTopBar
import com.example.design_system.components.DocumentCard
import com.example.design_system.components.EmptyState
import com.example.design_system.theme.StudioSpacing
import com.example.domain.model.DocumentSortOption

@Composable
fun FavoritesScreen(
  viewModel: FavoritesViewModel,
  onOpenEditor: (String) -> Unit,
  onBrowseLibrary: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("favorites_documents_list"),
    contentPadding = PaddingValues(bottom = StudioSpacing.FloatingBottomClearance),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item(key = "top_bar") {
      Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
        AppTopBar(
          title = stringResource(R.string.favorites_title),
          subtitle = stringResource(R.string.favorites_subtitle),
          actions = {
            AppGlassIconButton(
              icon = Icons.Filled.Settings,
              contentDescription = stringResource(R.string.home_profile_settings_cd),
              onClick = onOpenSettings,
              size = 44.dp,
              testTag = "favorites_settings_button",
            )
          },
        )
      }
    }

    if (uiState.favorites.isNotEmpty()) {
      item(key = "sort_chips") {
        LazyRow(
          modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .padding(bottom = StudioSpacing.sm),
          contentPadding = PaddingValues(horizontal = StudioSpacing.ScreenHorizontal),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(DocumentSortOption.entries, key = { it.name }) { option ->
            AppGlassChip(
              label = option.label,
              selected = uiState.sortOption == option,
              onClick = { viewModel.updateSortOption(option) },
              testTag = "favorites_sort_${option.name.lowercase()}",
            )
          }
        }
      }

      items(uiState.favorites, key = { it.id }) { doc ->
        Box(
          modifier = Modifier
            .widthIn(max = 760.dp)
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
    } else {
      item(key = "empty_favorites") {
        Box(
          modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .padding(horizontal = StudioSpacing.ScreenHorizontal, vertical = 16.dp),
        ) {
          EmptyState(
            icon = Icons.Outlined.StarBorder,
            title = stringResource(R.string.favorites_empty_title),
            message = stringResource(R.string.favorites_empty_message),
            actionLabel = stringResource(R.string.favorites_browse_library),
            onAction = onBrowseLibrary,
            actionTestTag = "favorites_browse_library_button",
          )
        }
      }
    }
  }
}
