package com.example.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.model.AppPreferences
import com.example.core.model.AppThemeMode
import com.example.domain.model.StorageOverview
import com.example.domain.repository.DocumentRepository
import com.example.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
  val preferences: AppPreferences = AppPreferences(),
  val storageOverview: StorageOverview = StorageOverview(
    isConnected = false,
    trackedDocumentsCount = 0,
    statusLabel = "Storage engine not yet connected (Phase 1)",
  ),
)

class SettingsViewModel(
  private val preferencesRepository: PreferencesRepository,
  private val documentRepository: DocumentRepository,
) : ViewModel() {

  val uiState: StateFlow<SettingsUiState> =
    combine(
      preferencesRepository.preferences,
      documentRepository.observeStorageOverview(),
    ) { prefs, storage ->
      SettingsUiState(preferences = prefs, storageOverview = storage)
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = SettingsUiState(),
    )

  fun setThemeMode(mode: AppThemeMode) {
    viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
  }

  fun setReduceTransparency(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setReduceTransparency(enabled) }
  }

  fun setHighContrast(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setHighContrast(enabled) }
  }

  fun setDefaultGridView(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setDefaultGridView(enabled) }
  }

  fun setShowSampleWorkspace(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowSampleWorkspace(enabled) }
  }
}
