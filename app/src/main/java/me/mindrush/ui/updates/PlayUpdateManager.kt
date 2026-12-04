package me.mindrush.ui.updates

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlayUpdateUiState(
    val isUpdateAvailable: Boolean = false,
    val isImmediateRequired: Boolean = false,
    val availableVersionCode: Int? = null,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val isDownloadedReadyToInstall: Boolean = false,
    val isDismissedForSession: Boolean = false
)

/**
 * Official Google Play In-App Updates controller for Mind Rush.
 *
 * - Supports Flexible updates by default (downloads in background while player plays,
 *   then shows a clean "Restart & Install" popup).
 * - Automatically escalates to Immediate (mandatory) updates when Play Console release
 *   priority is >= 4 (or when Flexible isn't allowed for that release).
 * - Gracefully no-ops on non-Play-Store / sideloaded / emulator builds without errors.
 */
object PlayUpdateManager {
    private const val TAG = "MindRushPlayUpdate"
    private const val IMMEDIATE_PRIORITY_THRESHOLD = 4

    private var appUpdateManager: AppUpdateManager? = null
    private var latestUpdateInfo: AppUpdateInfo? = null
    private var isListenerRegistered = false

    private val _uiState = MutableStateFlow(PlayUpdateUiState())
    val uiState: StateFlow<PlayUpdateUiState> = _uiState.asStateFlow()

