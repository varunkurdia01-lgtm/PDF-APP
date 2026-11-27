package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.core.dispatcher.DefaultDispatcherProvider
import com.example.core.dispatcher.DispatcherProvider
import com.example.data.preferences.DataStorePreferencesRepository
import com.example.data.repository.FoundationDocumentRepository
import com.example.domain.repository.DocumentRepository
import com.example.domain.repository.PreferencesRepository
import com.example.export.ExportEngineContract
import com.example.export.UnimplementedExportEngine
import com.example.features.editor.PdfEditorViewModel
import com.example.features.favorites.FavoritesViewModel
import com.example.features.home.HomeViewModel
import com.example.features.library.LibraryViewModel
import com.example.features.recent.RecentViewModel
import com.example.features.scanner.ScannerStudioViewModel
import com.example.features.settings.SettingsViewModel
import com.example.pdf.PdfEngineContract
import com.example.pdf.UnimplementedPdfEngine
import com.example.scanner.ScannerEngineContract
import com.example.scanner.UnimplementedScannerEngine

/**
 * Lightweight constructor-injection container keeping dependencies cleanly separated across
 * core, data, domain, scanner, pdf, export, and feature layers.
 */
class AppContainer(appContext: Context) {
  val dispatchers: DispatcherProvider = DefaultDispatcherProvider()
  val preferencesRepository: PreferencesRepository = DataStorePreferencesRepository(appContext)
  val documentRepository: DocumentRepository = FoundationDocumentRepository(preferencesRepository)
  val scannerEngine: ScannerEngineContract = UnimplementedScannerEngine()
  val pdfEngine: PdfEngineContract = UnimplementedPdfEngine()
  val exportEngine: ExportEngineContract = UnimplementedExportEngine()

  val viewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
      HomeViewModel::class.java -> HomeViewModel(documentRepository) as T
      LibraryViewModel::class.java -> LibraryViewModel(documentRepository, preferencesRepository) as T
      RecentViewModel::class.java -> RecentViewModel(documentRepository) as T
      FavoritesViewModel::class.java -> FavoritesViewModel(documentRepository) as T
      ScannerStudioViewModel::class.java -> ScannerStudioViewModel(scannerEngine) as T
      PdfEditorViewModel::class.java -> PdfEditorViewModel(documentRepository, pdfEngine) as T
      SettingsViewModel::class.java -> SettingsViewModel(preferencesRepository, documentRepository) as T
      else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
