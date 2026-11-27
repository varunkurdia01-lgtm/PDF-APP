package com.example.pdf

/**
 * Architectural boundary for the future native PDF rendering, parsing, and mutation engine.
 * Intentionally unimplemented in Phase 1.
 */
data class PdfDocumentDescriptor(
  val documentId: String,
  val title: String,
  val pageCount: Int,
  val isEngineConnected: Boolean = false,
)

interface PdfEngineContract {
  val isRenderingAvailable: Boolean
  val isMutationAvailable: Boolean
}

class UnimplementedPdfEngine : PdfEngineContract {
  override val isRenderingAvailable: Boolean = false
  override val isMutationAvailable: Boolean = false
}
