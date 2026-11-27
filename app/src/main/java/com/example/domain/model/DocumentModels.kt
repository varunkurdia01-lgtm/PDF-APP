package com.example.domain.model

enum class DocumentType(val badgeLabel: String) {
  PDF("PDF"),
  SCAN("SCAN"),
  DOCX("DOCX"),
  MARKDOWN("MD"),
  IMAGE("IMG"),
}

enum class DocumentSortOption(val label: String) {
  RECENT_DESC("Last Opened"),
  NAME_ASC("Name A–Z"),
  SIZE_DESC("Largest Size"),
  PAGES_DESC("Most Pages"),
}

enum class QuickActionType(
  val id: String,
  val isImplementedRoute: Boolean,
) {
  SCAN_DOCUMENT("scan_document", true),
  CREATE_PDF("create_pdf", false),
  EDIT_PDF("edit_pdf", true),
  ORGANIZE_PAGES("organize_pages", false),
  COMPRESS_PDF("compress_pdf", false),
  CONVERT_DOCUMENTS("convert_documents", false),
}

data class DocumentFolder(
  val id: String,
  val name: String,
  val accentKey: String,
  val itemCount: Int,
)

data class DocumentItem(
  val id: String,
  val title: String,
  val folderId: String,
  val folderName: String,
  val type: DocumentType,
  val pageCount: Int,
  val fileSizeBytes: Long,
  val lastModifiedLabel: String,
  val lastOpenedEpochMillis: Long,
  val isFavorite: Boolean,
  val summarySnippet: String,
  val accentToneIndex: Int,
)

data class StorageOverview(
  val isConnected: Boolean,
  val trackedDocumentsCount: Int,
  val statusLabel: String,
)
