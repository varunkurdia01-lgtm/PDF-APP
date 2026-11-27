package com.example.features.settings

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.model.AppThemeMode
import com.example.design_system.components.AppTopBar
import com.example.design_system.theme.LocalStudioGlassConfig
import com.example.design_system.theme.StudioShapes
import com.example.design_system.theme.StudioSpacing

@Composable
fun SettingsScreen(
  viewModel: SettingsViewModel,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val prefs = uiState.preferences
  val glassConfig = LocalStudioGlassConfig.current

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .navigationBarsPadding()
      .testTag("settings_screen_list"),
    contentPadding = PaddingValues(bottom = StudioSpacing.xxl),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item(key = "top_bar") {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        AppTopBar(
          title = stringResource(R.string.settings_title),
          subtitle = "Appearance, glass & workspace",
          onNavigateBack = onNavigateBack,
        )
      }
    }

    // Appearance Section
    item(key = "appearance_section") {
      SettingsSectionCard(
        title = stringResource(R.string.settings_section_appearance),
      ) {
        Text(
          text = stringResource(R.string.settings_theme_label),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(10.dp))

        ThemeModeSegmentedSelector(
          selected = prefs.themeMode,
          onSelect = viewModel::setThemeMode,
        )
      }
    }

    // Liquid Glass & Accessibility Section
    item(key = "glass_a11y_section") {
      SettingsSectionCard(
        title = stringResource(R.string.settings_section_glass_a11y),
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Verified,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.settings_about_glass_engine),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Text(
                text = glassConfig.engineStatusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SettingsSwitchRow(
          icon = Icons.Filled.LayersClear,
          title = stringResource(R.string.settings_reduced_transparency),
          subtitle = stringResource(R.string.settings_reduced_transparency_sub),
          checked = prefs.reduceTransparency,
          onCheckedChange = viewModel::setReduceTransparency,
          testTag = "settings_reduce_transparency_switch",
        )

        HorizontalDivider(
          modifier = Modifier.padding(vertical = 10.dp),
          color = MaterialTheme.colorScheme.outlineVariant,
        )

        SettingsSwitchRow(
          icon = Icons.Filled.Contrast,
          title = stringResource(R.string.settings_high_contrast),
          subtitle = stringResource(R.string.settings_high_contrast_sub),
          checked = prefs.highContrast,
          onCheckedChange = viewModel::setHighContrast,
          testTag = "settings_high_contrast_switch",
        )
      }
    }

    // Workspace Preferences Section
    item(key = "preferences_section") {
      SettingsSectionCard(
        title = stringResource(R.string.settings_section_preferences),
      ) {
        SettingsSwitchRow(
          icon = Icons.Filled.GridView,
          title = stringResource(R.string.settings_default_grid),
          subtitle = stringResource(R.string.settings_default_grid_sub),
          checked = prefs.defaultGridView,
          onCheckedChange = viewModel::setDefaultGridView,
          testTag = "settings_default_grid_switch",
        )

        HorizontalDivider(
          modifier = Modifier.padding(vertical = 10.dp),
          color = MaterialTheme.colorScheme.outlineVariant,
        )

        SettingsSwitchRow(
          icon = Icons.Filled.FolderCopy,
          title = stringResource(R.string.settings_preview_items),
          subtitle = stringResource(R.string.settings_preview_items_sub),
          checked = prefs.showSampleWorkspace,
          onCheckedChange = viewModel::setShowSampleWorkspace,
          testTag = "settings_sample_workspace_switch",
        )
      }
    }

    // Storage Placeholder Section
    item(key = "storage_section") {
      SettingsSectionCard(
        title = stringResource(R.string.settings_section_storage),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Storage,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(R.string.settings_storage_placeholder_title),
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = uiState.storageOverview.statusLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = stringResource(R.string.settings_storage_placeholder_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // About & License Notices Section
    item(key = "about_section") {
      SettingsSectionCard(
        title = stringResource(R.string.settings_section_about),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(R.string.settings_about_version),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.settings_about_license),
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(R.string.settings_about_license_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SettingsSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  val glassConfig = LocalStudioGlassConfig.current
  Column(
    modifier = Modifier
      .widthIn(max = 720.dp)
      .fillMaxWidth()
      .padding(horizontal = StudioSpacing.ScreenHorizontal, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = title.uppercase(),
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 4.dp),
    )

    Surface(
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
          .padding(16.dp),
      ) {
        content()
      }
    }
  }
}

@Composable
private fun ThemeModeSegmentedSelector(
  selected: AppThemeMode,
  onSelect: (AppThemeMode) -> Unit,
) {
  val options = listOf(
    Triple(AppThemeMode.SYSTEM, R.string.settings_theme_system, Icons.Filled.SettingsBrightness),
    Triple(AppThemeMode.LIGHT, R.string.settings_theme_light, Icons.Filled.LightMode),
    Triple(AppThemeMode.DARK, R.string.settings_theme_dark, Icons.Filled.DarkMode),
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(StudioShapes.Button)
      .background(MaterialTheme.colorScheme.surfaceVariant)
      .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    options.forEach { (mode, labelRes, icon) ->
      val isSelected = selected == mode
      Row(
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(14.dp))
          .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
          .testTag("theme_mode_${mode.name.lowercase()}")
          .clickable(role = Role.RadioButton) { onSelect(mode) }
          .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(17.dp),
        )
        Text(
          text = stringResource(labelRes),
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
          ),
          color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun SettingsSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(role = Role.Switch) { onCheckedChange(!checked) }
      .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceVariant),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
