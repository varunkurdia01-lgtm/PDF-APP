package com.example.domain.repository

import com.example.core.model.AppPreferences
import com.example.core.model.AppThemeMode
import com.example.domain.model.DocumentFolder
import com.example.domain.model.DocumentItem
import com.example.domain.model.StorageOverview
import kotlinx.coroutines.flow.Flow

interface DocumentRepository {
  fun observeDocuments(): Flow<List<DocumentItem>>
  fun observeFolders(): Flow<List<DocumentFolder>>
  fun observeDocumentById(documentId: String): Flow<DocumentItem?>
  fun observeStorageOverview(): Flow<StorageOverview>
  suspend fun toggleFavorite(documentId: String)
  suspend fun recordOpened(documentId: String)
}

interface PreferencesRepository {
  val preferences: Flow<AppPreferences>
  suspend fun setThemeMode(mode: AppThemeMode)
  suspend fun setReduceTransparency(enabled: Boolean)
  suspend fun setHighContrast(enabled: Boolean)
  suspend fun setDefaultGridView(enabled: Boolean)
  suspend fun setShowSampleWorkspace(enabled: Boolean)
}
