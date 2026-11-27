package com.example.features.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.DocumentItem
import com.example.domain.model.DocumentSortOption
import com.example.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
  val favorites: List<DocumentItem> = emptyList(),
  val sortOption: DocumentSortOption = DocumentSortOption.RECENT_DESC,
)

class FavoritesViewModel(
  private val documentRepository: DocumentRepository,
) : ViewModel() {

  private val sortOption = MutableStateFlow(DocumentSortOption.RECENT_DESC)

  val uiState: StateFlow<FavoritesUiState> =
    combine(
      documentRepository.observeDocuments(),
      sortOption,
    ) { docs, sort ->
      val starred = docs.filter { it.isFavorite }
      val sorted = when (sort) {
        DocumentSortOption.RECENT_DESC -> starred.sortedByDescending { it.lastOpenedEpochMillis }
        DocumentSortOption.NAME_ASC -> starred.sortedBy { it.title.lowercase() }
        DocumentSortOption.SIZE_DESC -> starred.sortedByDescending { it.fileSizeBytes }
        DocumentSortOption.PAGES_DESC -> starred.sortedByDescending { it.pageCount }
      }
      FavoritesUiState(favorites = sorted, sortOption = sort)
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = FavoritesUiState(),
    )

  fun updateSortOption(option: DocumentSortOption) {
    sortOption.value = option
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
}
