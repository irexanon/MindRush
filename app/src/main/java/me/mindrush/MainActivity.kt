package me.mindrush

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import me.mindrush.data.MindRushRepository
import me.mindrush.data.cloud.MindRushCloudManager
import me.mindrush.data.local.MindRushDatabase
import me.mindrush.data.network.NetworkMonitor
import me.mindrush.ui.ads.AdMobManager
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.screens.MindRushApp
import me.mindrush.ui.theme.MindRushTheme
import me.mindrush.ui.updates.PlayUpdateManager
import me.mindrush.ui.viewmodel.AppThemeMode
import me.mindrush.ui.viewmodel.MindRushViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameSoundEngine.init(applicationContext)
        AdMobManager.init(applicationContext)
        PlayUpdateManager.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            val vm: MindRushViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        val appCtx = applicationContext
                        val db = MindRushDatabase.getInstance(appCtx)
                        val repo = MindRushRepository(db.mindRushDao())
                        val cloudMgr = MindRushCloudManager(appCtx)
                        val prefs = appCtx.getSharedPreferences(MindRushViewModel.PREFS_NAME, MODE_PRIVATE)
                        val networkMon = NetworkMonitor(appCtx)
                        return MindRushViewModel(repo, cloudMgr, prefs, networkMon) as T
                    }
                }
            )
            val themeMode by vm.themeModeState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> systemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            DisposableEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(scrim = Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(scrim = Color.TRANSPARENT, darkScrim = Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
                onDispose {}
            }
            MindRushTheme(darkTheme = isDarkTheme) {
                val playUpdateLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartIntentSenderForResult()
                ) { result ->
                    PlayUpdateManager.onUpdateFlowResult(result.resultCode)
                }
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner, vm, playUpdateLauncher) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE -> {
                                vm.pauseRound()
                                GameSoundEngine.pauseAll()
                            }
                            Lifecycle.Event.ON_RESUME -> {
                                GameSoundEngine.resumeAll()
                                PlayUpdateManager.onHostResume(this@MainActivity, playUpdateLauncher)
                            }
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }
                MindRushApp(
                    viewModel = vm,
                    onStartPlayUpdate = {
                        PlayUpdateManager.startUpdateFlow(this@MainActivity, playUpdateLauncher)
                    }
                )
            }
        }
    }
}
