package me.mindrush.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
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
import kotlin.math.roundToInt

private enum class HubTab(val label: String, val icon: ImageVector) {
    HOME("Arena", Icons.Filled.Home),
    TRAINING("Train", Icons.Filled.SportsEsports),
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
        ALL -> InverseSurfaceBg to InverseSurfaceContent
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
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(idx) }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = InkMuted,
                            modifier = Modifier.size(20.dp)
                        )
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
    val gradeProgress = if (rawGradeProgress > 0f) rawGradeProgress.coerceIn(0.06f, 1f) else 0f
    val gradePct = (rawGradeProgress * 100).roundToInt()

    val (todayEpoch, _) = remember { MindRushRepository.currentLocalDayEpochAndWeekday() }
    val dailyDoneToday = profile.lastDailySeedDay == todayEpoch
    val dailyStreakDays by viewModel.dailyStreakDaysState.collectAsStateWithLifecycle()
    val dailyQuests by viewModel.dailyQuestsState.collectAsStateWithLifecycle()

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

    val pickAGameList = remember(unlockedGameIds) {
        listOf(
            MiniGameType.FLICK_MASTER,
            MiniGameType.SIMPLICITY,
            MiniGameType.TOUCH_THE_NUMBER,
            MiniGameType.COLOR_OF_DECEPTION,
            MiniGameType.OPERATIONS,
            MiniGameType.HIGH_OR_LOW,
            MiniGameType.BIRD_WATCHING,
            MiniGameType.CONCENTRATION
        ).sortedByDescending { it.originalId in unlockedGameIds }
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
            contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Bar: Full-width Avatar + Name/Grade + Settings, followed by compact Status/Streak/XP pills
            item {
                @OptIn(ExperimentalLayoutApi::class)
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
                                .padding(end = 8.dp)
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    onOpenProfileTab()
                                }
                        ) {
                            Box(modifier = Modifier.size(44.dp)) {
                                PlayerAvatarBadge(
                                    photoPath = customAvatarPath,
                                    grade = grade,
                                    avatarColorIndex = profile.avatarColorIndex,
                                    size = 42.dp,
                                    borderColor = StudioCanvasBg,
                                    borderWidth = 1.5.dp,
                                    contentDescription = "Your profile photo",
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .shadow(6.dp, CircleShape, ambientColor = MemoryViolet.copy(alpha = 0.25f), spotColor = MemoryViolet.copy(alpha = 0.25f))
                                )
                                // Network & Account Mode Status Indicator Dot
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
                                    text = profile.name,
                                    fontFamily = DisplayFont,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when {
                                        !isOnline -> "Offline · Practice Mode"
                                        cloudUser.isSignedIn -> "${grade.animalName} · G${grade.gradeIndex}"
                                        else -> "Practice Mode · ${grade.animalName}"
                                    },
                                    fontFamily = BodyFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (!isOnline) CoralTextDark else InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(3.dp, RoundedCornerShape(13.dp))
                                .clip(RoundedCornerShape(13.dp))
                                .background(StudioSurfaceWhite)
                                .border(1.dp, StudioBorderSoft, RoundedCornerShape(13.dp))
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

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = when {
                                !isOnline -> CoralSoftTint
                                cloudUser.isSignedIn -> MintSoftTint
                                else -> TrophyGoldTint
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (!isOnline) {
                                    Icon(
                                        imageVector = Icons.Filled.WifiOff,
                                        contentDescription = "Offline",
                                        tint = CoralTextDark,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                                Text(
                                    text = when {
                                        !isOnline -> "OFFLINE"
                                        cloudUser.isSignedIn -> "ONLINE"
                                        else -> "GUEST"
                                    },
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when {
                                        !isOnline -> CoralTextDark
                                        cloudUser.isSignedIn -> MintText
                                        else -> GoldText
                                    },
                                    letterSpacing = 0.4.sp
                                )
                            }
                        }

                        // Daily Play Streak Flame Pill
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (dailyStreakDays > 0) CoralSoftTint else StudioSurfaceWhite,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (dailyStreakDays > 0) CoralHero.copy(alpha = 0.42f) else StudioBorderSoft,
                                    RoundedCornerShape(50)
                                )
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    onOpenInsights()
                                }
                                .testTag("daily_streak_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = "Daily Streak",
                                    tint = if (dailyStreakDays > 0) CoralHero else InkMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${dailyStreakDays}d Streak",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (dailyStreakDays > 0) CoralTextDark else InkSecondary
                                )
                            }
                        }

                        // Experience & Rank Pill
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = StudioSurfaceWhite,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .border(1.dp, StudioBorderSoft, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    onOpenAnimalGrades()
                                }
                                .testTag("xp_grade_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "Animal Grade",
                                    tint = TrophyGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${profile.experience} XP",
                                    fontFamily = TelemetryMonoFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                            }
                        }

                        if (!cloudUser.isSignedIn && isOnline) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CoralHero,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(enabled = !cloudUser.isSyncing) {
                                        GameSoundEngine.playButtonClick()
                                        onQuickSignIn()
                                    }
                                    .testTag("dashboard_guest_signin_strip")
                            ) {
                                Text(
                                    text = if (cloudUser.isSyncing) "Signing in..." else "Sign In",
                                    fontFamily = DisplayFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Dark Animal Grade Progress Banner Card (placed right below header, above challenge card)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .defaultMinSize(minHeight = 58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkStageSurfaceBg)
                        .then(
                            if (IsDarkTheme) {
                                Modifier.border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                            } else {
                                Modifier
                            }
                        )
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            onOpenAnimalGrades()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(LimeVolt),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimalGradeCrest(grade = grade, size = 28.dp)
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
                                text = "Rank ${grade.gradeIndex} · ${grade.animalName}",
                                fontFamily = DisplayFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (nextGrade != null) "Next: ${nextGrade.animalName}" else "Top Rank!",
                                fontFamily = BodyFont,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = LimeVolt
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(gradeProgress)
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

            // Unified Hero Arena Card: Quick Match (Primary) + Live 1v1 (Integrated Action)
            item {
                val isLiveReady = isOnline && cloudUser.isSignedIn
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .wrapContentHeight()
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(22.dp),
                            ambientColor = CoralHero.copy(alpha = 0.28f),
                            spotColor = CoralHero.copy(alpha = 0.28f)
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .background(CoralHeroCardBrush)
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            onRunWithPreGameAd {
                                viewModel.startBattleSession(SessionMode.QUICK_MATCH)
                            }
                        }
                        .padding(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 24.dp, y = (-24).dp)
                            .size(104.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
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
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = HeroCardInk,
                                    letterSpacing = (-0.3).sp
                                )
                                Text(
                                    text = "3 fun mini-games · 1 min",
                                    fontFamily = BodyFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HeroCardInk.copy(alpha = 0.80f)
                                )
                            }

                            CoralBrainHeroIllustration(
                                compact = true,
                                modifier = Modifier.size(68.dp)
                            )
                        }

                        // Integrated Mode Action Bar inside the Single Hero Card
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
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        onRunWithPreGameAd {
                                            viewModel.startBattleSession(SessionMode.QUICK_MATCH)
                                        }
                                    }
                                    .testTag("ranked_battle_cta")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = InverseSurfaceContent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Play Now",
                                        fontFamily = DisplayFont,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InverseSurfaceContent,
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StudioSurfaceWhite.copy(alpha = if (isOnline) 0.94f else 0.72f),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        GameSoundEngine.playButtonClick()
                                        onRequestLiveMatch()
                                    }
                                    .testTag("live_match_arena_cta")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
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
                                        fontSize = 12.5.sp,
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

            // Daily Workout Card (honest local-day completion ring & +150 Bonus XP)
            item {
                val dailyRingTrack = StudioBorderSoft
                val dailyRingFill = CoralHero
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .defaultMinSize(minHeight = 58.dp)
                        .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = InkPrimary.copy(alpha = 0.05f))
                        .clip(RoundedCornerShape(18.dp))
                        .background(StudioSurfaceWhite)
                        .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                        .clickable {
                            GameSoundEngine.playButtonClick()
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
                        modifier = Modifier.size(38.dp),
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
                            fontSize = 13.5.sp,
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
                        shape = RoundedCornerShape(10.dp),
                        color = PastelLavenderBg
                    ) {
                        Text(
                            text = if (dailyDoneToday) "Again" else "Go",
                            fontFamily = BodyFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = VioletText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Daily Quests Card (3 quick habit-building goals with automatic Bonus XP)
            if (dailyQuests.isNotEmpty()) {
                item {
                    DailyQuestsHomeCard(
                        quests = dailyQuests,
                        onTapQuest = { quest ->
                            GameSoundEngine.playButtonClick()
                            when {
                                quest.isCompleted -> onOpenInsights()
                                quest.kind == DailyQuestKind.PLAY_AXIS && quest.targetAxis != null -> {
                                    val matchingGame = MiniGameType.availablePool(unlockedGameIds)
                                        .firstOrNull { it.primaryAxis == quest.targetAxis }
                                    if (matchingGame != null) {
                                        viewModel.startSoloTraining(matchingGame)
                                    } else {
                                        onOpenTrainingTab()
                                    }
                                }
                                else -> viewModel.startBattleSession(SessionMode.QUICK_MATCH)
                            }
                        }
                    )
                }
            }

            // Quick Action Row: Custom Mix, Grade Exam, Insights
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
                        title = "Grade Exam",
                        subtitle = "G${(profile.gradeIndex + 1).coerceAtMost(24)} Test",
                        bgColor = PastelLemonBg,
                        accentColor = GoldText,
                        icon = Icons.Filled.School,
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

            // "Pick a game" + "See all" Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 1.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pick a game",
                        fontFamily = DisplayFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        letterSpacing = (-0.2).sp
                    )
                    Text(
                        text = "See all",
                        fontFamily = BodyFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CoralHero,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                GameSoundEngine.playButtonClick()
                                onOpenTrainingTab()
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            // Edge-to-edge Horizontal Carousel aligned cleanly with 16dp start/end padding
            item {
                val cardPalettes = listOf(
                    PastelLavenderBg to VioletText,
                    PastelPeachBg to CoralTextDark,
                    PastelLemonBg to GoldText,
                    PastelSkyBg to SkyText,
                    PastelLimeBg to LimeTextDark
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(pickAGameList.size) { index ->
                        val game = pickAGameList[index]
                        val (cardBg, skillColor) = cardPalettes[index % cardPalettes.size]
                        val best = gameRecords[game.originalId]?.bestScore ?: 0
                        val isUnlocked = game.originalId in unlockedGameIds

                        Column(
                            modifier = Modifier
                                .width(124.dp)
                                .defaultMinSize(minHeight = 128.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(cardBg)
                                .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(17.dp))
                                .clickable {
                                    GameSoundEngine.playButtonClick()
                                    onOpenBriefing(game.originalId)
                                }
                                .padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .shadow(4.dp, RoundedCornerShape(13.dp))
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(StudioSurfaceWhite),
                                    contentAlignment = Alignment.Center
                                ) {
                                    MiniGameArtworkCanvas(
                                        gameType = game,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                if (!isUnlocked) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = TrophyGoldTint
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = "Locked",
                                                tint = GoldText,
                                                modifier = Modifier.size(9.dp)
                                            )
                                            Text(
                                                text = "AD",
                                                fontFamily = TelemetryMonoFont,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GoldText
                                            )
                                        }
                                    }
                                } else if (best > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = StudioSurfaceWhite.copy(alpha = 0.88f)
                                    ) {
                                        Text(
                                            text = "$best",
                                            fontFamily = TelemetryMonoFont,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = game.title,
                                    fontFamily = DisplayFont,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary,
                                    lineHeight = 15.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${game.primaryAxis.symbol} ${game.primaryAxis.label}",
                                    fontFamily = BodyFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = skillColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyQuestsHomeCard(
    quests: List<DailyQuest>,
    onTapQuest: (DailyQuest) -> Unit
) {
    val completedCount = quests.count { it.isCompleted }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = InkPrimary.copy(alpha = 0.05f))
            .clip(RoundedCornerShape(18.dp))
            .background(StudioSurfaceWhite)
            .border(1.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("daily_quests_card"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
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
                color = if (completedCount == quests.size) LimeSoftPill else PastelLemonBg
            ) {
                Text(
                    text = if (completedCount == quests.size) "ALL DONE!" else "$completedCount / ${quests.size} Done",
                    fontFamily = TelemetryMonoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (completedCount == quests.size) LimeTextDark else GoldText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        quests.forEach { quest ->
            val fraction = (quest.progress.toFloat() / quest.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (quest.isCompleted) MintSoftTint.copy(alpha = 0.65f) else StudioSurfaceSoft)
                    .clickable { onTapQuest(quest) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (quest.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = if (quest.isCompleted) MintText else CoralHero,
                    modifier = Modifier.size(16.dp)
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
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (quest.isCompleted) "✓ +${quest.rewardXp} XP" else "${quest.progress}/${quest.target} · +${quest.rewardXp} XP",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (quest.isCompleted) MintText else VioletText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(StudioBorderSoft)
                    ) {
                        if (fraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction)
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(bgColor)
            .then(
                if (IsDarkTheme) {
                    Modifier.border(1.dp, StudioBorderSoft, RoundedCornerShape(15.dp))
                } else {
                    Modifier
                }
            )
            .clickable {
                GameSoundEngine.playButtonClick()
                onClick()
            }
            .padding(horizontal = 9.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(StudioSurfaceWhite.copy(alpha = 0.90f)),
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
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =====================================================================
// TAB 1 — SCREEN #9 · TRAINING LIBRARY (ALL 30 MINI-GAMES)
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
    var activeFilter by rememberSaveable { mutableStateOf(ExploreFilter.ALL) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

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
            onConsumeInitialAxisFilter()
        }
    }

    val weakestSkillPair = remember(profile, gameRecords) {
        val axes = listOf(
            CognitiveAxis.SPEED to profile.speedScore,
            CognitiveAxis.JUDGMENT to profile.judgmentScore,
            CognitiveAxis.CALCULATION to profile.calculationScore,
            CognitiveAxis.ACCURACY to profile.accuracyScore,
            CognitiveAxis.OBSERVATION to profile.observationScore,
            CognitiveAxis.MEMORY to profile.memoryScore
        )
        val weakestAxis = axes.minByOrNull { it.second }?.first ?: CognitiveAxis.OBSERVATION
        val rawScore = axes.minByOrNull { it.second }?.second ?: 0
        val display100 = if (rawScore <= 0) 48 else (rawScore / 10f).roundToInt().coerceIn(12, 99)
        val targetGame = MiniGameType.entries
            .filter { it.primaryAxis == weakestAxis }
            .minByOrNull { gameRecords[it.originalId]?.timesPlayed ?: 0 }
            ?: MiniGameType.TOUCH_THE_NUMBER
        Triple(weakestAxis, display100, targetGame)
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

    val filtered = remember(searchQuery, activeFilter, gameRecords) {
        allEntries.filter { entry ->
            val matchesQuery = searchQuery.isBlank() ||
                entry.title.contains(searchQuery, ignoreCase = true) ||
                entry.subtitle.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (activeFilter) {
                ExploreFilter.ALL -> true
                ExploreFilter.FAVORITES -> entry.gameType != null && (gameRecords[entry.gameType.originalId]?.isFavorite == true)
                ExploreFilter.CALCULATION -> entry.gameType?.primaryAxis == CognitiveAxis.CALCULATION || entry.gameType?.secondaryAxis == CognitiveAxis.CALCULATION
                ExploreFilter.MEMORY -> entry.gameType?.primaryAxis == CognitiveAxis.MEMORY || entry.gameType?.secondaryAxis == CognitiveAxis.MEMORY
                ExploreFilter.JUDGMENT -> entry.gameType?.primaryAxis == CognitiveAxis.JUDGMENT || entry.gameType?.secondaryAxis == CognitiveAxis.JUDGMENT
                ExploreFilter.OBSERVATION -> entry.gameType?.primaryAxis == CognitiveAxis.OBSERVATION || entry.gameType?.secondaryAxis == CognitiveAxis.OBSERVATION
                ExploreFilter.SPEED -> entry.gameType?.primaryAxis == CognitiveAxis.SPEED || entry.gameType?.secondaryAxis == CognitiveAxis.SPEED
                ExploreFilter.ACCURACY -> entry.gameType?.primaryAxis == CognitiveAxis.ACCURACY || entry.gameType?.secondaryAxis == CognitiveAxis.ACCURACY
            }
            matchesQuery && matchesFilter
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioCanvasBg)
    ) {
        val isWideLibrary = maxWidth >= 520.dp
        val hPad = when {
            maxWidth < 350.dp -> 12.dp
            maxWidth >= 600.dp -> 22.dp
            else -> 16.dp
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(TopHeaderWashBrush)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(start = hPad, end = hPad, top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Header Row: "Training" + Unlocked count pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Brain Games",
                        fontFamily = DisplayFont,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        letterSpacing = (-0.3).sp
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StudioSurfaceWhite,
                        shadowElevation = 2.dp,
                        modifier = Modifier.border(1.dp, StudioBorderSoft, RoundedCornerShape(50))
                    ) {
                        Text(
                            text = "${unlockedGameIds.size} / ${MiniGameType.entries.size} Open",
                            fontFamily = BodyFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoralHero,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Weakest Skill Banner
            item {
                val (weakAxis, weakScore100, suggestedGame) = weakestSkillPair
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(WeakestSkillBannerBrush)
                        .border(1.5.dp, StudioBorderSoft, RoundedCornerShape(18.dp))
                        .clickable {
                            GameSoundEngine.playButtonClick()
                            onOpenBriefing(suggestedGame.originalId)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(StudioSurfaceWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Psychology,
                            contentDescription = null,
                            tint = CoralHero,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "YOUR TOP FOCUS",
                            fontFamily = BodyFont,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoralTextDark,
                            letterSpacing = 0.7.sp
                        )
                        Text(
                            text = "${weakAxis.symbol} ${weakAxis.label} boost",
                            fontFamily = DisplayFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Score $weakScore100 · Try ${suggestedGame.title}",
                            fontFamily = BodyFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = InverseSurfaceBg
                    ) {
                        Text(
                            text = "Train",
                            fontFamily = BodyFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = InverseSurfaceContent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Search Bar + Colored Category Filter Pills
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search games by name or skill...",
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
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = {
                            Box(
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CoralHero)
                                    .clickable {
                                        keyboardController?.hide()
                                        focusManager.clearFocus()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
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
                            .testTag("explore_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ExploreFilter.entries.forEach { filter ->
                            val active = filter == activeFilter
                            val (pillBg, pillText) = filter.colors()
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) InverseSurfaceBg else pillBg,
                                modifier = Modifier.clickable {
                                    GameSoundEngine.playButtonClick()
                                    activeFilter = filter
                                }
                            ) {
                                Text(
                                    text = filter.label,
                                    fontFamily = BodyFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) InverseSurfaceContent else pillText,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(StudioSurfaceSoft)
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (activeFilter == ExploreFilter.FAVORITES && searchQuery.isBlank()) {
                                "No favorite games pinned yet"
                            } else {
                                "No games match \"$searchQuery\""
                            },
                            fontFamily = DisplayFont,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Tap the heart on any game row or switch back to All games.",
                            fontFamily = BodyFont,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Normal,
                            color = InkSecondary
                        )
                    }
                }
            } else if (isWideLibrary) {
                items(
                    items = filtered.chunked(2),
                    key = { pair -> pair.first().gameType?.originalId ?: -1 }
                ) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { entry ->
                            val rec = entry.gameType?.let { gameRecords[it.originalId] }
                            val isUnlocked = entry.gameType == null || (entry.gameType.originalId in unlockedGameIds)
                            Box(modifier = Modifier.weight(1f)) {
                                TrainingLibraryGameRow(
                                    entry = entry,
                                    bestScore = rec?.bestScore ?: 0,
                                    timesPlayed = rec?.timesPlayed ?: 0,
                                    isFavorite = rec?.isFavorite == true,
                                    isUnlocked = isUnlocked,
                                    onToggleFavorite = {
                                        entry.gameType?.let { viewModel.toggleFavorite(it.originalId) }
                                    },
                                    onOpenDetail = {
                                        onOpenBriefing(entry.gameType?.originalId ?: -1)
                                    },
                                    onQuickPlay = {
                                        val g = entry.gameType
                                        if (g != null && !isUnlocked) {
                                            onUnlockGameWithAd(g)
                                        } else {
                                            onRunWithPreGameAd {
                                                if (g != null) {
                                                    viewModel.startSoloTraining(gameType = g, skipHowTo = false)
                                                } else {
                                                    viewModel.startForceGradeUpExam()
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(filtered, key = { it.gameType?.originalId ?: -1 }) { entry ->
                    val rec = entry.gameType?.let { gameRecords[it.originalId] }
                    val isUnlocked = entry.gameType == null || (entry.gameType.originalId in unlockedGameIds)
                    TrainingLibraryGameRow(
                        entry = entry,
                        bestScore = rec?.bestScore ?: 0,
                        timesPlayed = rec?.timesPlayed ?: 0,
                        isFavorite = rec?.isFavorite == true,
                        isUnlocked = isUnlocked,
                        onToggleFavorite = {
                            entry.gameType?.let { viewModel.toggleFavorite(it.originalId) }
                        },
                        onOpenDetail = {
                            onOpenBriefing(entry.gameType?.originalId ?: -1)
                        },
                        onQuickPlay = {
                            val g = entry.gameType
                            if (g != null && !isUnlocked) {
                                onUnlockGameWithAd(g)
                            } else {
                                onRunWithPreGameAd {
                                    if (g != null) {
                                        viewModel.startSoloTraining(gameType = g, skipHowTo = false)
                                    } else {
                                        viewModel.startForceGradeUpExam()
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Clean, responsive Game Library Row with Locked / Watch Ad to Unlock support.
 */
@Composable
private fun TrainingLibraryGameRow(
    entry: ExploreEntry,
    bestScore: Int,
    timesPlayed: Int,
    isFavorite: Boolean,
    isUnlocked: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenDetail: () -> Unit,
    onQuickPlay: () -> Unit
) {
    val thumbBg = when (entry.gameType?.primaryAxis) {
        CognitiveAxis.SPEED -> PastelSkyBg
        CognitiveAxis.JUDGMENT -> PastelPeachBg
        CognitiveAxis.CALCULATION -> PastelLemonBg
        CognitiveAxis.ACCURACY -> PastelLimeBg
        CognitiveAxis.OBSERVATION -> PastelLavenderBg
        CognitiveAxis.MEMORY -> PastelPinkBg
        null -> PastelLemonBg
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .shadow(3.dp, RoundedCornerShape(16.dp), ambientColor = InkPrimary.copy(alpha = 0.04f))
            .clip(RoundedCornerShape(16.dp))
            .background(StudioSurfaceWhite)
            .border(
                width = 1.dp,
                color = if (isUnlocked) StudioBorderSoft else TrophyGold.copy(alpha = 0.42f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable {
                GameSoundEngine.playButtonClick()
                onOpenDetail()
            }
            .padding(horizontal = 11.dp, vertical = 8.dp)
            .testTag("explore_card_${entry.gameType?.originalId ?: "exam"}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(thumbBg),
            contentAlignment = Alignment.Center
        ) {
            MiniGameArtworkCanvas(
                gameType = entry.gameType,
                modifier = Modifier.fillMaxSize()
            )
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
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = entry.title,
                    fontFamily = DisplayFont,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (!isUnlocked) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = TrophyGoldTint
                    ) {
                        Text(
                            text = "WATCH AD",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else if (entry.gameType != null && !entry.gameType.isDefaultUnlocked && timesPlayed == 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MintSoftTint
                    ) {
                        Text(
                            text = "UNLOCKED",
                            fontFamily = TelemetryMonoFont,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MintText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = if (!isUnlocked) {
                    "${entry.gameType?.primaryAxis?.symbol ?: ""} ${entry.gameType?.primaryAxis?.label ?: "Skill"} · Rank up free or Watch ad"
                } else if (bestScore > 0) {
                    "${entry.gameType?.primaryAxis?.symbol ?: ""} ${entry.gameType?.primaryAxis?.label ?: "Exam"} · Best $bestScore"
                } else if (timesPlayed > 0) {
                    "${entry.gameType?.primaryAxis?.symbol ?: ""} ${entry.gameType?.primaryAxis?.label ?: "Exam"} · Played ${timesPlayed}×"
                } else if (entry.gameType != null && !entry.gameType.isDefaultUnlocked) {
                    "${entry.gameType.primaryAxis.symbol} ${entry.gameType.primaryAxis.label} · Open"
                } else {
                    entry.subtitle
                },
                fontFamily = BodyFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (!isUnlocked) GoldText else InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (entry.gameType != null) {
            Box(
                modifier = Modifier
                    .size(38.dp)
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
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(38.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    ambientColor = (if (isUnlocked) CoralHero else TrophyGoldDark).copy(alpha = 0.28f),
                    spotColor = (if (isUnlocked) CoralHero else TrophyGoldDark).copy(alpha = 0.28f)
                )
                .clip(CircleShape)
                .background(if (isUnlocked) CoralHero else TrophyGoldDark)
                .clickable {
                    GameSoundEngine.playButtonClick()
                    onQuickPlay()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                contentDescription = if (isUnlocked) "Play ${entry.title}" else "Unlock ${entry.title}",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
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


