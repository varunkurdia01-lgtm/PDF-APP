package com.example.features.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.editor.EditorPagePlaceholder
import com.example.editor.EditorTool
import com.example.editor.EditorWorkspaceState
import com.example.domain.repository.DocumentRepository
import com.example.pdf.PdfEngineContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PdfEditorUiState(
  val workspace: EditorWorkspaceState = EditorWorkspaceState(),
  val showEngineNotice: Boolean = false,
  val activeActionLabel: String? = null,
)

class PdfEditorViewModel(
  private val documentRepository: DocumentRepository,
  private val pdfEngine: PdfEngineContract,
) : ViewModel() {

  private val _uiState = MutableStateFlow(
    PdfEditorUiState(
      workspace = buildWorkspaceState(
        documentId = null,
        title = "Studio Brand & Material System",
        totalPages = 6,
        engineConnected = pdfEngine.isRenderingAvailable,
      ),
    )
  )
  val uiState: StateFlow<PdfEditorUiState> = _uiState.asStateFlow()

  fun bindDocument(documentId: String?) {
    if (documentId.isNullOrBlank()) return
    viewModelScope.launch {
      val doc = documentRepository.observeDocumentById(documentId).firstOrNull()
      if (doc != null) {
        documentRepository.recordOpened(doc.id)
        _uiState.update { state ->
          state.copy(
            workspace = buildWorkspaceState(
              documentId = doc.id,
              title = doc.title,
              totalPages = doc.pageCount.coerceAtLeast(1),
              engineConnected = pdfEngine.isRenderingAvailable,
            ),
          )
        }
      }
    }
  }

  fun selectTool(tool: EditorTool) {
    _uiState.update { state ->
      val showOrganizer = tool == EditorTool.ORGANIZE
      state.copy(
        workspace = state.workspace.copy(
          activeTool = tool,
          showPageOrganizer = showOrganizer,
        ),
      )
    }
  }

  fun selectPage(pageNumber: Int) {
    _uiState.update { state ->
      val clamped = pageNumber.coerceIn(1, state.workspace.totalPages)
      state.copy(workspace = state.workspace.copy(currentPage = clamped))
    }
  }

  fun nextPage() {
    selectPage(_uiState.value.workspace.currentPage + 1)
  }

  fun previousPage() {
    selectPage(_uiState.value.workspace.currentPage - 1)
  }

  fun adjustZoom(deltaPercent: Int) {
    _uiState.update { state ->
      val nextZoom = (state.workspace.zoomPercent + deltaPercent).coerceIn(50, 200)
      state.copy(workspace = state.workspace.copy(zoomPercent = nextZoom))
    }
  }

  fun togglePageOrganizer() {
    _uiState.update { state ->
      val next = !state.workspace.showPageOrganizer
      state.copy(
        workspace = state.workspace.copy(
          showPageOrganizer = next,
          activeTool = if (next) EditorTool.ORGANIZE else EditorTool.SELECT,
        ),
      )
    }
  }

  fun requestEngineAction(actionLabel: String) {
    _uiState.update {
      it.copy(showEngineNotice = true, activeActionLabel = actionLabel)
    }
  }

  fun dismissNotice() {
    _uiState.update { it.copy(showEngineNotice = false, activeActionLabel = null) }
  }

  private fun buildWorkspaceState(
    documentId: String?,
    title: String,
    totalPages: Int,
    engineConnected: Boolean,
  ): EditorWorkspaceState {
    val visibleSlots = totalPages.coerceAtMost(24)
    val pages = (1..visibleSlots).map { index ->
      val section = when (index) {
        1 -> "Cover & Metadata"
        2 -> "Executive Summary"
        3 -> "Structured Layout"
        else -> "Section Sheet $index"
      }
      EditorPagePlaceholder(pageNumber = index, sectionLabel = section)
    }
    return EditorWorkspaceState(
      documentId = documentId,
      documentTitle = title,
      currentPage = 1,
      totalPages = totalPages,
      pages = pages,
      isEngineConnected = engineConnected,
    )
  }
}
