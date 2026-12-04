package me.mindrush.ui.ads

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AdMobManager {
    private val _isInterstitialReady = MutableStateFlow(false)
    val isInterstitialReady: StateFlow<Boolean> = _isInterstitialReady.asStateFlow()

    private val _isRewardedReady = MutableStateFlow(true)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    fun init(context: Context = Context()) = Unit
    fun preloadInterstitial(context: Context = Context()) = Unit
    fun preloadRewarded(context: Context = Context()) = Unit

    fun showPreGameInterstitial(
        context: Context,
        onProceed: () -> Unit
    ) {
        onProceed()
    }

    fun showRewardedUnlockAd(
        context: Context,
        onLoadingChanged: (Boolean) -> Unit,
        onRewardEarned: () -> Unit,
        onAdUnavailable: (String) -> Unit
    ) {
        onLoadingChanged(false)
        onRewardEarned()
    }
}
