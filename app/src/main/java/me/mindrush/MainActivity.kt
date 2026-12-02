package me.mindrush

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import me.mindrush.ui.screens.MindRushApp
import me.mindrush.ui.theme.MindRushTheme
import me.mindrush.ui.viewmodel.MindRushViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            )
        )
        setContent {
            MindRushTheme {
                val vm: MindRushViewModel = viewModel(
                    factory = MindRushViewModel.Factory(applicationContext)
                )
                MindRushApp(viewModel = vm)
            }
        }
    }
}
