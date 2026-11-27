package com.example.features.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.DocumentFolder
import com.example.domain.model.DocumentItem
import com.example.domain.model.DocumentSortOption
import com.example.domain.model.DocumentType
import com.example.domain.repository.DocumentRepository
import com.example.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
  val folders: List<DocumentFolder> = emptyList(),
  val documents: List<DocumentItem> = emptyList(),
  val selectedFolderId: String? = null,
  val selectedTypeFilter: DocumentType? = null,
  val sortOption: DocumentSortOption = DocumentSortOption.RECENT_DESC,
  val searchQuery: String = "",
  val isGridView: Boolean = false,
  val hasActiveFilters: Boolean = false,
)

class LibraryViewModel(
  private val documentRepository: DocumentRepository,
  private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

  private val selectedFolderId = MutableStateFlow<String?>(null)
  private val selectedTypeFilter = MutableStateFlow<DocumentType?>(null)
  private val sortOption = MutableStateFlow(DocumentSortOption.RECENT_DESC)
  private val searchQuery = MutableStateFlow("")
  private val isGridViewOverride = MutableStateFlow<Boolean?>(null)

  init {
    viewModelScope.launch {
      val prefs = preferencesRepository.preferences.first()
      if (isGridViewOverride.value == null) {
        isGridViewOverride.value = prefs.defaultGridView
      }
    }
  }

  private val filterState = combine(
    selectedFolderId,
    selectedTypeFilter,
    sortOption,
    searchQuery,
    isGridViewOverride,
  ) { folderId, typeFilter, sort, query, gridOverride ->
    FilterParams(folderId, typeFilter, sort, query, gridOverride)
  }

  val uiState: StateFlow<LibraryUiState> =
    combine(
      documentRepository.observeFolders(),
      documentRepository.observeDocuments(),
      preferencesRepository.preferences,
      filterState,
    ) { folders, allDocs, prefs, filters ->
      val query = filters.query.trim()
      val filtered = allDocs
        .asSequence()
        .filter { doc -> filters.folderId == null || doc.folderId == filters.folderId }
        .filter { doc -> filters.typeFilter == null || doc.type == filters.typeFilter }
        .filter { doc ->
          query.isEmpty() ||
            doc.title.contains(query, ignoreCase = true) ||
            doc.folderName.contains(query, ignoreCase = true) ||
            doc.type.badgeLabel.contains(query, ignoreCase = true) ||
            doc.summarySnippet.contains(query, ignoreCase = true)
        }
        .let { seq ->
          when (filters.sort) {
            DocumentSortOption.RECENT_DESC -> seq.sortedByDescending { it.lastOpenedEpochMillis }
            DocumentSortOption.NAME_ASC -> seq.sortedBy { it.title.lowercase() }
            DocumentSortOption.SIZE_DESC -> seq.sortedByDescending { it.fileSizeBytes }
            DocumentSortOption.PAGES_DESC -> seq.sortedByDescending { it.pageCount }
          }
        }
        .toList()

      LibraryUiState(
        folders = folders,
        documents = filtered,
        selectedFolderId = filters.folderId,
        selectedTypeFilter = filters.typeFilter,
        sortOption = filters.sort,
        searchQuery = filters.query,
        isGridView = filters.gridOverride ?: prefs.defaultGridView,
        hasActiveFilters = filters.folderId != null || filters.typeFilter != null || query.isNotEmpty(),
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = LibraryUiState(),
    )

  fun selectFolder(folderId: String?) {
    selectedFolderId.value = if (selectedFolderId.value == folderId) null else folderId
  }

  fun setInitialFolder(folderId: String?) {
    if (!folderId.isNullOrBlank()) {
      selectedFolderId.value = folderId
    }
  }

  fun selectTypeFilter(type: DocumentType?) {
    selectedTypeFilter.value = if (selectedTypeFilter.value == type) null else type
  }

  fun updateSortOption(option: DocumentSortOption) {
    sortOption.value = option
  }

  fun updateSearchQuery(query: String) {
    searchQuery.value = query
  }

  fun toggleViewMode() {
    val current = uiState.value.isGridView
    isGridViewOverride.value = !current
  }

  fun clearFilters() {
    selectedFolderId.value = null
    selectedTypeFilter.value = null
    searchQuery.value = ""
  }

  fun onToggleFavorite(documentId: String) {
    viewModelScope.launch {
      documentRepository.toggleFavorite(documentId)
    }
  }

  fun onDocumentOpened(documentId: String) {
    viewModelScope.launch {
      documentRepository.recordOpened(documentId)
    }
  }

  private data class FilterParams(
    val folderId: String?,
    val typeFilter: DocumentType?,
    val sort: DocumentSortOption,
    val query: String,
    val gridOverride: Boolean?,
  )
}
