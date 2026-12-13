package me.mindrush.ui.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.mindrush.ui.audio.GameSoundEngine

/**
 * Production-ready Google AdMob Controller configured with official Google Test Ad Unit IDs:
 * - Pre-Game Interstitial Ad (`ca-app-pub-3940256099942544/1033173712`)
 * - Rewarded Mini-Game Unlock Ad (`ca-app-pub-3940256099942544/5224354917`)
 *
 * Preloads ads in the background and handles on-demand RewardedAd loading when tapped.
 * Unlocks are granted strictly via Google AdMob's `onUserEarnedReward` callback.
 */
object AdMobManager {
    private const val TAG = "MindRushAdMob"

    // Default Google AdMob Test Ad Unit IDs (automatically overridden when ADMOB_INTERSTITIAL_UNIT_ID / ADMOB_REWARDED_UNIT_ID are set in Secrets / .env)
    private const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    val INTERSTITIAL_AD_UNIT_ID: String
        get() = resolveUnitId(
            configured = runCatching { me.mindrush.BuildConfig.ADMOB_INTERSTITIAL_UNIT_ID }.getOrDefault(""),
            fallbackTestId = TEST_INTERSTITIAL_AD_UNIT_ID
        )

    val REWARDED_AD_UNIT_ID: String
        get() = resolveUnitId(
            configured = runCatching { me.mindrush.BuildConfig.ADMOB_REWARDED_UNIT_ID }.getOrDefault(""),
            fallbackTestId = TEST_REWARDED_AD_UNIT_ID
        )

    private fun resolveUnitId(configured: String, fallbackTestId: String): String {
        val trimmed = configured.trim()
        return if (trimmed.startsWith("ca-app-pub-") && trimmed.contains("/")) {
            trimmed
        } else {
            fallbackTestId
        }
    }

    private var isInitialized = false
    private var interstitialAd: InterstitialAd? = null
    private var isInterstitialLoading = false

    private var rewardedAd: RewardedAd? = null
    private var isRewardedLoading = false

    private val _isInterstitialReady = MutableStateFlow(false)
    val isInterstitialReady: StateFlow<Boolean> = _isInterstitialReady.asStateFlow()

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    fun init(context: Context) {
        val appContext = context.applicationContext
        if (!isInitialized) {
            isInitialized = true
            try {
                MobileAds.initialize(appContext) {
                    preloadInterstitial(appContext)
                    preloadRewarded(appContext)
                }
            } catch (e: Exception) {
                Log.w(TAG, "MobileAds initialization skipped: ${e.message}")
            }
        } else {
            preloadInterstitial(appContext)
            preloadRewarded(appContext)
        }
    }

