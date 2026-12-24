package me.mindrush.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import me.mindrush.data.MindRushRepository
import me.mindrush.data.cloud.CloudUserState
import me.mindrush.data.local.BattleHistoryEntity
import me.mindrush.data.local.DailyActivityEntity
import me.mindrush.data.local.GameRecordEntity
import me.mindrush.data.local.PlayerProfileEntity
import me.mindrush.model.AnimalGrade
import me.mindrush.model.CognitiveAxis
import me.mindrush.model.DailyQuest
import me.mindrush.model.DailyQuestKind
import me.mindrush.model.MiniGameType
import me.mindrush.ui.ads.AdMobManager
import me.mindrush.ui.audio.GameSoundEngine
import me.mindrush.ui.audio.MusicScene
import me.mindrush.ui.updates.AppUpdateAvailableDialog
import me.mindrush.ui.updates.AppUpdateDownloadPill
import me.mindrush.ui.updates.AppUpdateReadyToInstallDialog
import me.mindrush.ui.updates.PlayUpdateManager
import me.mindrush.ui.components.AnimalGradeCrest
import me.mindrush.ui.components.CoralBrainHeroIllustration
import me.mindrush.ui.components.MiniGameArtworkCanvas
import me.mindrush.ui.components.PlayerAvatarBadge
import me.mindrush.ui.theme.BodyFont
import me.mindrush.ui.theme.CoralHero
import me.mindrush.ui.theme.CoralHeroCardBrush
import me.mindrush.ui.theme.CoralSoftTint
import me.mindrush.ui.theme.CoralTextDark
import me.mindrush.ui.theme.DarkStageSurfaceBg
import me.mindrush.ui.theme.DisplayFont
import me.mindrush.ui.theme.GoldText
import me.mindrush.ui.theme.HeroCardInk
import me.mindrush.ui.theme.InkMuted
import me.mindrush.ui.theme.InkPrimary
import me.mindrush.ui.theme.InkSecondary
import me.mindrush.ui.theme.InverseSurfaceBg
import me.mindrush.ui.theme.InverseSurfaceContent
import me.mindrush.ui.theme.IsDarkTheme
import me.mindrush.ui.theme.LimeSoftPill
import me.mindrush.ui.theme.LimeTextDark
import me.mindrush.ui.theme.LimeVolt
import me.mindrush.ui.theme.MemoryViolet
import me.mindrush.ui.theme.MintSoftTint
import me.mindrush.ui.theme.MintSuccess
import me.mindrush.ui.theme.MintText
import me.mindrush.ui.theme.ModalScrim
import me.mindrush.ui.theme.PastelLavenderBg
import me.mindrush.ui.theme.PastelLemonBg
import me.mindrush.ui.theme.PastelLimeBg
import me.mindrush.ui.theme.PastelPeachBg
import me.mindrush.ui.theme.PastelPinkBg
import me.mindrush.ui.theme.PastelSkyBg
import me.mindrush.ui.theme.SkyText
import me.mindrush.ui.theme.StudioBorderSoft
import me.mindrush.ui.theme.StudioCanvasBg
import me.mindrush.ui.theme.StudioShadowLip
import me.mindrush.ui.theme.StudioSurfaceSoft
import me.mindrush.ui.theme.StudioSurfaceWhite
import me.mindrush.ui.theme.TelemetryMonoFont
import me.mindrush.ui.theme.TopHeaderWashBrush
import me.mindrush.ui.theme.TrophyGold
import me.mindrush.ui.theme.TrophyGoldDark
import me.mindrush.ui.theme.TrophyGoldTint
import me.mindrush.ui.theme.VioletText
import me.mindrush.ui.theme.WeakestSkillBannerBrush
import me.mindrush.ui.theme.avatarBrushForIndex
import me.mindrush.ui.viewmodel.BattleStage
import me.mindrush.ui.viewmodel.MindRushViewModel
import me.mindrush.ui.viewmodel.SessionMode
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class HubTab(val label: String, val icon: ImageVector) {
    HOME("Arena", Icons.Filled.Home),
    TRAINING("Games", Icons.Filled.SportsEsports),
    PROFILE("Profile", Icons.Filled.Person)
}

private enum class HubSubScreen {
    NONE,
    BRAIN_RADAR,
    ANIMAL_GRADES,
    INSIGHTS,
    MATCH_HISTORY,
    CUSTOM_MIX,
    SETTINGS
}

private enum class ExploreFilter(val label: String) {
    ALL("All"),
    SPEED("▲ Speed"),
    JUDGMENT("⬡ Judgment"),
    CALCULATION("★ Math"),
    ACCURACY("■ Accuracy"),
    OBSERVATION("● Spot"),
    MEMORY("◆ Memory"),
    FAVORITES("♥ Favorites");

    @Composable
    fun colors(): Pair<Color, Color> = when (this) {
        ALL -> StudioSurfaceWhite to InkPrimary
        SPEED -> PastelSkyBg to SkyText
        JUDGMENT -> PastelPeachBg to CoralTextDark
        CALCULATION -> PastelLemonBg to GoldText
        ACCURACY -> PastelLimeBg to LimeTextDark
        OBSERVATION -> PastelLavenderBg to VioletText
        MEMORY -> PastelPinkBg to CoralTextDark
        FAVORITES -> CoralSoftTint to CoralHero
    }
}

private data class ExploreEntry(
    val gameType: MiniGameType?, // null = Grade Exam
    val title: String,
    val subtitle: String,
    val pastelVariant: Int
)

/**
 * Root Application Entry Composable for MindRush:
 * Splash Screen (#15) -> Welcome & Create Profile (#1, #16) ->
 * 4-Tab Redesign Hub (#2 Home, #9 Training, #12 Ranks, #21 Profile) +
 * Dedicated Sub-Screens (#10 Brain Radar, #11 Animal Grades, #6 Insights, #14 Shop, #22 Settings, #13 Custom Room) +
 * Game Detail (#3) + Live Battle Session (#4, #5, #7, #8, #17, #18, #19).
 */
