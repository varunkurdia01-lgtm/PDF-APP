package com.example.navigation

object StudioRoutes {
  const val HOME = "home"
  const val LIBRARY = "library"
  const val LIBRARY_WITH_SEARCH = "library?focusSearch={focusSearch}&folderId={folderId}"
  const val RECENT = "recent"
  const val FAVORITES = "favorites"
  const val SCANNER_STUDIO = "scanner_studio"
  const val PDF_EDITOR = "pdf_editor?documentId={documentId}"
  const val SETTINGS = "settings"

  fun library(focusSearch: Boolean = false, folderId: String? = null): String {
    val folderParam = folderId ?: ""
    return "library?focusSearch=$focusSearch&folderId=$folderParam"
  }

  fun pdfEditor(documentId: String? = null): String {
    val docParam = documentId ?: ""
    return "pdf_editor?documentId=$docParam"
  }
}

enum class TopLevelDestination(
  val route: String,
  val baseRoute: String,
) {
  HOME(StudioRoutes.HOME, StudioRoutes.HOME),
  LIBRARY(StudioRoutes.library(), StudioRoutes.LIBRARY),
  RECENT(StudioRoutes.RECENT, StudioRoutes.RECENT),
  FAVORITES(StudioRoutes.FAVORITES, StudioRoutes.FAVORITES),
}
