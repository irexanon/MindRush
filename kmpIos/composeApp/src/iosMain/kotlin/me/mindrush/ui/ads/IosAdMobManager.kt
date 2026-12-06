package me.mindrush.ui.ads

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.mindrush.ui.audio.GameSoundEngine

/**
 * Type-safe Kotlin/Native -> Swift callback interfaces (avoids KotlinBoolean bridging pitfalls).
 */
interface IosInterstitialAdCallback {
    fun onProceed()
}

interface IosRewardedAdCallback {
    fun onLoadingChanged(isLoading: Boolean)
    fun onRewardEarned()
    fun onAdUnavailable(message: String)
}

interface IosAdMobBridge {
    fun initializeAds()
    fun preloadInterstitial()
    fun preloadRewarded()
    fun showPreGameInterstitial(callback: IosInterstitialAdCallback)
    fun showRewardedUnlockAd(callback: IosRewardedAdCallback)
}

/**
 * Production iOS AdMob Manager mirroring Android `AdMobManager`.
 * Delegates directly to the native Swift Google Mobile Ads SDK bridge (`IosAdMobBridgeImpl`).
 */
object AdMobManager {
    private var bridge: IosAdMobBridge? = null

    private val _isInterstitialReady = MutableStateFlow(false)
    val isInterstitialReady: StateFlow<Boolean> = _isInterstitialReady.asStateFlow()

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    fun registerBridge(iosBridge: IosAdMobBridge) {
        bridge = iosBridge
        iosBridge.initializeAds()
    }

    fun updateReadyStates(interstitialReady: Boolean, rewardedReady: Boolean) {
        _isInterstitialReady.value = interstitialReady
        _isRewardedReady.value = rewardedReady
    }

    fun pauseAudioForAd() {
        GameSoundEngine.pauseAll()
    }

    fun resumeAudioAfterAd() {
        GameSoundEngine.resumeAll()
    }

    fun init(context: Context = Context()) {
        bridge?.initializeAds()
    }

    fun preloadInterstitial(context: Context = Context()) {
        bridge?.preloadInterstitial()
    }

    fun preloadRewarded(context: Context = Context()) {
        bridge?.preloadRewarded()
    }

    fun showPreGameInterstitial(
        context: Context,
        onProceed: () -> Unit
    ) {
        val activeBridge = bridge
        if (activeBridge == null) {
            onProceed()
            return
        }
        var proceeded = false
        activeBridge.showPreGameInterstitial(object : IosInterstitialAdCallback {
            override fun onProceed() {
                if (!proceeded) {
                    proceeded = true
                    GameSoundEngine.resumeAll()
                    onProceed()
                }
            }
        })
    }

    fun showRewardedUnlockAd(
        context: Context,
        onLoadingChanged: (Boolean) -> Unit,
        onRewardEarned: () -> Unit,
        onAdUnavailable: (String) -> Unit
    ) {
        val activeBridge = bridge
        if (activeBridge == null) {
            onLoadingChanged(false)
            onAdUnavailable("Ad unavailable right now. Please try again.")
            return
        }
        activeBridge.showRewardedUnlockAd(object : IosRewardedAdCallback {
            override fun onLoadingChanged(isLoading: Boolean) {
                onLoadingChanged(isLoading)
            }

            override fun onRewardEarned() {
                GameSoundEngine.resumeAll()
                onRewardEarned()
            }

            override fun onAdUnavailable(message: String) {
                GameSoundEngine.resumeAll()
                onAdUnavailable(message)
            }
        })
    }
}