@Composable
fun MindRushApp(
    viewModel: MindRushViewModel,
    onStartPlayUpdate: () -> Unit = {}
) {
    val isProfileLoaded by viewModel.isProfileLoaded.collectAsStateWithLifecycle()
    val profile by viewModel.profileState.collectAsStateWithLifecycle()
    val gameRecords by viewModel.gameRecordsMap.collectAsStateWithLifecycle()
    val dailyActivity by viewModel.dailyActivityState.collectAsStateWithLifecycle()
    val history by viewModel.battleHistoryState.collectAsStateWithLifecycle()
    val session by viewModel.sessionState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val soundMuted by viewModel.soundMutedState.collectAsStateWithLifecycle()
    val musicEnabled by viewModel.musicEnabledState.collectAsStateWithLifecycle()
    val hapticsEnabled by viewModel.hapticsEnabledState.collectAsStateWithLifecycle()
    val autoSkipHowTo by viewModel.autoSkipHowToState.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeModeState.collectAsStateWithLifecycle()
    val cloudUser by viewModel.cloudUserState.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnlineState.collectAsStateWithLifecycle()
    val unlockedGameIds by viewModel.unlockedGameIdsState.collectAsStateWithLifecycle()
    val customAvatarPath by viewModel.customAvatarPathState.collectAsStateWithLifecycle()
    val playUpdateState by PlayUpdateManager.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current

    LaunchedEffect(isOnline) {
        if (isOnline) {
            AdMobManager.preloadInterstitial(context)
            AdMobManager.preloadRewarded(context)
        }
    }

    var splashDone by rememberSaveable { mutableStateOf(false) }
    var replayOnboarding by rememberSaveable { mutableStateOf(false) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var activeSubScreen by rememberSaveable { mutableStateOf(HubSubScreen.NONE) }
    var previousSubScreen by rememberSaveable { mutableStateOf(HubSubScreen.NONE) }
    var trainingInitialAxisFilter by rememberSaveable { mutableStateOf<CognitiveAxis?>(null) }
    var inspectedBriefingGameId by rememberSaveable { mutableStateOf<Int?>(null) } // -1 = Grade Exam
    var showEditIdentityFromSettings by remember { mutableStateOf(false) }
    var isLoadingRewardedAd by remember { mutableStateOf(false) }
    var showLiveMatchSignInDialog by remember { mutableStateOf(false) }
    var pendingLiveMatchGameAfterSignIn by remember { mutableStateOf<MiniGameType?>(null) }
    var lastPreGameAdTriggerMs by remember { mutableStateOf(0L) }

    fun navigateToSubScreen(target: HubSubScreen) {
        if (target == HubSubScreen.NONE) {
            activeSubScreen = HubSubScreen.NONE
            previousSubScreen = HubSubScreen.NONE
        } else {
            if (activeSubScreen != HubSubScreen.NONE && activeSubScreen != target) {
                previousSubScreen = activeSubScreen
            }
            activeSubScreen = target
        }
    }

    fun popSubScreen() {
        if (previousSubScreen != HubSubScreen.NONE) {
            activeSubScreen = previousSubScreen
            previousSubScreen = HubSubScreen.NONE
        } else {
            activeSubScreen = HubSubScreen.NONE
        }
    }

    fun runWithPreGameAd(onProceed: () -> Unit) {
        val now = me.mindrush.model.PlatformTime.nanoTime() / 1_000_000L
        if (now - lastPreGameAdTriggerMs < 600L) return
        lastPreGameAdTriggerMs = now
        AdMobManager.showPreGameInterstitial(
            context = context,
            onProceed = onProceed
        )
    }

    fun requestLiveMatch(featuredGame: MiniGameType? = null) {
        if (!isOnline) {
            viewModel.showBannerMessage("You're offline. Connect to the internet for Live 1v1 Matches.")
            return
        }
        if (cloudUser.isSignedIn) {
            runWithPreGameAd {
                viewModel.startLiveMatchSession(featuredGame)
            }
        } else {
            pendingLiveMatchGameAfterSignIn = featuredGame
            showLiveMatchSignInDialog = true
        }
    }

    fun triggerRewardedUnlock(game: MiniGameType) {
        if (!isOnline) {
            viewModel.showBannerMessage("You're offline. Connect to the internet to watch an ad.")
            return
        }
        AdMobManager.showRewardedUnlockAd(
            context = context,
            onLoadingChanged = { loading -> isLoadingRewardedAd = loading },
            onRewardEarned = {
                viewModel.unlockGameViaRewardedAd(game)
            },
            onAdUnavailable = { msg ->
                viewModel.showBannerMessage(msg)
            }
        )
    }

    LaunchedEffect(
        splashDone,
        isProfileLoaded,
        session.stage,
        session.isPaused,
        session.isTimesUpOverlayVisible
    ) {
        val targetScene = when {
            !splashDone || !isProfileLoaded -> MusicScene.NONE
            session.stage == BattleStage.ACTIVE_ROUND && !session.isTimesUpOverlayVisible -> MusicScene.GAMEPLAY
            else -> MusicScene.HUB
        }
        GameSoundEngine.setMusicScene(targetScene)
        GameSoundEngine.setMusicPausedByGame(session.stage == BattleStage.ACTIVE_ROUND && session.isPaused)
    }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(3200L)
            viewModel.dismissBannerMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(StudioCanvasBg)) {
        when {
            !splashDone || !isProfileLoaded -> {
                MindRushSplashScreen(onFinished = { splashDone = true })
            }
            !profile.hasCompletedOnboarding || replayOnboarding -> {
                GettingStartedScreen(
                    initialName = profile.name,
                    initialAvatarColorIndex = profile.avatarColorIndex,
                    initialColorblind = profile.colorblindMode,
                    isGoogleSignedIn = cloudUser.isSignedIn,
                    isSigningIn = cloudUser.isSyncing,
                    googleDisplayName = cloudUser.displayName,
                    onGoogleSignInClick = {
                        viewModel.signInWithGoogle(
                            activityContext = context,
                            completeOnboardingOnSuccess = true
                        ) { success ->
                            if (success) {
                                replayOnboarding = false
                            }
                        }
                    },
                    onComplete = { name, avatarColorIdx, cb ->
                        viewModel.completeOnboarding(name, avatarColorIdx, cb)
                        replayOnboarding = false
                    }
                )
            }
            session.stage != BattleStage.IDLE -> {
                BattleSessionScreen(session = session, profile = profile, viewModel = viewModel)
            }
            inspectedBriefingGameId != null -> {
                val gameType = if (inspectedBriefingGameId == -1) null else MiniGameType.fromOriginalId(inspectedBriefingGameId!!)
                val isGameUnlocked = gameType == null || (gameType.originalId in unlockedGameIds)
                GameDetailBriefingScreen(
                    gameType = gameType,
                    profile = profile,
                    record = gameType?.let { gameRecords[it.originalId] },
                    isUnlocked = isGameUnlocked,
                    isSignedIn = cloudUser.isSignedIn,
                    isOnline = isOnline,
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onBack = { inspectedBriefingGameId = null },
                    onUnlockWithRewardedAd = {
                        if (gameType != null) {
                            triggerRewardedUnlock(gameType)
                        }
                    },
                    onStartGame = { showGuide ->
                        val target = inspectedBriefingGameId
                        inspectedBriefingGameId = null
                        runWithPreGameAd {
                            if (target == -1) {
                                viewModel.startForceGradeUpExam()
                            } else if (target != null) {
                                viewModel.startSoloTraining(
                                    gameType = MiniGameType.fromOriginalId(target),
                                    skipHowTo = !showGuide
                                )
                            }
                        }
                    },
                    onStartChallengeMatch = {
                        val target = gameType
                        if (target != null) {
                            if (cloudUser.isSignedIn) {
                                inspectedBriefingGameId = null
                            }
                            requestLiveMatch(target)
                        } else {
                            inspectedBriefingGameId = null
                            runWithPreGameAd {
                                viewModel.startForceGradeUpExam()
                            }
                        }
                    }
                )
            }
            activeSubScreen != HubSubScreen.NONE -> {
                AnimatedContent(
                    targetState = activeSubScreen,
                    transitionSpec = {
                        (fadeIn(tween(190)) + scaleIn(initialScale = 0.98f, animationSpec = tween(190))) togetherWith
                            fadeOut(tween(130))
                    },
                    label = "hub_subscreen_transition"
                ) { subScreen ->
                    when (subScreen) {
                        HubSubScreen.BRAIN_RADAR -> BrainRadarDetailScreen(
                            profile = profile,
                            onBack = { popSubScreen() },
                            onTrainAxis = { axis ->
                                navigateToSubScreen(HubSubScreen.NONE)
                                trainingInitialAxisFilter = axis
                                selectedTab = HubTab.TRAINING.ordinal
                            }
                        )
                        HubSubScreen.ANIMAL_GRADES -> AnimalGradesDetailScreen(
                            profile = profile,
                            onBack = { popSubScreen() },
                            onStartRankUpExam = {
                                navigateToSubScreen(HubSubScreen.NONE)
                                inspectedBriefingGameId = -1
                            }
                        )
                        HubSubScreen.INSIGHTS -> InsightsDetailScreen(
                            profile = profile,
                            dailyActivity = dailyActivity,
                            onBack = { popSubScreen() },
                            onOpenBrainRadar = { navigateToSubScreen(HubSubScreen.BRAIN_RADAR) }
                        )
                        HubSubScreen.MATCH_HISTORY -> MatchHistoryDetailScreen(
                            profile = profile,
                            recentMatches = history,
                            onBack = { popSubScreen() },
                            onStartQuickMatch = {
                                navigateToSubScreen(HubSubScreen.NONE)
                                runWithPreGameAd {
                                    viewModel.startBattleSession(SessionMode.QUICK_MATCH)
                                }
                            }
                        )
                        HubSubScreen.SETTINGS -> SettingsDetailScreen(
                            profile = profile,
                            cloudUser = cloudUser,
                            isOnline = isOnline,
                            themeMode = themeMode,
                            soundEnabled = !soundMuted,
                            musicEnabled = musicEnabled,
                            hapticsEnabled = hapticsEnabled,
                            autoSkipHowTo = autoSkipHowTo,
                            onBack = { popSubScreen() },
                            onSelectThemeMode = { viewModel.setThemeMode(it) },
                            onToggleSound = { viewModel.toggleSoundMuted() },
                            onToggleMusic = { viewModel.toggleMusicEnabled() },
                            onToggleHaptics = { viewModel.toggleHapticsEnabled() },
                            onToggleAutoSkipHowTo = { viewModel.toggleAutoSkipHowTo() },
                            onToggleColorblind = { viewModel.toggleColorblindMode() },
                            onEditProfile = { showEditIdentityFromSettings = true },
                            onGoogleSignIn = { viewModel.signInWithGoogle(context) },
                            onGoogleSignOut = { viewModel.signOutGoogle(context) },
                            onDeleteAccount = { viewModel.deleteAccount(context) },
                            onReplayTutorial = {
                                navigateToSubScreen(HubSubScreen.NONE)
                                replayOnboarding = true
                            },
                            onResetProgress = { viewModel.resetLocalProgress() }
                        )
                        HubSubScreen.CUSTOM_MIX -> CustomMixScreen(
                            profile = profile,
                            onBack = { popSubScreen() },
                            onStartCustomMix = { axis, pace ->
                                navigateToSubScreen(HubSubScreen.NONE)
                                runWithPreGameAd {
                                    viewModel.startCustomBattle(focusAxis = axis, pace = pace)
                                }
                            }
                        )
                        HubSubScreen.NONE -> Unit
                    }
                }
            }
            else -> {
                val safeSelectedTab = selectedTab.coerceIn(0, HubTab.entries.lastIndex)
                BackHandler(enabled = safeSelectedTab != 0) {
                    selectedTab = 0
                }
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp || (maxWidth > maxHeight && maxHeight < 520.dp)
                    val currentTab = HubTab.entries[safeSelectedTab]

                    if (useRail) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NavigationRail(
                                containerColor = StudioCanvasBg,
                                modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))
                                HubTab.entries.forEachIndexed { idx, tab ->
                                    NavigationRailItem(
                                        selected = selectedTab == idx,
                                        onClick = {
                                            GameSoundEngine.playButtonClick()
                                            selectedTab = idx
                                        },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label) }
                                    )
                                }
                            }
                            HubContentArea(
                                currentTab = currentTab,
                                profile = profile,
                                customAvatarPath = customAvatarPath,
                                cloudUser = cloudUser,
                                isOnline = isOnline,
                                gameRecords = gameRecords,
                                dailyActivity = dailyActivity,
                                history = history,
                                viewModel = viewModel,
                                trainingInitialAxisFilter = trainingInitialAxisFilter,
                                onConsumeTrainingAxisFilter = { trainingInitialAxisFilter = null },
                                onOpenBriefing = { inspectedBriefingGameId = it },
                                onReplayOnboarding = { replayOnboarding = true },
                                onSelectTab = { selectedTab = it.ordinal },
                                onOpenSubScreen = { navigateToSubScreen(it) },
                                onRequestLiveMatch = { requestLiveMatch(null) },
                                onQuickSignIn = { viewModel.signInWithGoogle(context) },
                                onTriggerRewardedUnlock = ::triggerRewardedUnlock,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                            )
                        }
                    } else {
                        Scaffold(
                            containerColor = StudioCanvasBg,
                            bottomBar = {
                                RedesignFloatingBottomNavBar(
                                    selectedIndex = selectedTab,
                                    onSelect = {
                                        GameSoundEngine.playButtonClick()
                                        selectedTab = it
                                    }
                                )
                            }
                        ) { innerPadding ->
                            HubContentArea(
                                currentTab = currentTab,
                                profile = profile,
                                customAvatarPath = customAvatarPath,
                                cloudUser = cloudUser,
                                isOnline = isOnline,
                                gameRecords = gameRecords,
                                dailyActivity = dailyActivity,
                                history = history,
                                viewModel = viewModel,
                                trainingInitialAxisFilter = trainingInitialAxisFilter,
                                onConsumeTrainingAxisFilter = { trainingInitialAxisFilter = null },
                                onOpenBriefing = { inspectedBriefingGameId = it },
                                onReplayOnboarding = { replayOnboarding = true },
                                onSelectTab = { selectedTab = it.ordinal },
                                onOpenSubScreen = { navigateToSubScreen(it) },
                                onRequestLiveMatch = { requestLiveMatch(null) },
                                onQuickSignIn = { viewModel.signInWithGoogle(context) },
                                onTriggerRewardedUnlock = ::triggerRewardedUnlock,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = innerPadding.calculateBottomPadding())
                                    .statusBarsPadding()
                            )
                        }
                    }
                }
            }
        }

        if (showEditIdentityFromSettings) {
            EditProfileIdentityDialog(
                initialName = profile.name,
                initialAvatarColorIndex = profile.avatarColorIndex,
                grade = AnimalGrade.fromIndex(profile.gradeIndex),
                initialPhotoPath = customAvatarPath,
                onUpdatePhoto = { newPath ->
                    if (newPath != null) {
                        viewModel.updateCustomAvatar(newPath)
                    } else {
                        viewModel.clearCustomAvatar()
                    }
                },
                onDismiss = { showEditIdentityFromSettings = false },
                onSave = { newName, newColorIndex ->
                    viewModel.updateIdentity(newName, newColorIndex, profile.colorblindMode)
                    showEditIdentityFromSettings = false
                }
            )
        }

        if (isLoadingRewardedAd) {
            RewardedAdLoadingDialog()
        }

        if (showLiveMatchSignInDialog) {
            LiveMatchSignInRequiredDialog(
                isSigningIn = cloudUser.isSyncing,
                onDismiss = {
                    showLiveMatchSignInDialog = false
                    pendingLiveMatchGameAfterSignIn = null
                },
                onSignInWithGoogle = {
                    viewModel.signInWithGoogle(context) { success ->
                        if (success) {
                            showLiveMatchSignInDialog = false
                            inspectedBriefingGameId = null
                            activeSubScreen = HubSubScreen.NONE
                            val targetGame = pendingLiveMatchGameAfterSignIn
                            pendingLiveMatchGameAfterSignIn = null
                            runWithPreGameAd {
                                viewModel.startLiveMatchSession(targetGame)
                            }
                        }
                    }
                }
            )
        }

        // Google Play In-App Update Popups (only shown when idle on Hub so gameplay is never interrupted)
        val canShowUpdatePopup = splashDone && isProfileLoaded && profile.hasCompletedOnboarding &&
            !replayOnboarding && session.stage == BattleStage.IDLE

        if (canShowUpdatePopup && playUpdateState.isDownloadedReadyToInstall) {
            AppUpdateReadyToInstallDialog(
                onRestartAndInstall = { PlayUpdateManager.completeFlexibleUpdate() }
            )
        } else if (canShowUpdatePopup && playUpdateState.isUpdateAvailable &&
            (!playUpdateState.isDismissedForSession || playUpdateState.isImmediateRequired)
        ) {
            AppUpdateAvailableDialog(
                isImmediateRequired = playUpdateState.isImmediateRequired,
                onUpdateNow = onStartPlayUpdate,
                onDismissLater = { PlayUpdateManager.dismissOptionalUpdateForSession() }
            )
        }

        // Background Flexible Update Download Progress Pill
        AppUpdateDownloadPill(
            visible = canShowUpdatePopup && playUpdateState.isDownloading && statusBanner == null,
            progress = playUpdateState.downloadProgress,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 20.dp, end = 20.dp)
        )

        // Transient Toast Banner
        AnimatedVisibility(
            visible = statusBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 20.dp, end = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .shadow(10.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(InverseSurfaceBg)
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(
                    text = statusBanner.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = InverseSurfaceContent
                )
            }
        }
    }
}

