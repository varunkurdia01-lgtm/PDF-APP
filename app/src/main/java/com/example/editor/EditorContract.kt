package com.example.editor

enum class EditorTool(val label: String) {
  SELECT("Select"),
  ANNOTATE("Annotate"),
  HIGHLIGHT("Highlight"),
  TEXT("Text"),
  SIGN("Sign"),
  ORGANIZE("Pages"),
}

data class EditorPagePlaceholder(
  val pageNumber: Int,
  val sectionLabel: String,
  val dimensionsLabel: String = "A4 • 595 × 842 pt",
)

data class EditorWorkspaceState(
  val documentId: String? = null,
  val documentTitle: String = "Untitled Workspace",
  val currentPage: Int = 1,
  val totalPages: Int = 6,
  val activeTool: EditorTool = EditorTool.SELECT,
  val zoomPercent: Int = 100,
  val showPageOrganizer: Boolean = false,
  val pages: List<EditorPagePlaceholder> = emptyList(),
  val isEngineConnected: Boolean = false,
)
