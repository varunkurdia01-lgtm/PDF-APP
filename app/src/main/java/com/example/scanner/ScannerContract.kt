package com.example.scanner

enum class ScanCaptureMode(val label: String) {
  DOCUMENT("Document"),
  ID_CARD("ID Card"),
  BOOK("Book"),
  WHITEBOARD("Board"),
}

enum class ScanTonePreset(val label: String) {
  ORIGINAL("Color"),
  DOCUMENT_CRISP("Crisp"),
  GRAYSCALE("Mono"),
}

data class ScannedPageStub(
  val pageNumber: Int,
  val mode: ScanCaptureMode,
  val aspectRatioLabel: String,
)

data class ScannerSessionState(
  val captureMode: ScanCaptureMode = ScanCaptureMode.DOCUMENT,
  val tonePreset: ScanTonePreset = ScanTonePreset.DOCUMENT_CRISP,
  val autoEdgeDetectionEnabled: Boolean = true,
  val flashModeLabel: String = "Auto",
  val queuedPages: List<ScannedPageStub> = emptyList(),
  val isCameraEngineReady: Boolean = false,
)

/**
 * Architectural boundary for the future CameraX + document edge-detection engine.
 * Intentionally unimplemented in Phase 1 (no CameraX dependency or camera permissions).
 */
interface ScannerEngineContract {
  val isAvailable: Boolean
}

class UnimplementedScannerEngine : ScannerEngineContract {
  override val isAvailable: Boolean = false
}
