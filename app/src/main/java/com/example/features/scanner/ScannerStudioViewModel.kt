package com.example.features.scanner

import androidx.lifecycle.ViewModel
import com.example.scanner.ScanCaptureMode
import com.example.scanner.ScanTonePreset
import com.example.scanner.ScannerEngineContract
import com.example.scanner.ScannerSessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ScannerStudioUiState(
  val session: ScannerSessionState = ScannerSessionState(),
  val showPhaseTwoNotice: Boolean = false,
)

class ScannerStudioViewModel(
  private val scannerEngine: ScannerEngineContract,
) : ViewModel() {

  private val _uiState = MutableStateFlow(
    ScannerStudioUiState(
      session = ScannerSessionState(isCameraEngineReady = scannerEngine.isAvailable),
    )
  )
  val uiState: StateFlow<ScannerStudioUiState> = _uiState.asStateFlow()

  fun selectCaptureMode(mode: ScanCaptureMode) {
    _uiState.update { state ->
      state.copy(session = state.session.copy(captureMode = mode))
    }
  }

  fun cycleTonePreset() {
    val entries = ScanTonePreset.entries
    _uiState.update { state ->
      val nextIndex = (entries.indexOf(state.session.tonePreset) + 1) % entries.size
      state.copy(session = state.session.copy(tonePreset = entries[nextIndex]))
    }
  }

  fun toggleAutoEdge() {
    _uiState.update { state ->
      state.copy(
        session = state.session.copy(
          autoEdgeDetectionEnabled = !state.session.autoEdgeDetectionEnabled,
        ),
      )
    }
  }

  fun cycleFlashMode() {
    val modes = listOf("Auto", "On", "Off")
    _uiState.update { state ->
      val next = modes[(modes.indexOf(state.session.flashModeLabel) + 1) % modes.size]
      state.copy(session = state.session.copy(flashModeLabel = next))
    }
  }

  fun onCaptureRequested() {
    // CameraX is intentionally not implemented in Phase 1; surface explicit boundary notice.
    _uiState.update { it.copy(showPhaseTwoNotice = true) }
  }

  fun dismissNotice() {
    _uiState.update { it.copy(showPhaseTwoNotice = false) }
  }
}