@Composable
private fun HubContentArea(
    currentTab: HubTab,
    profile: PlayerProfileEntity,
    customAvatarPath: String?,
    cloudUser: CloudUserState,
    isOnline: Boolean,
    gameRecords: Map<Int, GameRecordEntity>,
    dailyActivity: List<DailyActivityEntity>,
    history: List<BattleHistoryEntity>,
    viewModel: MindRushViewModel,
    trainingInitialAxisFilter: CognitiveAxis?,
    onConsumeTrainingAxisFilter: () -> Unit,
    onOpenBriefing: (Int) -> Unit,
    onReplayOnboarding: () -> Unit,
    onSelectTab: (HubTab) -> Unit,
    onOpenSubScreen: (HubSubScreen) -> Unit,
    onRequestLiveMatch: () -> Unit,
    onQuickSignIn: () -> Unit,
    onTriggerRewardedUnlock: (MiniGameType) -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockedGameIds by viewModel.unlockedGameIdsState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    fun runWithPreGameAd(onProceed: () -> Unit) {
        AdMobManager.showPreGameInterstitial(
            context = context,
            onProceed = onProceed
        )
    }

    Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
        Box(modifier = Modifier.fillMaxSize().widthIn(max = 860.dp)) {
            when (currentTab) {
                HubTab.HOME -> ArenaHomeTab(
                    profile = profile,
                    customAvatarPath = customAvatarPath,
                    cloudUser = cloudUser,
                    isOnline = isOnline,
                    gameRecords = gameRecords,
                    history = history,
                    unlockedGameIds = unlockedGameIds,
                    viewModel = viewModel,
                    onRunWithPreGameAd = ::runWithPreGameAd,
                    onRequestLiveMatch = onRequestLiveMatch,
                    onQuickSignIn = onQuickSignIn,
                    onOpenBriefing = onOpenBriefing,
                    onOpenTrainingTab = { onSelectTab(HubTab.TRAINING) },
                    onOpenProfileTab = { onSelectTab(HubTab.PROFILE) },
                    onOpenSettings = { onOpenSubScreen(HubSubScreen.SETTINGS) },
                    onOpenCustomMix = { onOpenSubScreen(HubSubScreen.CUSTOM_MIX) },
                    onOpenInsights = { onOpenSubScreen(HubSubScreen.INSIGHTS) },
                    onOpenAnimalGrades = { onOpenSubScreen(HubSubScreen.ANIMAL_GRADES) }
                )
                HubTab.TRAINING -> ExploreAllGamesTab(
                    profile = profile,
                    gameRecords = gameRecords,
                    unlockedGameIds = unlockedGameIds,
                    viewModel = viewModel,
                    initialAxisFilter = trainingInitialAxisFilter,
                    onConsumeInitialAxisFilter = onConsumeTrainingAxisFilter,
                    onOpenBriefing = onOpenBriefing,
                    onRunWithPreGameAd = ::runWithPreGameAd,
                    onUnlockGameWithAd = onTriggerRewardedUnlock
                )
                HubTab.PROFILE -> ProfileAndGradesTab(
                    profile = profile,
                    gameRecords = gameRecords,
                    dailyActivity = dailyActivity,
                    viewModel = viewModel,
                    onOpenBriefing = onOpenBriefing,
                    onReplayOnboarding = onReplayOnboarding,
                    onOpenBrainRadar = { onOpenSubScreen(HubSubScreen.BRAIN_RADAR) },
                    onOpenAnimalGrades = { onOpenSubScreen(HubSubScreen.ANIMAL_GRADES) },
                    onOpenInsights = { onOpenSubScreen(HubSubScreen.INSIGHTS) },
                    onOpenTrainingRecords = { onSelectTab(HubTab.TRAINING) },
                    onOpenMatchHistory = { onOpenSubScreen(HubSubScreen.MATCH_HISTORY) },
                    onOpenSettings = { onOpenSubScreen(HubSubScreen.SETTINGS) }
                )
            }
        }
    }
}

/**
 * Brain Wars Redesign Bottom Navigation Bar:
 * 32dp top-rounded white surface with soft purple shadow, 4 items (Home, Training, Ranks, Profile),
 * and an elevated 56dp rounded-square (20dp radius) Coral #E8532F active tab button.
 */
