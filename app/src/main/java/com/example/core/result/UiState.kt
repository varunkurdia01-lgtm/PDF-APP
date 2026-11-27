package com.example.core.result

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

data class FutureCapabilityNotice(
  val title: String,
  val moduleName: String,
  val description: String,
  val plannedPhase: String = "Phase 2+",
)
