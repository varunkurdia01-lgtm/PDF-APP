package com.example.features.recent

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

data class RecentUiState(
  val documents: List<DocumentItem> = emptyList(),
  val sortOption: DocumentSortOption = DocumentSortOption.RECENT_DESC,
)

class RecentViewModel(
  private val documentRepository: DocumentRepository,
) : ViewModel() {

  private val sortOption = MutableStateFlow(DocumentSortOption.RECENT_DESC)

  val uiState: StateFlow<RecentUiState> =
    combine(
      documentRepository.observeDocuments(),
      sortOption,
    ) { docs, sort ->
      val sorted = when (sort) {
        DocumentSortOption.RECENT_DESC -> docs.sortedByDescending { it.lastOpenedEpochMillis }
        DocumentSortOption.NAME_ASC -> docs.sortedBy { it.title.lowercase() }
        DocumentSortOption.SIZE_DESC -> docs.sortedByDescending { it.fileSizeBytes }
        DocumentSortOption.PAGES_DESC -> docs.sortedByDescending { it.pageCount }
      }
      RecentUiState(documents = sorted, sortOption = sort)
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = RecentUiState(),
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