@Composable
private fun RedesignFloatingBottomNavBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = StudioSurfaceWhite,
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, StudioBorderSoft, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HubTab.entries.forEachIndexed { idx, tab ->
                val selected = idx == selectedIndex
                if (selected) {
                    Column(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(idx) }
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .shadow(
                                    elevation = 7.dp,
                                    shape = RoundedCornerShape(12.dp),
                                    ambientColor = CoralHero.copy(alpha = 0.36f),
                                    spotColor = CoralHero.copy(alpha = 0.36f)
                                )
                                .clip(RoundedCornerShape(12.dp))
                                .background(CoralHero),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontFamily = BodyFont,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoralHero,
                            maxLines = 1
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(idx) }
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier.size(38.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = InkMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontFamily = BodyFont,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

// =====================================================================
// TAB 0 — SCREEN #2 · HOME
// =====================================================================

@Composable
private fun ArenaHomeTab(
    profile: PlayerProfileEntity,
    customAvatarPath: String?,
    cloudUser: CloudUserState,
    isOnline: Boolean,
    gameRecords: Map<Int, GameRecordEntity>,
    history: List<BattleHistoryEntity>,
    unlockedGameIds: Set<Int>,
    viewModel: MindRushViewModel,
    onRunWithPreGameAd: (() -> Unit) -> Unit,
    onRequestLiveMatch: () -> Unit,
    onQuickSignIn: () -> Unit,
    onOpenBriefing: (Int) -> Unit,
    onOpenTrainingTab: () -> Unit,
    onOpenProfileTab: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCustomMix: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenAnimalGrades: () -> Unit
) {
    val grade = AnimalGrade.fromIndex(profile.gradeIndex)
    val nextGrade = AnimalGrade.entries.getOrNull(grade.gradeIndex + 1)
    val currentMinExp = grade.requiredExp
    val nextMinExp = nextGrade?.requiredExp ?: (currentMinExp + 2000)
    val rawGradeProgress = if (nextGrade == null) 1f else {
        ((profile.experience - currentMinExp).toFloat() / (nextMinExp - currentMinExp).coerceAtLeast(1)).coerceIn(0f, 1f)
    }
    val isExamReady = nextGrade != null && profile.experience >= nextMinExp
    val targetGradeProgress = if (rawGradeProgress > 0f) rawGradeProgress.coerceIn(0.06f, 1f) else 0f
    val animatedGradeProgress by animateFloatAsState(
        targetValue = targetGradeProgress,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "home_xp_bar"
    )
    val gradePct = (rawGradeProgress * 100).roundToInt()

    val (todayEpoch, _) = remember { MindRushRepository.currentLocalDayEpochAndWeekday() }
    val dailyDoneToday = profile.lastDailySeedDay == todayEpoch
    val dailyStreakDays by viewModel.dailyStreakDaysState.collectAsStateWithLifecycle()
    val dailyQuests by viewModel.dailyQuestsState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    val bestBattleScore = remember(history) {
        history.maxOfOrNull { it.playerTotalScore } ?: 0
    }
    val firstName = remember(profile.name) {
        profile.name.trim().ifBlank { "Player" }
    }

    val homeTransition = rememberInfiniteTransition(label = "home_alive")
    val brainFloatDp by homeTransition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_brain_float"
    )
    val examPulseScale by homeTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "exam_ready_pulse"
    )

    val weakestAxis = remember(profile) {
        val axes = listOf(
            CognitiveAxis.SPEED to profile.speedScore,
            CognitiveAxis.JUDGMENT to profile.judgmentScore,
            CognitiveAxis.CALCULATION to profile.calculationScore,
            CognitiveAxis.ACCURACY to profile.accuracyScore,
            CognitiveAxis.OBSERVATION to profile.observationScore,
            CognitiveAxis.MEMORY to profile.memoryScore
        )
        axes.minByOrNull { it.second }?.first ?: CognitiveAxis.OBSERVATION
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioCanvasBg)
    ) {
        // Top warm butter-cream -> soft-lavender header wash
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 10.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Clean Uncluttered Top Header: Avatar + Friendly Greeting + Streak + Settings
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .padding(end = 6.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    onOpenProfileTab()
                                }
                        ) {
                            Box(modifier = Modifier.size(46.dp)) {
                                PlayerAvatarBadge(
                                    photoPath = customAvatarPath,
                                    grade = grade,
                                    avatarColorIndex = profile.avatarColorIndex,
                                    size = 44.dp,
                                    borderColor = StudioCanvasBg,
                                    borderWidth = 1.5.dp,
                                    contentDescription = "Your profile photo",
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .shadow(6.dp, CircleShape, ambientColor = MemoryViolet.copy(alpha = 0.25f), spotColor = MemoryViolet.copy(alpha = 0.25f))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                !isOnline -> CoralHero
                                                cloudUser.isSignedIn -> MintSuccess
                                                else -> TrophyGold
                                            }
                                        )
                                        .border(1.5.dp, StudioCanvasBg, CircleShape)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = firstName,
                                    fontFamily = DisplayFont,
                                    fontSize = 16.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when {
                                        !isOnline -> "Offline · Practice Arena"
                                        cloudUser.isSignedIn -> "Online · ${grade.animalName}"
                                        else -> "Guest · ${grade.animalName}"
                                    },
                                    fontFamily = BodyFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (!isOnline) CoralTextDark else InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Streak Flame Pill (compact single-row pill with full 48dp touch height)
                            val streakInteraction = remember { MutableInteractionSource() }
                            val streakPressed by streakInteraction.collectIsPressedAsState()
                            val streakScale by animateFloatAsState(
                                targetValue = if (streakPressed) 0.94f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "streak_scale"
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (dailyStreakDays > 0) CoralSoftTint else StudioSurfaceWhite,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .graphicsLayer {
                                        scaleX = streakScale
                                        scaleY = streakScale
                                    }
                                    .border(
                                        1.dp,
                                        if (dailyStreakDays > 0) CoralHero.copy(alpha = 0.42f) else StudioBorderSoft,
                                        RoundedCornerShape(50)
                                    )
                                    .clip(RoundedCornerShape(50))
                                    .clickable(
                                        interactionSource = streakInteraction,
                                        indication = null
                                    ) {
                                        GameSoundEngine.playButtonClick()
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenInsights()
                                    }
                                    .testTag("daily_streak_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = "Daily Streak",
                                        tint = if (dailyStreakDays > 0) CoralHero else InkMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${dailyStreakDays}d",
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (dailyStreakDays > 0) CoralTextDark else InkSecondary
                                    )
                                }
                            }

                            // Settings Gear Button
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .shadow(3.dp, RoundedCornerShape(14.dp))
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(StudioSurfaceWhite)
                                    .border(1.dp, StudioBorderSoft, RoundedCornerShape(14.dp))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        onOpenSettings()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = "Settings",
                                    tint = InkPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    // Slim Guest Sign-In Strip (only shown when online and not signed in)
                    if (!cloudUser.isSignedIn && isOnline) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PastelLavenderBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MemoryViolet.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !cloudUser.isSyncing) {
                                    GameSoundEngine.playButtonClick()
                                    onQuickSignIn()
                                }
                                .testTag("dashboard_guest_signin_strip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sign in to unlock Live 1v1 & cloud backup",
                                    fontFamily = BodyFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Surface(shape = RoundedCornerShape(50), color = CoralHero) {
                                    Text(
                                        text = if (cloudUser.isSyncing) "Syncing..." else "Sign In",
                                        fontFamily = DisplayFont,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Animated Competitive Rank & XP Progress Banner (with EXAM READY pulse!)
            item {
                val bannerInteraction = remember { MutableInteractionSource() }
                val bannerPressed by bannerInteraction.collectIsPressedAsState()
                val bannerScale by animateFloatAsState(
                    targetValue = if (bannerPressed) 0.98f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "banner_scale"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .graphicsLayer {
                            scaleX = bannerScale
                            scaleY = bannerScale
                        }
                        .defaultMinSize(minHeight = 60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkStageSurfaceBg)
                        .border(
                            width = if (isExamReady) 1.5.dp else 1.dp,
                            color = if (isExamReady) LimeVolt else if (IsDarkTheme) StudioBorderSoft else Color.Transparent,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable(
                            interactionSource = bannerInteraction,
                            indication = null
                        ) {
                            GameSoundEngine.playButtonClick()
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (isExamReady) onOpenBriefing(-1) else onOpenAnimalGrades()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("xp_grade_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(LimeVolt),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimalGradeCrest(grade = grade, size = 30.dp)
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Rank ${grade.gradeIndex + 1} · ${grade.animalName}",
                                fontFamily = DisplayFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(end = 6.dp)
                            )
                            if (isExamReady) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = LimeVolt,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = examPulseScale
                                        scaleY = examPulseScale
                                    }
                                ) {
                                    Text(
                                        text = "EXAM READY!",
                                        fontFamily = TelemetryMonoFont,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = if (nextGrade != null) "${profile.experience} XP · Next ${nextGrade.animalName}" else "${profile.experience} XP · MAX",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LimeVolt,
                                    maxLines = 1
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedGradeProgress)
                                    .clip(RoundedCornerShape(50))
                                    .background(LimeVolt)
                            )
                        }
                    }

                    Text(
                        text = "$gradePct%",
                        fontFamily = TelemetryMonoFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = LimeVolt
                    )
                }
            }

            // 3. Tactile Alive Hero Arena Card: Quick Match (Primary) + Live 1v1
            item {
                val isLiveReady = isOnline && cloudUser.isSignedIn
                val heroInteraction = remember { MutableInteractionSource() }
                val heroPressed by heroInteraction.collectIsPressedAsState()
                val heroScale by animateFloatAsState(
                    targetValue = if (heroPressed) 0.97f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "hero_card_scale"
                )
                val playInteraction = remember { MutableInteractionSource() }
                val playPressed by playInteraction.collectIsPressedAsState()
                val playScale by animateFloatAsState(
                    targetValue = if (playPressed) 0.94f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "play_btn_scale"
                )
                val liveInteraction = remember { MutableInteractionSource() }
                val livePressed by liveInteraction.collectIsPressedAsState()
                val liveScale by animateFloatAsState(
                    targetValue = if (livePressed) 0.94f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "live_btn_scale"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .graphicsLayer {
                            scaleX = heroScale
                            scaleY = heroScale
                        }
                        .wrapContentHeight()
                        .shadow(
                            elevation = 14.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = CoralHero.copy(alpha = 0.28f),
                            spotColor = CoralHero.copy(alpha = 0.28f)
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .background(CoralHeroCardBrush)
                        .clickable(
                            interactionSource = heroInteraction,
                            indication = null
                        ) {
                            GameSoundEngine.playButtonClick()
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRunWithPreGameAd {
                                viewModel.startBattleSession(SessionMode.QUICK_MATCH)
                            }
                        }
                        .padding(15.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 24.dp, y = (-24).dp)
                            .size(108.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = HeroCardInk.copy(alpha = 0.16f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.5.dp)
                                                .clip(CircleShape)
                                                .background(HeroCardInk)
                                        )
                                        Text(
                                            text = when {
                                                !isOnline -> "OFFLINE · 3 ROUNDS"
                                                cloudUser.isSignedIn -> "3-ROUND ARENA"
                                                else -> "PRACTICE · 3 ROUNDS"
                                            },
                                            fontFamily = BodyFont,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = HeroCardInk,
                                            letterSpacing = 0.4.sp
                                        )
                                    }
                                }

                                Text(
                                    text = "Quick Match",
                                    fontFamily = DisplayFont,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = HeroCardInk,
                                    letterSpacing = (-0.3).sp
                                )
                                Text(
                                    text = if (history.isNotEmpty() && bestBattleScore > 0) {
                                        "${history.size} battles · Best $bestBattleScore pts"
                                    } else {
                                        "3 fun mini-games · 1 min rush"
                                    },
                                    fontFamily = BodyFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HeroCardInk.copy(alpha = 0.82f)
                                )
                            }

                            CoralBrainHeroIllustration(
                                compact = true,
                                modifier = Modifier
                                    .size(70.dp)
                                    .offset(y = brainFloatDp.dp)
                            )
                        }

                        // Integrated Bouncy Action Bar inside Hero Card
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = InverseSurfaceBg,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .graphicsLayer {
                                        scaleX = playScale
                                        scaleY = playScale
                                    }
                                    .clip(RoundedCornerShape(50))
                                    .clickable(
                                        interactionSource = playInteraction,
                                        indication = null
                                    ) {
                                        GameSoundEngine.playButtonClick()
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onRunWithPreGameAd {
                                            viewModel.startBattleSession(SessionMode.QUICK_MATCH)
                                        }
                                    }
                                    .testTag("ranked_battle_cta")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = InverseSurfaceContent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Play Now",
                                        fontFamily = DisplayFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InverseSurfaceContent,
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StudioSurfaceWhite.copy(alpha = if (isOnline) 0.96f else 0.74f),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .graphicsLayer {
                                        scaleX = liveScale
                                        scaleY = liveScale
                                    }
                                    .clip(RoundedCornerShape(50))
                                    .clickable(
                                        interactionSource = liveInteraction,
                                        indication = null
                                    ) {
                                        GameSoundEngine.playButtonClick()
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onRequestLiveMatch()
                                    }
                                    .testTag("live_match_arena_cta")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = when {
                                            !isOnline -> Icons.Filled.WifiOff
                                            !cloudUser.isSignedIn -> Icons.Filled.Lock
                                            else -> Icons.Filled.Public
                                        },
                                        contentDescription = "Live 1v1",
                                        tint = when {
                                            !isOnline -> InkSecondary
                                            isLiveReady -> CoralHero
                                            else -> InkPrimary
                                        },
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (!isOnline) "Live · Offline" else "Live 1v1",
                                        fontFamily = DisplayFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!isOnline) InkSecondary else InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Tactile Daily Workout Card
            item {
                val dailyRingTrack = StudioBorderSoft
                val dailyRingFill = CoralHero
                val dailyInteraction = remember { MutableInteractionSource() }
                val dailyPressed by dailyInteraction.collectIsPressedAsState()
                val dailyScale by animateFloatAsState(
                    targetValue = if (dailyPressed) 0.97f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "daily_workout_scale"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .graphicsLayer {
                            scaleX = dailyScale
                            scaleY = dailyScale
                        }
                        .defaultMinSize(minHeight = 60.dp)
                        .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = InkPrimary.copy(alpha = 0.06f))
                        .clip(RoundedCornerShape(18.dp))
                        .background(StudioSurfaceWhite)
                        .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                        .clickable(
                            interactionSource = dailyInteraction,
                            indication = null
                        ) {
                            GameSoundEngine.playButtonClick()
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRunWithPreGameAd {
                                viewModel.startBattleSession(SessionMode.DAILY_WORKOUT)
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("daily_seed_cta"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 4.dp.toPx()
                            drawCircle(
                                color = dailyRingTrack,
                                style = Stroke(width = stroke)
                            )
                            if (dailyDoneToday) {
                                drawArc(
                                    color = dailyRingFill,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                        }
                        Text(
                            text = if (dailyDoneToday) "Done" else "0/1",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (dailyDoneToday) CoralHero else InkPrimary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily workout",
                            fontFamily = DisplayFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = if (dailyDoneToday) {
                                "Best today: ${profile.bestDailyChallengeScore} pts · Replay"
                            } else {
                                "Boost ${weakestAxis.symbol} ${weakestAxis.label} · +150 Bonus XP"
                            },
                            fontFamily = BodyFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PastelLavenderBg
                    ) {
                        Text(
                            text = if (dailyDoneToday) "Again" else "Go",
                            fontFamily = DisplayFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = VioletText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // 5. Compact Expandable Daily Quests Card with Tap-to-Claim Celebration!
            if (dailyQuests.isNotEmpty()) {
                item {
                    DailyQuestsHomeCard(
                        quests = dailyQuests,
                        onClaimQuest = { quest ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.claimDailyQuestReward(quest.id)
                        },
                        onTapQuest = { quest ->
                            GameSoundEngine.playButtonClick()
                            when {
                                quest.isCompleted && !quest.isClaimed -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.claimDailyQuestReward(quest.id)
                                }
                                quest.isClaimed -> onOpenInsights()
                                quest.kind == DailyQuestKind.PLAY_AXIS && quest.targetAxis != null -> {
                                    val matchingGame = MiniGameType.availablePool(unlockedGameIds)
                                        .firstOrNull { it.primaryAxis == quest.targetAxis }
                                    if (matchingGame != null) {
                                        viewModel.startSoloTraining(matchingGame)
                                    } else {
                                        onOpenTrainingTab()
                                    }
                                }
                                else -> onRunWithPreGameAd {
                                    viewModel.startBattleSession(SessionMode.QUICK_MATCH)
                                }
                            }
                        }
                    )
                }
            }

            // 6. Tactile 3D Quick Action Row: Custom Mix, Rank Exam, Insights
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HomeQuickChipTile(
                        title = "Custom Mix",
                        subtitle = "Pick Skill",
                        bgColor = PastelLimeBg,
                        accentColor = LimeTextDark,
                        icon = Icons.Filled.SportsEsports,
                        onClick = onOpenCustomMix,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("practice_battle_cta")
                    )
                    HomeQuickChipTile(
                        title = "Rank Exam",
                        subtitle = if (isExamReady) "READY NOW!" else "R${(profile.gradeIndex + 2).coerceAtMost(25)} Test",
                        bgColor = PastelLemonBg,
                        accentColor = GoldText,
                        icon = Icons.Filled.School,
                        isHighlighted = isExamReady,
                        onClick = { onOpenBriefing(-1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("grade_exam_cta")
                    )
                    HomeQuickChipTile(
                        title = "Insights",
                        subtitle = "Weekly Goal",
                        bgColor = PastelSkyBg,
                        accentColor = SkyText,
                        icon = Icons.Filled.BarChart,
                        onClick = onOpenInsights,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyQuestsHomeCard(
    quests: List<DailyQuest>,
    onClaimQuest: (DailyQuest) -> Unit,
    onTapQuest: (DailyQuest) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val completedCount = quests.count { it.isCompleted }
    val claimableCount = quests.count { it.isCompleted && !it.isClaimed }
    val visibleQuests = remember(quests, expanded) {
        if (expanded) {
            quests
        } else {
            val featured = quests.firstOrNull { it.isCompleted && !it.isClaimed }
                ?: quests.firstOrNull { !it.isCompleted }
                ?: quests.firstOrNull()
            listOfNotNull(featured)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = InkPrimary.copy(alpha = 0.05f))
            .clip(RoundedCornerShape(18.dp))
            .background(StudioSurfaceWhite)
            .border(
                width = if (claimableCount > 0) 1.5.dp else 1.dp,
                color = if (claimableCount > 0) MintSuccess else StudioBorderSoft,
                shape = RoundedCornerShape(18.dp)
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("daily_quests_card"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                    GameSoundEngine.playButtonClick()
                    expanded = !expanded
                }
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Daily Quests",
                    fontFamily = DisplayFont,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        claimableCount > 0 -> MintSoftTint
                        completedCount == quests.size -> LimeSoftPill
                        else -> PastelLemonBg
                    }
                ) {
                    Text(
                        text = when {
                            claimableCount > 0 -> "$claimableCount READY!"
                            completedCount == quests.size -> "ALL DONE!"
                            else -> "$completedCount / ${quests.size}"
                        },
                        fontFamily = TelemetryMonoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            claimableCount > 0 -> MintText
                            completedCount == quests.size -> LimeTextDark
                            else -> GoldText
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (expanded) "Less" else "All ${quests.size}",
                    fontFamily = BodyFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = VioletText
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse quests" else "Show all quests",
                    tint = VioletText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        visibleQuests.forEach { quest ->
            val targetFraction = (quest.progress.toFloat() / quest.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            val animFraction by animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
                label = "quest_prog_${quest.id}"
            )
            val isClaimable = quest.isCompleted && !quest.isClaimed

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        when {
                            isClaimable -> MintSoftTint
                            quest.isClaimed -> MintSoftTint.copy(alpha = 0.45f)
                            else -> StudioSurfaceSoft
                        }
                    )
                    .border(
                        width = if (isClaimable) 1.dp else 0.dp,
                        color = if (isClaimable) MintSuccess.copy(alpha = 0.6f) else Color.Transparent,
                        shape = RoundedCornerShape(13.dp)
                    )
                    .clickable { onTapQuest(quest) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = when {
                        isClaimable -> Icons.Filled.AutoAwesome
                        quest.isClaimed -> Icons.Filled.CheckCircle
                        else -> Icons.Filled.Bolt
                    },
                    contentDescription = null,
                    tint = if (quest.isCompleted) MintText else CoralHero,
                    modifier = Modifier.size(17.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = quest.title,
                            fontFamily = BodyFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 6.dp)
                        )
                        if (isClaimable) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MintSuccess,
                                shadowElevation = 3.dp
                            ) {
                                Text(
                                    text = "Claim +${quest.rewardXp} XP",
                                    fontFamily = DisplayFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        } else {
                            Text(
                                text = if (quest.isClaimed) "Claimed ✓" else "${quest.progress}/${quest.target} · +${quest.rewardXp} XP",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (quest.isClaimed) MintText else VioletText
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(StudioBorderSoft)
                    ) {
                        if (animFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(if (quest.isCompleted) MintSuccess else CoralHero)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeQuickChipTile(
    title: String,
    subtitle: String,
    bgColor: Color,
    accentColor: Color,
    icon: ImageVector,
    isHighlighted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "quick_tile_scale"
    )
    val lipHeight = if (pressed) 1.dp else 3.dp

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(if (isHighlighted) TrophyGold else StudioShadowLip)
            .padding(bottom = lipHeight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(15.dp))
                .background(bgColor)
                .border(
                    width = if (isHighlighted) 1.5.dp else if (IsDarkTheme) 1.dp else 0.dp,
                    color = if (isHighlighted) TrophyGold else if (IsDarkTheme) StudioBorderSoft else Color.Transparent,
                    shape = RoundedCornerShape(15.dp)
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    GameSoundEngine.playButtonClick()
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
                .padding(horizontal = 9.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(StudioSurfaceWhite.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    fontFamily = DisplayFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontFamily = BodyFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// =====================================================================
// TAB 1 — PLAYFUL GALAXY UNIVERSE + TINDER SWIPE GAMES EXPLORER
// =====================================================================

@Composable
private fun ExploreAllGamesTab(
    profile: PlayerProfileEntity,
    gameRecords: Map<Int, GameRecordEntity>,
    unlockedGameIds: Set<Int>,
    viewModel: MindRushViewModel,
    initialAxisFilter: CognitiveAxis?,
    onConsumeInitialAxisFilter: () -> Unit,
    onOpenBriefing: (Int) -> Unit,
    onRunWithPreGameAd: (() -> Unit) -> Unit,
    onUnlockGameWithAd: (MiniGameType) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showSearchBar by rememberSaveable { mutableStateOf(false) }
    var showBubbleGrid by rememberSaveable { mutableStateOf(false) }
    var activeFilter by rememberSaveable { mutableStateOf(ExploreFilter.ALL) }
    var deckIndex by rememberSaveable { mutableIntStateOf(0) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    LaunchedEffect(initialAxisFilter) {
        if (initialAxisFilter != null) {
            activeFilter = when (initialAxisFilter) {
                CognitiveAxis.SPEED -> ExploreFilter.SPEED
                CognitiveAxis.JUDGMENT -> ExploreFilter.JUDGMENT
                CognitiveAxis.CALCULATION -> ExploreFilter.CALCULATION
                CognitiveAxis.ACCURACY -> ExploreFilter.ACCURACY
                CognitiveAxis.OBSERVATION -> ExploreFilter.OBSERVATION
                CognitiveAxis.MEMORY -> ExploreFilter.MEMORY
            }
            deckIndex = 0
            onConsumeInitialAxisFilter()
        }
    }

    val allEntries = remember {
        MiniGameType.entries.map { game ->
            ExploreEntry(
                gameType = game,
                title = game.title,
                subtitle = "${game.primaryAxis.label} · ${game.subtitle}",
                pastelVariant = game.pastelVariant
            )
        }
    }

    val filtered = remember(searchQuery, activeFilter, gameRecords, unlockedGameIds) {
        allEntries.filter { entry ->
            val game = entry.gameType ?: return@filter false
            val matchesQuery = searchQuery.isBlank() ||
                entry.title.contains(searchQuery, ignoreCase = true) ||
                entry.subtitle.contains(searchQuery, ignoreCase = true) ||
                game.goalText.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (activeFilter) {
                ExploreFilter.ALL -> true
                ExploreFilter.FAVORITES -> gameRecords[game.originalId]?.isFavorite == true
                ExploreFilter.CALCULATION -> game.primaryAxis == CognitiveAxis.CALCULATION || game.secondaryAxis == CognitiveAxis.CALCULATION
                ExploreFilter.MEMORY -> game.primaryAxis == CognitiveAxis.MEMORY || game.secondaryAxis == CognitiveAxis.MEMORY
                ExploreFilter.JUDGMENT -> game.primaryAxis == CognitiveAxis.JUDGMENT || game.secondaryAxis == CognitiveAxis.JUDGMENT
                ExploreFilter.OBSERVATION -> game.primaryAxis == CognitiveAxis.OBSERVATION || game.secondaryAxis == CognitiveAxis.OBSERVATION
                ExploreFilter.SPEED -> game.primaryAxis == CognitiveAxis.SPEED || game.secondaryAxis == CognitiveAxis.SPEED
                ExploreFilter.ACCURACY -> game.primaryAxis == CognitiveAxis.ACCURACY || game.secondaryAxis == CognitiveAxis.ACCURACY
            }
            matchesQuery && matchesFilter
        }.sortedByDescending { entry ->
            val id = entry.gameType?.originalId ?: -1
            if (id in unlockedGameIds) 1 else 0
        }
    }

    val safeIndex = if (filtered.isEmpty()) 0 else ((deckIndex % filtered.size) + filtered.size) % filtered.size
    val cardOffsetX = remember { Animatable(0f) }
    val cardPopScale = remember { Animatable(1f) }
    var isCardTransitioning by remember { mutableStateOf(false) }

    val virtualMultiplier = if (filtered.size >= 3) 400 else 1
    val orbitCenterBase = if (filtered.size >= 3) filtered.size * 200 else 0
    val orbitListState = rememberLazyListState(initialFirstVisibleItemIndex = orbitCenterBase)

    LaunchedEffect(activeFilter, filtered.size) {
        deckIndex = 0
        cardOffsetX.snapTo(0f)
        cardPopScale.snapTo(1f)
        if (filtered.isNotEmpty()) {
            orbitListState.scrollToItem(orbitCenterBase)
        }
    }

    // Bottom Galaxy Orbit Strip ONLY drives active game when the user touches & moves the strip itself.
    // Swiping the top card NEVER auto-scrolls the bottom strip — keeping the center hub static and consistent.
    LaunchedEffect(orbitListState, filtered.size, showBubbleGrid, searchQuery) {
        if (showBubbleGrid || searchQuery.isNotBlank() || filtered.isEmpty()) return@LaunchedEffect
        var userTouchedOrbit = false
        snapshotFlow {
            val layout = orbitListState.layoutInfo
            val center = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
            val closestVirtual = layout.visibleItemsInfo.minByOrNull { info ->
                abs((info.offset + info.size / 2f) - center)
            }?.index
            orbitListState.isScrollInProgress to closestVirtual
        }
            .distinctUntilChanged()
            .collect { (scrolling, closestVirtual) ->
                if (scrolling) {
                    userTouchedOrbit = true
                    if (closestVirtual != null) {
                        val realIdx = ((closestVirtual % filtered.size) + filtered.size) % filtered.size
                        if (realIdx != deckIndex) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            GameSoundEngine.playSoftStep()
                            deckIndex = realIdx
                            scope.launch {
                                cardPopScale.snapTo(0.96f)
                                cardPopScale.animateTo(
                                    1f,
                                    spring(dampingRatio = 0.80f, stiffness = 420f)
                                )
                            }
                        }
                    }
                } else if (userTouchedOrbit) {
                    if (closestVirtual != null) {
                        val realIdx = ((closestVirtual % filtered.size) + filtered.size) % filtered.size
                        if (realIdx != deckIndex) {
                            deckIndex = realIdx
                        }
                    }
                    userTouchedOrbit = false
                }
            }
    }

    fun launchOrUnlockGame(game: MiniGameType) {
        val unlocked = game.originalId in unlockedGameIds
        if (!unlocked) {
            onUnlockGameWithAd(game)
        } else {
            onRunWithPreGameAd {
                viewModel.startSoloTraining(gameType = game, skipHowTo = false)
            }
        }
    }

    fun swipeCard(direction: Int, throwWidthPx: Float = 1080f) {
        if (filtered.isEmpty() || isCardTransitioning) return
        val currentGame = filtered[safeIndex].gameType ?: return
        isCardTransitioning = true
        scope.launch {
            try {
                val targetX = direction * (throwWidthPx * 1.18f)
                cardOffsetX.animateTo(
                    targetValue = targetX,
                    animationSpec = tween(
                        durationMillis = 225,
                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    )
                )
                if (direction > 0) {
                    val alreadyFav = gameRecords[currentGame.originalId]?.isFavorite == true
                    if (!alreadyFav) {
                        viewModel.toggleFavorite(currentGame.originalId)
                    }
                }
                deckIndex = (safeIndex + 1) % filtered.size
                cardOffsetX.snapTo(0f)
            } finally {
                isCardTransitioning = false
            }
        }
    }

    fun swipePrevious(throwWidthPx: Float = 1080f) {
        if (filtered.size <= 1 || isCardTransitioning) return
        isCardTransitioning = true
        scope.launch {
            try {
                val prevIdx = if (safeIndex == 0) filtered.lastIndex else safeIndex - 1
                cardOffsetX.snapTo(-throwWidthPx * 0.92f)
                deckIndex = prevIdx
                cardOffsetX.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f)
                )
            } finally {
                isCardTransitioning = false
            }
        }
    }

    val isGridActive = showBubbleGrid || searchQuery.isNotBlank()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioCanvasBg)
    ) {
        val containerWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(360f)
        val isCompactWidth = maxWidth < 365.dp
        val isWideWidth = maxWidth >= 540.dp
        val hPad = when {
            isCompactWidth -> 12.dp
            maxWidth >= 600.dp -> 22.dp
            else -> 16.dp
        }
        val isWideGrid = isWideWidth
        val isCompactHeight = maxHeight < 650.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(TopHeaderWashBrush)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Responsive Adaptive Header: Title (weight 1f) + Search + Friendly Screen-Adaptive Grid/Deck Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = hPad),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Game Universe",
                        fontFamily = DisplayFont,
                        fontSize = when {
                            isCompactWidth -> 18.sp
                            isWideWidth -> 22.sp
                            else -> 20.sp
                        },
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        letterSpacing = (-0.3).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${unlockedGameIds.size} of ${MiniGameType.entries.size} open · ${if (isGridActive) "Tap any game" else "Swipe cards"}",
                        fontFamily = BodyFont,
                        fontSize = if (isCompactWidth) 10.5.sp else 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val controlVisualHeight = when {
                    isCompactWidth -> 40.dp
                    isWideWidth -> 46.dp
                    else -> 42.dp
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactWidth) 4.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(CircleShape)
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                showSearchBar = !showSearchBar
                                if (!showSearchBar) {
                                    searchQuery = ""
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }
                            }
                            .testTag("explore_search_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(controlVisualHeight)
                                .shadow(2.dp, CircleShape)
                                .clip(CircleShape)
                                .background(if (showSearchBar) InverseSurfaceBg else StudioSurfaceWhite)
                                .border(1.dp, StudioBorderSoft, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (showSearchBar) Icons.Filled.Close else Icons.Filled.Search,
                                contentDescription = if (showSearchBar) "Close Search" else "Search Games",
                                tint = if (showSearchBar) InverseSurfaceContent else InkPrimary,
                                modifier = Modifier.size(if (isCompactWidth) 18.dp else 20.dp)
                            )
                        }
                    }

                    val toggleInteraction = remember { MutableInteractionSource() }
                    val togglePressed by toggleInteraction.collectIsPressedAsState()
                    val toggleScale by animateFloatAsState(
                        targetValue = if (togglePressed) 0.92f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "grid_toggle_scale"
                    )
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .graphicsLayer {
                                scaleX = toggleScale
                                scaleY = toggleScale
                            }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = toggleInteraction,
                                indication = null
                            ) {
                                GameSoundEngine.playButtonClick()
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showBubbleGrid = !showBubbleGrid
                            }
                            .testTag("explore_view_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(controlVisualHeight)
                                .shadow(2.dp, CircleShape)
                                .clip(CircleShape)
                                .background(if (isGridActive) CoralSoftTint else StudioSurfaceWhite)
                                .border(
                                    width = 1.dp,
                                    color = if (isGridActive) CoralHero.copy(alpha = 0.45f) else StudioBorderSoft,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isGridActive) Icons.Filled.ViewCarousel else Icons.Filled.GridView,
                                contentDescription = if (isGridActive) "Switch to Deck View" else "Switch to Grid View",
                                tint = CoralHero,
                                modifier = Modifier.size(if (isCompactWidth) 18.dp else 20.dp)
                            )
                        }
                    }
                }
            }

            // Expandable Search Input (hidden by default for clean, distraction-free play!)
            AnimatedVisibility(visible = showSearchBar) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Find a mini-game or skill...",
                            fontFamily = BodyFont,
                            fontSize = 12.5.sp,
                            color = InkMuted
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    ),
                    shape = RoundedCornerShape(16.dp),
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable { searchQuery = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear",
                                    tint = InkSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioSurfaceWhite,
                        unfocusedContainerColor = StudioSurfaceWhite,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary,
                        cursorColor = CoralHero,
                        focusedBorderColor = CoralHero,
                        unfocusedBorderColor = StudioBorderSoft
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .testTag("explore_search_input")
                )
            }

            // Playful Skill Category Orbs / Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = hPad),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                ExploreFilter.entries.forEach { filter ->
                    val active = filter == activeFilter
                    val (pillBg, pillText) = filter.colors()
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                activeFilter = filter
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) InverseSurfaceBg else pillBg,
                            shadowElevation = if (active) 4.dp else 1.dp,
                            modifier = Modifier.border(
                                width = 1.dp,
                                color = if (active) InverseSurfaceBg else StudioBorderSoft,
                                shape = RoundedCornerShape(50)
                            )
                        ) {
                            Text(
                                text = filter.label,
                                fontFamily = BodyFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) InverseSurfaceContent else pillText,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = hPad),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(StudioSurfaceWhite)
                            .border(1.dp, StudioBorderSoft, RoundedCornerShape(24.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (activeFilter == ExploreFilter.FAVORITES && searchQuery.isBlank()) {
                                "No Favorite Games Yet"
                            } else {
                                "No Games Found"
                            },
                            fontFamily = DisplayFont,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Swipe right or tap the heart on any game card to save your favorites here!",
                            fontFamily = BodyFont,
                            fontSize = 13.sp,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CoralHero,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    activeFilter = ExploreFilter.ALL
                                    searchQuery = ""
                                }
                        ) {
                            Text(
                                text = "Show All 50 Games",
                                fontFamily = DisplayFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            } else if (isGridActive) {
                // Cosmic Bubble Grid (when user toggles Grid or searches)
                val cols = if (isWideGrid) 3 else 2
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = hPad, end = hPad, top = 4.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = filtered.chunked(cols),
                        key = { row -> row.first().gameType?.originalId ?: -1 }
                    ) { rowEntries ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowEntries.forEach { entry ->
                                val game = entry.gameType!!
                                val rec = gameRecords[game.originalId]
                                val isUnlocked = game.originalId in unlockedGameIds
                                Box(modifier = Modifier.weight(1f)) {
                                    CosmicBubbleGridCard(
                                        game = game,
                                        bestScore = rec?.bestScore ?: 0,
                                        isFavorite = rec?.isFavorite == true,
                                        isUnlocked = isUnlocked,
                                        onToggleFavorite = { viewModel.toggleFavorite(game.originalId) },
                                        onOpenDetail = { onOpenBriefing(game.originalId) },
                                        onQuickPlay = { launchOrUnlockGame(game) }
                                    )
                                }
                            }
                            repeat(cols - rowEntries.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                // DEFAULT PLAYFUL MODE: Tinder Swipe Card Stack + Galaxy Watch Orbital Horizon
                val activeGame = filtered[safeIndex].gameType!!
                val activeRecord = gameRecords[activeGame.originalId]
                val isActiveUnlocked = activeGame.originalId in unlockedGameIds
                val isActiveFavorite = activeRecord?.isFavorite == true
                val swipeThresholdPx = with(density) { 105.dp.toPx() }

                // 1. iOS-Grade Fluid 3D Tinder Card Stack
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = hPad),
                    contentAlignment = Alignment.Center
                ) {
                    val stackLayers = minOf(3, filtered.size)
                    for (layer in (stackLayers - 1) downTo 0) {
                        val itemIdx = (safeIndex + layer) % filtered.size
                        val cardGame = filtered[itemIdx].gameType ?: continue
                        val cardRecord = gameRecords[cardGame.originalId]
                        val cardUnlocked = cardGame.originalId in unlockedGameIds
                        val isFront = layer == 0

                        val dragProgress = (abs(cardOffsetX.value) / swipeThresholdPx).coerceIn(0f, 1f)
                        val layerScale = when (layer) {
                            0 -> cardPopScale.value
                            1 -> 0.94f + (0.06f * dragProgress)
                            else -> 0.88f + (0.06f * dragProgress)
                        }
                        val layerOffsetY = when (layer) {
                            0 -> 0.dp
                            1 -> (12f * (1f - dragProgress)).dp
                            else -> (22f - 10f * dragProgress).dp
                        }
                        val baseTilt = when (layer) {
                            0 -> 0f
                            1 -> -2.0f * (1f - dragProgress)
                            else -> 2.4f - (0.4f * dragProgress)
                        }

                        val frontCardModifier = if (isFront) {
                            Modifier
                                .fillMaxSize()
                                .padding(bottom = if (isCompactHeight) 6.dp else 12.dp)
                                .graphicsLayer {
                                    cameraDistance = 16f * density.density
                                    translationX = cardOffsetX.value
                                    translationY = abs(cardOffsetX.value) * 0.045f
                                    rotationZ = (cardOffsetX.value / 26f).coerceIn(-12f, 12f)
                                    rotationY = -(cardOffsetX.value / containerWidthPx * 8f).coerceIn(-7f, 7f)
                                    scaleX = layerScale
                                    scaleY = layerScale
                                    alpha = (1f - ((abs(cardOffsetX.value) - containerWidthPx * 0.55f) / (containerWidthPx * 0.5f)).coerceIn(0f, 0.35f))
                                }
                                .pointerInput(safeIndex, filtered.size, containerWidthPx) {
                                    val velocityTracker = VelocityTracker()
                                    detectHorizontalDragGestures(
                                        onDragStart = {
                                            velocityTracker.resetTracking()
                                        },
                                        onDragEnd = {
                                            val vx = velocityTracker.calculateVelocity().x
                                            scope.launch {
                                                val fastFlick = abs(vx) > 650f && abs(cardOffsetX.value) > 28f
                                                if (abs(cardOffsetX.value) >= swipeThresholdPx || fastFlick) {
                                                    val dir = if (fastFlick) (if (vx > 0f) 1 else -1) else (if (cardOffsetX.value > 0f) 1 else -1)
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    GameSoundEngine.playButtonClick()
                                                    swipeCard(dir, containerWidthPx)
                                                } else {
                                                    cardOffsetX.animateTo(
                                                        targetValue = 0f,
                                                        animationSpec = spring(
                                                            dampingRatio = 0.72f,
                                                            stiffness = 380f
                                                        )
                                                    )
                                                }
                                            }
                                        },
                                        onDragCancel = {
                                            scope.launch {
                                                cardOffsetX.animateTo(
                                                    0f,
                                                    spring(dampingRatio = 0.76f, stiffness = 380f)
                                                )
                                            }
                                        },
                                        onHorizontalDrag = { change, dragAmount ->
                                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                                            scope.launch {
                                                cardOffsetX.snapTo(cardOffsetX.value + dragAmount)
                                            }
                                        }
                                    )
                                }
                        } else {
                            Modifier
                                .fillMaxSize()
                                .padding(bottom = if (isCompactHeight) 6.dp else 12.dp)
                                .graphicsLayer {
                                    translationY = with(density) { layerOffsetY.toPx() }
                                    rotationZ = baseTilt
                                    scaleX = layerScale
                                    scaleY = layerScale
                                    alpha = when (layer) {
                                        1 -> 0.90f + (0.10f * dragProgress)
                                        else -> 0.76f + (0.14f * dragProgress)
                                    }
                                }
                        }

                        GalaxySwipeGameCard(
                            game = cardGame,
                            cardPosition = itemIdx + 1,
                            totalCards = filtered.size,
                            bestScore = cardRecord?.bestScore ?: 0,
                            isFavorite = cardRecord?.isFavorite == true,
                            isUnlocked = cardUnlocked,
                            isCompact = isCompactHeight,
                            dragOffsetPx = if (isFront) cardOffsetX.value else 0f,
                            swipeThresholdPx = swipeThresholdPx,
                            onTapCard = {
                                if (isFront) {
                                    GameSoundEngine.playButtonClick()
                                    onOpenBriefing(cardGame.originalId)
                                }
                            },
                            modifier = frontCardModifier
                        )
                    }
                }

                // 2. Tinder-Style Playful Action Dock (Prev, Next, PLAY, Favorite)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Prev / Undo with smooth left slide-in
                    Surface(
                        shape = CircleShape,
                        color = StudioSurfaceWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.dp, StudioBorderSoft, CircleShape)
                            .clip(CircleShape)
                            .clickable(enabled = filtered.size > 1) {
                                GameSoundEngine.playButtonClick()
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                swipePrevious(containerWidthPx)
                            }
                            .testTag("explore_deck_prev_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Replay,
                                contentDescription = "Previous Game",
                                tint = InkSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Skip / Next Card (Left Swipe)
                    Surface(
                        shape = CircleShape,
                        color = CoralSoftTint,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(52.dp)
                            .border(1.5.dp, CoralHero.copy(alpha = 0.35f), CircleShape)
                            .clip(CircleShape)
                            .clickable(enabled = filtered.size > 1) {
                                GameSoundEngine.playButtonClick()
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                swipeCard(-1, containerWidthPx)
                            }
                            .testTag("explore_deck_next_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Next Game",
                                tint = CoralHero,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Big Primary PLAY / UNLOCK Pill Button
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isActiveUnlocked) CoralHero else TrophyGoldDark,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 136.dp, minHeight = 52.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                launchOrUnlockGame(activeGame)
                            }
                            .testTag("explore_deck_play_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isActiveUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isActiveUnlocked) "PLAY" else "UNLOCK",
                                fontFamily = DisplayFont,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    // Favorite / Love Button
                    Surface(
                        shape = CircleShape,
                        color = if (isActiveFavorite) CoralHero else StudioSurfaceWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(52.dp)
                            .border(
                                1.5.dp,
                                if (isActiveFavorite) CoralHero else StudioBorderSoft,
                                CircleShape
                            )
                            .clip(CircleShape)
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.toggleFavorite(activeGame.originalId)
                            }
                            .testTag("explore_deck_fav_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isActiveFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite Game",
                                tint = if (isActiveFavorite) Color.White else CoralHero,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // 3. Galaxy Watch Universe Curved Orbital Carousel:
                // Surrounding orbit stays static on card swipe; fixed Center Hub updates game icon & name cleanly!
                GalaxyUniverseOrbitStrip(
                    entries = filtered,
                    activeGame = activeGame,
                    isActiveUnlocked = isActiveUnlocked,
                    unlockedGameIds = unlockedGameIds,
                    listState = orbitListState,
                    virtualMultiplier = virtualMultiplier,
                    onTapCenterHub = {
                        GameSoundEngine.playButtonClick()
                        onOpenBriefing(activeGame.originalId)
                    },
                    onSelectIndex = { pickedIdx ->
                        GameSoundEngine.playButtonClick()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        deckIndex = pickedIdx
                        scope.launch {
                            cardPopScale.snapTo(0.95f)
                            cardPopScale.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 420f))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun GalaxySwipeGameCard(
    game: MiniGameType,
    cardPosition: Int,
    totalCards: Int,
    bestScore: Int,
    isFavorite: Boolean,
    isUnlocked: Boolean,
    isCompact: Boolean,
    dragOffsetPx: Float,
    swipeThresholdPx: Float,
    onTapCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (axisTopTint, axisBottomTint, axisAccent) = when (game.primaryAxis) {
        CognitiveAxis.SPEED -> Triple(PastelSkyBg, StudioSurfaceWhite, SkyText)
        CognitiveAxis.JUDGMENT -> Triple(PastelPeachBg, StudioSurfaceWhite, CoralTextDark)
        CognitiveAxis.CALCULATION -> Triple(PastelLemonBg, StudioSurfaceWhite, GoldText)
        CognitiveAxis.ACCURACY -> Triple(PastelLimeBg, StudioSurfaceWhite, LimeTextDark)
        CognitiveAxis.OBSERVATION -> Triple(PastelLavenderBg, StudioSurfaceWhite, VioletText)
        CognitiveAxis.MEMORY -> Triple(PastelPinkBg, StudioSurfaceWhite, CoralHero)
    }

    val likeAlpha = (dragOffsetPx / swipeThresholdPx).coerceIn(0f, 1f)
    val nextAlpha = (-dragOffsetPx / swipeThresholdPx).coerceIn(0f, 1f)
    val coralDotColor = CoralHero
    val goldDotColor = TrophyGold

    Box(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = axisAccent.copy(alpha = 0.22f),
                spotColor = axisAccent.copy(alpha = 0.22f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(axisTopTint, axisBottomTint)))
            .border(
                width = 1.6.dp,
                color = if (isUnlocked) StudioBorderSoft else goldDotColor.copy(alpha = 0.55f),
                shape = RoundedCornerShape(28.dp)
            )
            .clickable { onTapCard() }
            .testTag("explore_card_${game.originalId}")
    ) {
        // Playful Galaxy Orbit Rings & Twinkling Stars backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.44f
            val baseR = size.minDimension * 0.34f
            drawCircle(
                color = axisAccent.copy(alpha = 0.10f),
                radius = baseR * 1.15f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = axisAccent.copy(alpha = 0.08f),
                radius = baseR * 1.55f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2.dp.toPx())
            )
            // Orbiting mini planet dots
            drawCircle(axisAccent.copy(alpha = 0.28f), 5.dp.toPx(), Offset(cx - baseR * 1.12f, cy - baseR * 0.35f))
            drawCircle(coralDotColor.copy(alpha = 0.28f), 4.dp.toPx(), Offset(cx + baseR * 1.22f, cy + baseR * 0.22f))
            drawCircle(goldDotColor.copy(alpha = 0.36f), 3.5.dp.toPx(), Offset(cx + baseR * 0.72f, cy - baseR * 1.05f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = if (isCompact) 14.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Meta Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = StudioSurfaceWhite.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = "${game.primaryAxis.symbol} ${game.primaryAxis.label}",
                        fontFamily = DisplayFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = axisAccent,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isFavorite) {
                        Surface(shape = CircleShape, color = CoralSoftTint) {
                            Box(
                                modifier = Modifier.size(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = "Favorite",
                                    tint = CoralHero,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                    if (!isUnlocked) {
                        Surface(shape = RoundedCornerShape(50), color = TrophyGoldTint) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = GoldText,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "RANK OR AD",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldText
                                )
                            }
                        }
                    } else if (bestScore > 0) {
                        Surface(shape = RoundedCornerShape(50), color = MintSoftTint) {
                            Text(
                                text = "BEST $bestScore",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MintText,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    } else {
                        Surface(shape = RoundedCornerShape(50), color = StudioSurfaceWhite.copy(alpha = 0.85f)) {
                            Text(
                                text = "$cardPosition / $totalCards",
                                fontFamily = TelemetryMonoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Centerpiece Glowing Galaxy Planet Artwork
            val orbSize = if (isCompact) 108.dp else 132.dp
            Box(
                modifier = Modifier
                    .size(orbSize + 18.dp)
                    .clip(CircleShape)
                    .background(StudioSurfaceWhite.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(orbSize)
                        .shadow(10.dp, CircleShape, ambientColor = axisAccent.copy(alpha = 0.25f))
                        .clip(CircleShape)
                        .background(StudioSurfaceWhite)
                        .border(2.5.dp, axisAccent.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    MiniGameArtworkCanvas(
                        gameType = game,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (!isUnlocked) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ModalScrim.copy(alpha = 0.32f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Kid-Friendly Title & Goal Hook
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = game.title,
                    fontFamily = DisplayFont,
                    fontSize = if (isCompact) 20.sp else 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = game.goalText,
                    fontFamily = BodyFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "← Swipe Next   •   Tap for Info   •   Save ♥ →",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkMuted
                )
            }
        }

        // Tinder Swipe Stamps
        if (likeAlpha > 0.08f) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MintSuccess.copy(alpha = 0.92f * likeAlpha),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(20.dp)
                    .graphicsLayer { rotationZ = -12f }
            ) {
                Text(
                    text = "♥ SAVE",
                    fontFamily = DisplayFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
        if (nextAlpha > 0.08f) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CoralHero.copy(alpha = 0.92f * nextAlpha),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .graphicsLayer { rotationZ = 12f }
            ) {
                Text(
                    text = "NEXT →",
                    fontFamily = DisplayFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun GalaxyUniverseOrbitStrip(
    entries: List<ExploreEntry>,
    activeGame: MiniGameType,
    isActiveUnlocked: Boolean,
    unlockedGameIds: Set<Int>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    virtualMultiplier: Int,
    onTapCenterHub: () -> Unit,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val snapFling = rememberSnapFlingBehavior(lazyListState = listState)
    val arcLineColor = StudioBorderSoft
    val centerGlowColor = CoralHero
    val canvasBg = StudioCanvasBg
    val totalCount = entries.size * virtualMultiplier

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(108.dp)
    ) {
        val slotWidth = 68.dp
        val itemSpacing = 4.dp
        val centerPadding = ((maxWidth - slotWidth) / 2f).coerceAtLeast(16.dp)

        // Subtle curved Galaxy Watch orbital horizon arc + center spotlight halo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val arcPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h * 0.72f)
                quadraticTo(w * 0.5f, h * 0.34f, w, h * 0.72f)
            }
            drawPath(
                path = arcPath,
                color = arcLineColor.copy(alpha = 0.75f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(
                color = centerGlowColor.copy(alpha = 0.12f),
                radius = 40.dp.toPx(),
                center = Offset(w * 0.5f, h * 0.44f)
            )
        }

        // Surrounding touch-movable circular orbital track (stays calm & static during card swipes!)
        LazyRow(
            state = listState,
            flingBehavior = snapFling,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = centerPadding),
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(count = totalCount) { virtualIdx ->
                val realIdx = virtualIdx % entries.size
                val game = entries[realIdx].gameType ?: return@items
                val isUnlocked = game.originalId in unlockedGameIds

                val layoutInfo = listState.layoutInfo
                val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == virtualIdx }
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                val distFraction = if (itemInfo != null && viewportCenter > 0f) {
                    val itemCenter = itemInfo.offset + itemInfo.size / 2f
                    (abs(itemCenter - viewportCenter) / viewportCenter).coerceIn(0f, 1f)
                } else 0.7f

                val targetScale = (0.94f - 0.18f * distFraction).coerceIn(0.76f, 0.94f)
                val arcDropPx = with(density) { (distFraction * distFraction * 16f).dp.toPx() }
                // Hide items directly behind the fixed Center Hub so there is never any visual doubling
                val centerOccludeAlpha = (distFraction * 4.5f).coerceIn(0f, 1f)

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(slotWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = targetScale
                            scaleY = targetScale
                            translationY = arcDropPx
                            alpha = centerOccludeAlpha
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onSelectIndex(realIdx) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(2.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.08f))
                                .clip(CircleShape)
                                .background(StudioSurfaceWhite)
                                .border(1.2.dp, StudioBorderSoft, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            MiniGameArtworkCanvas(
                                gameType = game,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (!isUnlocked) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(ModalScrim.copy(alpha = 0.34f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Locked",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Fixed Static Center Spotlight Hub: stays anchored in center while icon & title smoothly update on swipe!
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .width(96.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .clickable { onTapCenterHub() }
                .testTag("galaxy_center_spotlight")
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(canvasBg.copy(alpha = 0.94f)),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = activeGame to isActiveUnlocked,
                    transitionSpec = {
                        (fadeIn(tween(180)) + scaleIn(
                            initialScale = 0.84f,
                            animationSpec = spring(dampingRatio = 0.75f, stiffness = 420f)
                        )) togetherWith (fadeOut(tween(130)) + scaleOut(targetScale = 1.08f))
                    },
                    label = "center_orbit_icon_morph"
                ) { (shownGame, unlocked) ->
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .shadow(
                                elevation = 12.dp,
                                shape = CircleShape,
                                ambientColor = CoralHero.copy(alpha = 0.44f),
                                spotColor = CoralHero.copy(alpha = 0.44f)
                            )
                            .clip(CircleShape)
                            .background(StudioSurfaceWhite)
                            .border(2.8.dp, CoralHero, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        MiniGameArtworkCanvas(
                            gameType = shownGame,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (!unlocked) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(ModalScrim.copy(alpha = 0.34f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            AnimatedContent(
                targetState = activeGame.title,
                transitionSpec = {
                    fadeIn(tween(170)) togetherWith fadeOut(tween(120))
                },
                label = "center_orbit_title_morph"
            ) { shownTitle ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CoralSoftTint
                ) {
                    Text(
                        text = shownTitle,
                        fontFamily = DisplayFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CoralHero,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .widthIn(max = 88.dp)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CosmicBubbleGridCard(
    game: MiniGameType,
    bestScore: Int,
    isFavorite: Boolean,
    isUnlocked: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenDetail: () -> Unit,
    onQuickPlay: () -> Unit
) {
    val (cardBg, skillColor) = when (game.primaryAxis) {
        CognitiveAxis.SPEED -> PastelSkyBg to SkyText
        CognitiveAxis.JUDGMENT -> PastelPeachBg to CoralTextDark
        CognitiveAxis.CALCULATION -> PastelLemonBg to GoldText
        CognitiveAxis.ACCURACY -> PastelLimeBg to LimeTextDark
        CognitiveAxis.OBSERVATION -> PastelLavenderBg to VioletText
        CognitiveAxis.MEMORY -> PastelPinkBg to CoralHero
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp), ambientColor = InkPrimary.copy(alpha = 0.06f))
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(cardBg, StudioSurfaceWhite)))
            .border(
                width = 1.2.dp,
                color = if (isUnlocked) StudioBorderSoft else TrophyGold.copy(alpha = 0.45f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable {
                GameSoundEngine.playButtonClick()
                onOpenDetail()
            }
            .padding(11.dp)
            .testTag("explore_card_${game.originalId}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(50), color = StudioSurfaceWhite.copy(alpha = 0.90f)) {
                Text(
                    text = if (!isUnlocked) "LOCKED" else if (bestScore > 0) "BEST $bestScore" else game.primaryAxis.shortLabel,
                    fontFamily = TelemetryMonoFont,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (!isUnlocked) GoldText else skillColor,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable {
                        GameSoundEngine.playButtonClick()
                        onToggleFavorite()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) CoralHero else InkMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(62.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(StudioSurfaceWhite)
                .border(1.5.dp, skillColor.copy(alpha = 0.28f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            MiniGameArtworkCanvas(gameType = game, modifier = Modifier.fillMaxSize())
            if (!isUnlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ModalScrim.copy(alpha = 0.38f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = game.title,
                fontFamily = DisplayFont,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${game.primaryAxis.symbol} ${game.primaryAxis.label}",
                fontFamily = BodyFont,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = skillColor,
                maxLines = 1
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = if (isUnlocked) CoralHero else TrophyGoldDark,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(50))
                .clickable {
                    GameSoundEngine.playButtonClick()
                    onQuickPlay()
                }
        ) {
            Row(
                modifier = Modifier.padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isUnlocked) "Play" else "Unlock",
                    fontFamily = DisplayFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Lightweight loading overlay shown while fetching an on-demand Google AdMob Rewarded Ad.
 */
@Composable
private fun RewardedAdLoadingDialog() {
    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = StudioSurfaceWhite,
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .border(1.dp, StudioBorderSoft, RoundedCornerShape(20.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.8.dp,
                    color = CoralHero
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Loading Ad...",
                        fontFamily = DisplayFont,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = "Preparing rewarded video",
                        fontFamily = BodyFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary
                    )
                }
            }
        }
    }
}

/**
 * Clean studio-grade gate shown when a Guest player taps 1v1 Live Match.
 * Offers one-tap Google Sign-In and immediately launches Live Match once authenticated.
 */
@Composable
private fun LiveMatchSignInRequiredDialog(
    isSigningIn: Boolean,
    onDismiss: () -> Unit,
    onSignInWithGoogle: () -> Unit
) {
    Dialog(onDismissRequest = { if (!isSigningIn) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = StudioSurfaceWhite,
            shadowElevation = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, StudioBorderSoft, RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkStageSurfaceBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = null,
                        tint = LimeVolt,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = TrophyGoldTint
                    ) {
                        Text(
                            text = "GUEST PRACTICE MODE",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldText,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = "Sign in for Live 1v1",
                        fontFamily = DisplayFont,
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Sign in with Google to play real 1v1 battles and save your match scores.",
                        fontFamily = BodyFont,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = StudioSurfaceWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.2.dp, StudioBorderSoft, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(enabled = !isSigningIn) {
                            GameSoundEngine.playButtonClick()
                            onSignInWithGoogle()
                        }
                        .testTag("live_match_signin_google_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.2.dp,
                                color = CoralHero
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Signing in...",
                                fontFamily = DisplayFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        } else {
                            GoogleGMarkIcon(modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Continue with Google",
                                fontFamily = DisplayFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                    }
                }

                TextButton(
                    onClick = {
                        GameSoundEngine.playButtonClick()
                        onDismiss()
                    },
                    enabled = !isSigningIn,
                    modifier = Modifier.testTag("live_match_keep_practicing_btn")
                ) {
                    Text(
                        text = "Keep Practicing",
                        fontFamily = BodyFont,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkSecondary
                    )
                }
            }
        }
    }
}


