package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.AppPreferences
import com.example.core.model.AppThemeMode
import com.example.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.documentStudioDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "document_studio_preferences"
)

class DataStorePreferencesRepository(
  private val context: Context,
) : PreferencesRepository {

  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val REDUCE_TRANSPARENCY = booleanPreferencesKey("reduce_transparency")
    val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
    val DEFAULT_GRID_VIEW = booleanPreferencesKey("default_grid_view")
    val SHOW_SAMPLE_WORKSPACE = booleanPreferencesKey("show_sample_workspace")
  }

  override val preferences: Flow<AppPreferences> =
    context.documentStudioDataStore.data.map { prefs ->
      val modeName = prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.name
      val mode = runCatching { AppThemeMode.valueOf(modeName) }.getOrDefault(AppThemeMode.SYSTEM)
      AppPreferences(
        themeMode = mode,
        reduceTransparency = prefs[Keys.REDUCE_TRANSPARENCY] ?: false,
        highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
        defaultGridView = prefs[Keys.DEFAULT_GRID_VIEW] ?: false,
        showSampleWorkspace = prefs[Keys.SHOW_SAMPLE_WORKSPACE] ?: true,
      )
    }

  override suspend fun setThemeMode(mode: AppThemeMode) {
    context.documentStudioDataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = mode.name
    }
  }

  override suspend fun setReduceTransparency(enabled: Boolean) {
    context.documentStudioDataStore.edit { prefs ->
      prefs[Keys.REDUCE_TRANSPARENCY] = enabled
    }
  }

  override suspend fun setHighContrast(enabled: Boolean) {
    context.documentStudioDataStore.edit { prefs ->
      prefs[Keys.HIGH_CONTRAST] = enabled
    }
  }

  override suspend fun setDefaultGridView(enabled: Boolean) {
    context.documentStudioDataStore.edit { prefs ->
      prefs[Keys.DEFAULT_GRID_VIEW] = enabled
    }
  }

  override suspend fun setShowSampleWorkspace(enabled: Boolean) {
    context.documentStudioDataStore.edit { prefs ->
      prefs[Keys.SHOW_SAMPLE_WORKSPACE] = enabled
    }
  }
}