    private val installStateListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                val downloaded = state.bytesDownloaded()
                val total = state.totalBytesToDownload()
                val progress = if (total > 0L) {
                    (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                } else 0f
                _uiState.update {
                    it.copy(
                        isDownloading = true,
                        downloadProgress = progress,
                        isDownloadedReadyToInstall = false
                    )
                }
            }
            InstallStatus.DOWNLOADED -> {
                _uiState.update {
                    it.copy(
                        isDownloading = false,
                        downloadProgress = 1f,
                        isDownloadedReadyToInstall = true,
                        isUpdateAvailable = false
                    )
                }
            }
            InstallStatus.INSTALLED, InstallStatus.CANCELED, InstallStatus.FAILED -> {
                _uiState.update {
                    it.copy(
                        isDownloading = false,
                        downloadProgress = 0f,
                        isDownloadedReadyToInstall = false
                    )
                }
            }
            else -> Unit
        }
    }

    fun init(context: Context) {
        val appContext = context.applicationContext
        if (appUpdateManager == null) {
            try {
                appUpdateManager = AppUpdateManagerFactory.create(appContext)
            } catch (e: Exception) {
                Log.d(TAG, "AppUpdateManager unavailable: ${e.message}")
                return
            }
        }
        if (!isListenerRegistered) {
            try {
                appUpdateManager?.registerListener(installStateListener)
                isListenerRegistered = true
            } catch (e: Exception) {
                Log.d(TAG, "Unable to register install listener: ${e.message}")
            }
        }
        checkForUpdate(appContext)
    }

    fun checkForUpdate(context: Context) {
        val manager = appUpdateManager ?: run {
            try {
                AppUpdateManagerFactory.create(context.applicationContext).also {
                    appUpdateManager = it
                }
            } catch (e: Exception) {
                return
            }
        }

        try {
            manager.appUpdateInfo
                .addOnSuccessListener { info ->
                    latestUpdateInfo = info
                    when (info.installStatus()) {
                        InstallStatus.DOWNLOADED -> {
                            _uiState.update {
                                it.copy(
                                    isUpdateAvailable = false,
                                    isDownloading = false,
                                    downloadProgress = 1f,
                                    isDownloadedReadyToInstall = true
                                )
                            }
                            return@addOnSuccessListener
                        }
                        InstallStatus.DOWNLOADING -> {
                            _uiState.update { it.copy(isDownloading = true) }
                            return@addOnSuccessListener
                        }
                        else -> Unit
                    }

                    val availability = info.updateAvailability()
                    if (availability == UpdateAvailability.UPDATE_AVAILABLE ||
                        availability == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
                    ) {
                        val wantsImmediate =
                            availability == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS ||
                                (info.updatePriority() >= IMMEDIATE_PRIORITY_THRESHOLD &&
                                    info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) ||
                                (!info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) &&
                                    info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE))

                        val canUpdate = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) ||
                            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)

                        if (canUpdate) {
                            _uiState.update {
                                it.copy(
                                    isUpdateAvailable = true,
                                    isImmediateRequired = wantsImmediate,
                                    availableVersionCode = info.availableVersionCode(),
                                    isDismissedForSession = if (wantsImmediate) false else it.isDismissedForSession
                                )
                            }
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isUpdateAvailable = false,
                                isImmediateRequired = false
                            )
                        }
                    }
                }
                .addOnFailureListener { err ->
                    // Expected when app is not installed via Google Play Store (e.g. emulator/debug builds)
                    Log.d(TAG, "Play update check skipped: ${err.message}")
                }
        } catch (e: Exception) {
            Log.d(TAG, "Play update check exception: ${e.message}")
        }
    }

    /**
     * Resumes an in-progress Immediate update if the user left and returned to the app,
     * or refreshes Flexible download status on resume.
     */
    fun onHostResume(
        activity: Activity,
        launcher: ActivityResultLauncher<IntentSenderRequest>
    ) {
        val manager = appUpdateManager ?: return
        try {
            manager.appUpdateInfo.addOnSuccessListener { info ->
                latestUpdateInfo = info
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            isDownloadedReadyToInstall = true,
                            isUpdateAvailable = false
                        )
                    }
                } else if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS &&
                    info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
                ) {
                    try {
                        manager.startUpdateFlowForResult(
                            info,
                            launcher,
                            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                        )
                    } catch (e: Exception) {
                        Log.w(TAG, "Resume immediate update failed: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, "onHostResume check skipped: ${e.message}")
        }
    }

    /**
     * Launches the official Google Play In-App Update sheet (Flexible or Immediate).
     * Falls back to opening the Play Store listing if the intent sender cannot start.
     */
    fun startUpdateFlow(
        context: Context,
        launcher: ActivityResultLauncher<IntentSenderRequest>
    ) {
        val manager = appUpdateManager
        val info = latestUpdateInfo
        if (manager == null || info == null) {
            openPlayStoreListing(context)
            return
        }

        val state = _uiState.value
        val updateType = when {
            state.isImmediateRequired && info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
            else -> {
                openPlayStoreListing(context)
                return
            }
        }

        try {
            val started = manager.startUpdateFlowForResult(
                info,
                launcher,
                AppUpdateOptions.newBuilder(updateType).build()
            )
            if (started) {
                if (updateType == AppUpdateType.FLEXIBLE) {
                    _uiState.update { it.copy(isDismissedForSession = true) }
                }
            } else {
                openPlayStoreListing(context)
            }
        } catch (e: Exception) {
            Log.w(TAG, "startUpdateFlowForResult failed, opening Play Store: ${e.message}")
            openPlayStoreListing(context)
        }
    }

    fun onUpdateFlowResult(resultCode: Int) {
        if (resultCode != Activity.RESULT_OK) {
            // User canceled or Play flow failed; keep mandatory popup visible if immediate,
            // or allow dismissing for session if flexible.
            _uiState.update {
                if (it.isImmediateRequired) {
                    it.copy(isDismissedForSession = false)
                } else {
                    it.copy(isDownloading = false, isDismissedForSession = true)
                }
            }
        }
    }

    fun completeFlexibleUpdate() {
        try {
            appUpdateManager?.completeUpdate()
        } catch (e: Exception) {
            Log.w(TAG, "completeUpdate failed: ${e.message}")
        }
    }

    fun dismissOptionalUpdateForSession() {
        _uiState.update {
            if (it.isImmediateRequired) it else it.copy(isDismissedForSession = true)
        }
    }

    fun openPlayStoreListing(context: Context) {
        val packageName = context.packageName
        try {
            val marketIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=$packageName")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            try {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(webIntent)
            } catch (e: Exception) {
                Log.w(TAG, "Unable to open Play Store listing: ${e.message}")
            }
        }
    }
}
