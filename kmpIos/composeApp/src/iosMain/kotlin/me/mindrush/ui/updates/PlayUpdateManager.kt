package me.mindrush.ui.updates

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlayUpdateUiState(
    val isUpdateAvailable: Boolean = false,
    val isImmediateRequired: Boolean = false,
    val availableVersionCode: Int? = null,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val isDownloadedReadyToInstall: Boolean = false,
    val isDismissedForSession: Boolean = false
)

object PlayUpdateManager {
    private val _uiState = MutableStateFlow(PlayUpdateUiState())
    val uiState: StateFlow<PlayUpdateUiState> = _uiState.asStateFlow()

    fun completeFlexibleUpdate() = Unit
    fun dismissOptionalUpdateForSession() = Unit
}
