package me.mindrush

import android.content.IosUserDefaultsPreferences
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import me.mindrush.data.MindRushRepository
import me.mindrush.data.cloud.MindRushCloudManager
import me.mindrush.data.local.IosUserDefaultsMindRushDao
import me.mindrush.data.network.NetworkMonitor
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.screens.MindRushApp
import me.mindrush.ui.theme.MindRushTheme
import me.mindrush.ui.viewmodel.AppThemeMode
import me.mindrush.ui.viewmodel.MindRushViewModel
import platform.UIKit.UIViewController

/**
 * Kotlin Multiplatform + Compose Multiplatform entry point for iOS (`ComposeUIViewController`).
 * Renders the 100% shared Kotlin Compose UI, all 30 mini-games, custom artworks, Dark/Light/System
 * themes, and procedural audio directly inside iOS UIKit/SwiftUI.
 */
fun MainViewController(): UIViewController = ComposeUIViewController {
    val vm = remember {
        GameSoundEngine.init()
        val dao = IosUserDefaultsMindRushDao()
        val repo = MindRushRepository(dao)
        val cloud = MindRushCloudManager()
        val prefs = IosUserDefaultsPreferences()
        val net = NetworkMonitor()
        MindRushViewModel(
            repository = repo,
            cloudManager = cloud,
            prefs = prefs,
            networkMonitor = net
        )
    }

    val themeMode by vm.themeModeState.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    MindRushTheme(darkTheme = isDarkTheme) {
        MindRushApp(viewModel = vm)
    }
}
