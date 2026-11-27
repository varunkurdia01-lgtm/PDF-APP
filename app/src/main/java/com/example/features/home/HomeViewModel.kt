package com.example.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.result.FutureCapabilityNotice
import com.example.domain.model.DocumentItem
import com.example.domain.model.QuickActionType
import com.example.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
  val recentDocuments: List<DocumentItem> = emptyList(),
  val favoriteDocuments: List<DocumentItem> = emptyList(),
  val totalDocumentCount: Int = 0,
  val activeNotice: FutureCapabilityNotice? = null,
)

class HomeViewModel(
  private val documentRepository: DocumentRepository,
) : ViewModel() {

  private val activeNotice = MutableStateFlow<FutureCapabilityNotice?>(null)

  val uiState: StateFlow<HomeUiState> =
    combine(
      documentRepository.observeDocuments(),
      activeNotice,
    ) { docs, notice ->
      HomeUiState(
        recentDocuments = docs.sortedByDescending { it.lastOpenedEpochMillis }.take(4),
        favoriteDocuments = docs.filter { it.isFavorite }.take(4),
        totalDocumentCount = docs.size,
        activeNotice = notice,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = HomeUiState(),
    )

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

  fun onUnimplementedQuickAction(action: QuickActionType) {
    val notice = when (action) {
      QuickActionType.CREATE_PDF -> FutureCapabilityNotice(
        title = "Create PDF",
        moduleName = "pdf module",
        description = "Creating blank PDFs or assembling new documents from images is scheduled for Phase 2 once the native PDF composer engine is integrated.",
      )
      QuickActionType.ORGANIZE_PAGES -> FutureCapabilityNotice(
        title = "Organize Pages",
        moduleName = "editor + pdf modules",
        description = "Drag-to-reorder, split, merge, and rotate PDF pages will connect to the PDF engine in Phase 2. You can preview the visual layout inside PDF Editor now.",
      )
      QuickActionType.COMPRESS_PDF -> FutureCapabilityNotice(
        title = "Compress PDF",
        moduleName = "export module",
        description = "Lossless and balanced PDF size optimization pipelines are intentionally deferred from Phase 1 and will arrive in a future build.",
      )
      QuickActionType.CONVERT_DOCUMENTS -> FutureCapabilityNotice(
        title = "Convert Documents",
        moduleName = "export module",
        description = "Cross-format conversion (PDF, PDF/A, PNG, DOCX) is not yet implemented in this foundation build.",
      )
      QuickActionType.SCAN_DOCUMENT, QuickActionType.EDIT_PDF -> null
    }
    activeNotice.value = notice
  }

  fun dismissNotice() {
    activeNotice.value = null
  }
}
