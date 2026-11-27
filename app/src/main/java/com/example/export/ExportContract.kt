package com.example.export

enum class ExportFormat(val extension: String, val displayName: String) {
  PDF("PDF", "Standard PDF"),
  PDF_A("PDF/A", "Archival PDF/A"),
  PNG("PNG", "High-Res Images"),
  DOCX("DOCX", "Word Document"),
}

enum class CompressionPreset(val label: String, val detail: String) {
  LOSSLESS("Original Quality", "Preserves vector sharpness"),
  BALANCED("Balanced", "Recommended for sharing"),
  COMPACT("Compact", "Smallest transfer footprint"),
}

/**
 * Architectural boundary for future compression and format conversion engines.
 * Intentionally unimplemented in Phase 1.
 */
interface ExportEngineContract {
  val isCompressionAvailable: Boolean
  val isConversionAvailable: Boolean
}

class UnimplementedExportEngine : ExportEngineContract {
  override val isCompressionAvailable: Boolean = false
  override val isConversionAvailable: Boolean = false
}
