package me.mindrush.ui.updates

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.components.Tactile3DButton
import me.mindrush.ui.theme.BodyFont
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroDark
import me.mindrush.ui.theme.DarkStageSurfaceBg
import me.mindrush.ui.theme.DisplayFont
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.InverseSurfaceBg
import me.mindrush.ui.theme.InverseSurfaceContent
import me.mindrush.ui.theme.IsDarkTheme
import me.mindrush.ui.theme.LimeVolt
import me.mindrush.ui.theme.MintSoftTint
import me.mindrush.ui.theme.MintSuccess
import me.mindrush.ui.theme.MintText
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import kotlin.math.roundToInt

/**
 * Studio-grade Google Play Update Available popup.
 * Automatically adapts between Flexible (optional "Later") and Immediate (mandatory) updates.
 */
@Composable
fun AppUpdateAvailableDialog(
    isImmediateRequired: Boolean,
    onUpdateNow: () -> Unit,
    onDismissLater: () -> Unit
) {
    Dialog(
        onDismissRequest = { if (!isImmediateRequired) onDismissLater() },
        properties = DialogProperties(
            dismissOnBackPress = !isImmediateRequired,
            dismissOnClickOutside = !isImmediateRequired
        )
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = StudioSurfaceWhite,
            shadowElevation = 22.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(DarkStageSurfaceBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SystemUpdate,
                        contentDescription = "App Update Available",
                        tint = LimeVolt,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MintSoftTint
                    ) {
                        Text(
                            text = if (isImmediateRequired) "REQUIRED UPDATE" else "NEW UPDATE AVAILABLE",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MintText,
                            letterSpacing = 0.6.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = "Update Mind Rush",
                        fontFamily = DisplayFont,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "A newer version is ready on Google Play with fresh improvements and fixes. Your progress and unlocked games stay safe.",
                        fontFamily = BodyFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                }

                Tactile3DButton(
                    onClick = {
                        GameSoundEngine.playButtonClick()
                        onUpdateNow()
                    },
                    faceColor = CoralHero,
                    lipColor = CoralHeroDark,
                    cornerRadius = 26.dp,
                    depth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("play_update_now_button")
                ) {
                    Text(
                        text = "Update Now",
                        fontFamily = DisplayFont,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                if (!isImmediateRequired) {
                    TextButton(
                        onClick = {
                            GameSoundEngine.playButtonClick()
                            onDismissLater()
                        },
                        modifier = Modifier.testTag("play_update_later_button")
                    ) {
                        Text(
                            text = "Later",
                            fontFamily = BodyFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkSecondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Shown when a Flexible Google Play update finishes downloading in the background.
 */
@Composable
fun AppUpdateReadyToInstallDialog(
    onRestartAndInstall: () -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = StudioSurfaceWhite,
            shadowElevation = 22.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MintSoftTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Update Downloaded",
                        tint = MintSuccess,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Update Ready",
                        fontFamily = DisplayFont,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "The latest version of Mind Rush has finished downloading. Restart now to apply the update.",
                        fontFamily = BodyFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                }

                Tactile3DButton(
                    onClick = {
                        GameSoundEngine.playButtonClick()
                        onRestartAndInstall()
                    },
                    faceColor = CoralHero,
                    lipColor = CoralHeroDark,
                    cornerRadius = 26.dp,
                    depth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("play_update_restart_button")
                ) {
                    Text(
                        text = "Restart & Install",
                        fontFamily = DisplayFont,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Compact non-intrusive floating pill shown while a Flexible update downloads in the background.
 */
@Composable
fun AppUpdateDownloadPill(
    visible: Boolean,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val pct = (progress * 100f).roundToInt().coerceIn(0, 100)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .shadow(10.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(InverseSurfaceBg)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(15.dp),
                strokeWidth = 2.dp,
                color = if (IsDarkTheme) CoralHero else LimeVolt
            )
            Text(
                text = if (pct > 0) "Downloading update · $pct%" else "Downloading update...",
                fontFamily = BodyFont,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = InverseSurfaceContent
            )
        }
    }
}