    fun preloadInterstitial(context: Context) {
        if (interstitialAd != null || isInterstitialLoading) return
        val appContext = context.applicationContext
        isInterstitialLoading = true
        try {
            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(
                appContext,
                INTERSTITIAL_AD_UNIT_ID,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isInterstitialLoading = false
                        _isInterstitialReady.value = true
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        interstitialAd = null
                        isInterstitialLoading = false
                        _isInterstitialReady.value = false
                        Log.d(TAG, "Interstitial failed to load: ${adError.message}")
                    }
                }
            )
        } catch (e: Exception) {
            isInterstitialLoading = false
            _isInterstitialReady.value = false
        }
    }

    fun preloadRewarded(context: Context) {
        if (rewardedAd != null || isRewardedLoading) return
        val appContext = context.applicationContext
        isRewardedLoading = true
        try {
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(
                appContext,
                REWARDED_AD_UNIT_ID,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        isRewardedLoading = false
                        _isRewardedReady.value = true
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        rewardedAd = null
                        isRewardedLoading = false
                        _isRewardedReady.value = false
                        Log.d(TAG, "Rewarded ad failed to load: ${adError.message}")
                    }
                }
            )
        } catch (e: Exception) {
            isRewardedLoading = false
            _isRewardedReady.value = false
        }
    }

    // Smart Ad Pacing: First 2 completed sessions are 100% ad-free; thereafter at most 1 interstitial
    // every 3 completed sessions AND at least 3 minutes apart — always post-match, never blocking Play!
    private const val FIRST_AD_FREE_SESSIONS = 2
    private const val SESSIONS_BETWEEN_ADS = 3
    private const val MIN_INTERSTITIAL_COOLDOWN_MS = 180_000L

    private var completedSessionsCount = 0
    private var sessionsSinceLastAd = 0
    private var lastInterstitialShownAtMs = 0L

    fun recordSessionCompleted() {
        completedSessionsCount += 1
        sessionsSinceLastAd += 1
    }

    fun isPostMatchInterstitialEligible(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (completedSessionsCount <= FIRST_AD_FREE_SESSIONS) return false
        if (sessionsSinceLastAd < SESSIONS_BETWEEN_ADS) return false
        if (lastInterstitialShownAtMs > 0L && (nowMs - lastInterstitialShownAtMs) < MIN_INTERSTITIAL_COOLDOWN_MS) {
            return false
        }
        return true
    }

    /**
     * Kept for source compatibility — no longer blocks gameplay before a match starts.
     */
    fun showPreGameInterstitial(
        context: Context,
        onProceed: () -> Unit
    ) {
        preloadInterstitial(context)
        onProceed()
    }

    /**
     * Shows a post-match interstitial only when the player has passed the ad-free grace period,
     * completed enough sessions since the last ad, and the cooldown timer has expired.
     * Never blocks if offline or ad is not yet cached.
     */
    fun showPostMatchInterstitialIfEligible(
        context: Context,
        onProceed: () -> Unit
    ) {
        val nowMs = System.currentTimeMillis()
        if (!isPostMatchInterstitialEligible(nowMs)) {
            preloadInterstitial(context)
            onProceed()
            return
        }

        val activity = context.findActivity()
        val ad = interstitialAd
        if (activity == null || ad == null) {
            preloadInterstitial(context)
            onProceed()
            return
        }

        interstitialAd = null
        _isInterstitialReady.value = false
        sessionsSinceLastAd = 0
        lastInterstitialShownAtMs = nowMs
        var proceeded = false
        fun safeProceed() {
            if (!proceeded) {
                proceeded = true
                GameSoundEngine.resumeAll()
                preloadInterstitial(activity.applicationContext)
                onProceed()
            }
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                GameSoundEngine.pauseAll()
            }

            override fun onAdDismissedFullScreenContent() {
                safeProceed()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                safeProceed()
            }
        }

        try {
            ad.show(activity)
        } catch (e: Exception) {
            safeProceed()
        }
    }

    /**
     * Displays a real Google AdMob Rewarded Ad to unlock a mini-game locally on this device.
     * - If an ad is already preloaded, shows it immediately.
     * - If not yet cached, performs an on-demand `RewardedAd.load()` while signaling [onLoadingChanged].
     * - Grants the unlock strictly when AdMob's `onUserEarnedReward` callback fires.
     * - If the user closes early or the ad fails to fill (e.g. offline), calls [onAdUnavailable].
     */
    fun showRewardedUnlockAd(
        context: Context,
        onLoadingChanged: (Boolean) -> Unit,
        onRewardEarned: () -> Unit,
        onAdUnavailable: (String) -> Unit
    ) {
        val activity = context.findActivity()
        if (activity == null) {
            onAdUnavailable("Unable to open ad right now. Please try again.")
            return
        }

        val cachedAd = rewardedAd
        if (cachedAd != null) {
            rewardedAd = null
            _isRewardedReady.value = false
            presentLoadedRewardedAd(
                activity = activity,
                ad = cachedAd,
                onRewardEarned = onRewardEarned,
                onAdUnavailable = onAdUnavailable
            )
            return
        }

        // Load a fresh rewarded ad on demand
        onLoadingChanged(true)
        try {
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(
                activity.applicationContext,
                REWARDED_AD_UNIT_ID,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        onLoadingChanged(false)
                        if (activity.isFinishing || activity.isDestroyed) {
                            rewardedAd = ad
                            _isRewardedReady.value = true
                            return
                        }
                        presentLoadedRewardedAd(
                            activity = activity,
                            ad = ad,
                            onRewardEarned = onRewardEarned,
                            onAdUnavailable = onAdUnavailable
                        )
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        onLoadingChanged(false)
                        Log.w(TAG, "On-demand RewardedAd failed to load: ${adError.message}")
                        onAdUnavailable("Ad unavailable right now. Check your connection and try again.")
                    }
                }
            )
        } catch (e: Exception) {
            onLoadingChanged(false)
            Log.w(TAG, "On-demand RewardedAd exception: ${e.message}")
            onAdUnavailable("Ad unavailable right now. Please try again.")
        }
    }

    private fun presentLoadedRewardedAd(
        activity: Activity,
        ad: RewardedAd,
        onRewardEarned: () -> Unit,
        onAdUnavailable: (String) -> Unit
    ) {
        var rewardGranted = false

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                GameSoundEngine.pauseAll()
            }

            override fun onAdDismissedFullScreenContent() {
                GameSoundEngine.resumeAll()
                preloadRewarded(activity.applicationContext)
                if (rewardGranted) {
                    onRewardEarned()
                } else {
                    onAdUnavailable("Watch the full ad to unlock this game.")
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                GameSoundEngine.resumeAll()
                preloadRewarded(activity.applicationContext)
                onAdUnavailable("Couldn't show ad right now. Please try again.")
            }
        }

        try {
            ad.show(activity) {
                rewardGranted = true
            }
        } catch (e: Exception) {
            GameSoundEngine.resumeAll()
            preloadRewarded(activity.applicationContext)
            onAdUnavailable("Couldn't show ad right now. Please try again.")
        }
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
