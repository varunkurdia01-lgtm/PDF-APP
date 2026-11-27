package com.example.data.repository

import com.example.domain.model.DocumentFolder
import com.example.domain.model.DocumentItem
import com.example.domain.model.DocumentType
import com.example.domain.model.StorageOverview
import com.example.domain.repository.DocumentRepository
import com.example.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Phase 1 foundation repository providing deterministic workspace metadata for UI verification
 * without performing real file I/O or fake document processing.
 *
 * Users can toggle "Show Sample Workspace Items" off in Settings to inspect empty states across
 * Library, Recent, and Favorites.
 */
class FoundationDocumentRepository(
  private val preferencesRepository: PreferencesRepository,
) : DocumentRepository {

  private val foundationDocuments = MutableStateFlow(seedFoundationWorkspace())

  override fun observeDocuments(): Flow<List<DocumentItem>> =
    combine(
      foundationDocuments,
      preferencesRepository.preferences.map { it.showSampleWorkspace },
    ) { docs, showSample ->
      if (showSample) docs else emptyList()
    }

  override fun observeFolders(): Flow<List<DocumentFolder>> =
    observeDocuments().map { docs ->
      listOf(
        DocumentFolder(
          id = FOLDER_CONTRACTS,
          name = "Contracts",
          accentKey = "sapphire",
          itemCount = docs.count { it.folderId == FOLDER_CONTRACTS },
        ),
        DocumentFolder(
          id = FOLDER_DESIGN,
          name = "Design Specs",
          accentKey = "indigo",
          itemCount = docs.count { it.folderId == FOLDER_DESIGN },
        ),
        DocumentFolder(
          id = FOLDER_FINANCE,
          name = "Finance",
          accentKey = "emerald",
          itemCount = docs.count { it.folderId == FOLDER_FINANCE },
        ),
        DocumentFolder(
          id = FOLDER_ARCHIVE,
          name = "Archive",
          accentKey = "slate",
          itemCount = docs.count { it.folderId == FOLDER_ARCHIVE },
        ),
      )
    }

  override fun observeDocumentById(documentId: String): Flow<DocumentItem?> =
    observeDocuments().map { list -> list.firstOrNull { it.id == documentId } }

  override fun observeStorageOverview(): Flow<StorageOverview> =
    observeDocuments().map { docs ->
      StorageOverview(
        isConnected = false,
        trackedDocumentsCount = docs.size,
        statusLabel = "Storage engine not yet connected (Phase 1)",
      )
    }

  override suspend fun toggleFavorite(documentId: String) {
    foundationDocuments.update { list ->
      list.map { doc ->
        if (doc.id == documentId) doc.copy(isFavorite = !doc.isFavorite) else doc
      }
    }
  }

  override suspend fun recordOpened(documentId: String) {
    val now = System.currentTimeMillis()
    foundationDocuments.update { list ->
      list.map { doc ->
        if (doc.id == documentId) {
          doc.copy(lastOpenedEpochMillis = now, lastModifiedLabel = "Just opened")
        } else {
          doc
        }
      }
    }
  }

  companion object {
    const val FOLDER_CONTRACTS = "contracts"
    const val FOLDER_DESIGN = "design"
    const val FOLDER_FINANCE = "finance"
    const val FOLDER_ARCHIVE = "archive"

    private fun seedFoundationWorkspace(): List<DocumentItem> {
      val baseEpoch = 1_764_240_000_000L
      return listOf(
        DocumentItem(
          id = "doc-architecture-brief",
          title = "Studio Brand & Material System",
          folderId = FOLDER_DESIGN,
          folderName = "Design Specs",
          type = DocumentType.PDF,
          pageCount = 18,
          fileSizeBytes = 4_820_000L,
          lastModifiedLabel = "Today, 09:40",
          lastOpenedEpochMillis = baseEpoch - 10_000L,
          isFavorite = true,
          summarySnippet = "Typography grids, optical glass tokens, and print margins.",
          accentToneIndex = 0,
        ),
        DocumentItem(
          id = "doc-msa-agreement",
          title = "Master Services Agreement 2026",
          folderId = FOLDER_CONTRACTS,
          folderName = "Contracts",
          type = DocumentType.PDF,
          pageCount = 12,
          fileSizeBytes = 1_940_000L,
          lastModifiedLabel = "Yesterday",
          lastOpenedEpochMillis = baseEpoch - 86_400_000L,
          isFavorite = true,
          summarySnippet = "Mutual confidentiality, deliverables schedule, and review clauses.",
          accentToneIndex = 1,
        ),
        DocumentItem(
          id = "doc-receipt-scan",
          title = "Studio Hardware Invoice #4082",
          folderId = FOLDER_FINANCE,
          folderName = "Finance",
          type = DocumentType.SCAN,
          pageCount = 3,
          fileSizeBytes = 2_610_000L,
          lastModifiedLabel = "Nov 24",
          lastOpenedEpochMillis = baseEpoch - 259_200_000L,
          isFavorite = false,
          summarySnippet = "Multi-page scanned equipment invoice awaiting archival.",
          accentToneIndex = 2,
        ),
        DocumentItem(
          id = "doc-q4-summary",
          title = "Q4 Operating Forecast",
          folderId = FOLDER_FINANCE,
          folderName = "Finance",
          type = DocumentType.DOCX,
          pageCount = 9,
          fileSizeBytes = 890_000L,
          lastModifiedLabel = "Nov 21",
          lastOpenedEpochMillis = baseEpoch - 518_400_000L,
          isFavorite = false,
          summarySnippet = "Quarterly revenue projection and capital allocation tables.",
          accentToneIndex = 3,
        ),
        DocumentItem(
          id = "doc-nda-mutual",
          title = "Vendor Mutual NDA — Draft",
          folderId = FOLDER_CONTRACTS,
          folderName = "Contracts",
          type = DocumentType.PDF,
          pageCount = 5,
          fileSizeBytes = 640_000L,
          lastModifiedLabel = "Nov 18",
          lastOpenedEpochMillis = baseEpoch - 777_600_000L,
          isFavorite = false,
          summarySnippet = "Standard two-way disclosure framework ready for signature review.",
          accentToneIndex = 1,
        ),
        DocumentItem(
          id = "doc-field-notes",
          title = "Editorial Layout Notes",
          folderId = FOLDER_DESIGN,
          folderName = "Design Specs",
          type = DocumentType.MARKDOWN,
          pageCount = 4,
          fileSizeBytes = 148_000L,
          lastModifiedLabel = "Nov 14",
          lastOpenedEpochMillis = baseEpoch - 1_123_200_000L,
          isFavorite = false,
          summarySnippet = "Baseline spacing rhythm and dynamic type scale benchmarks.",
          accentToneIndex = 0,
        ),
      )
    }
  }
}
