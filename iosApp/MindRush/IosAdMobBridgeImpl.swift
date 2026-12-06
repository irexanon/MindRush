import Foundation
import UIKit
import GoogleMobileAds
import ComposeApp

/// Production Google Mobile Ads SDK bridge for iOS (Interstitial + Rewarded Unlock Ads).
/// Mirrors Android's `AdMobManager` behavior: preloads ads in background, pauses game audio
/// during full-screen ads, never blocks gameplay when offline, and strictly grants game unlocks
/// only when Google AdMob triggers the `userDidEarnRewardHandler`.
final class IosAdMobBridgeImpl: NSObject, IosAdMobBridge, GADFullScreenContentDelegate {
    static let shared = IosAdMobBridgeImpl()

    // Official Google AdMob iOS Test Ad Unit IDs (overridden via Info.plist when live IDs are configured)
    private let testInterstitialAdUnitID = "ca-app-pub-3940256099942544/4411468910"
    private let testRewardedAdUnitID = "ca-app-pub-3940256099942544/1712485313"

    private var isInitialized = false
    private var interstitialAd: GADInterstitialAd?
    private var isInterstitialLoading = false

    private var rewardedAd: GADRewardedAd?
    private var isRewardedLoading = false

    private var activeInterstitialCallback: IosInterstitialAdCallback?
    private var activeRewardedCallback: IosRewardedAdCallback?
    private var rewardEarnedInCurrentAd = false

    private var interstitialAdUnitID: String {
        resolveUnitID(
            plistKey: "MindRushInterstitialAdUnitID",
            fallbackTestID: testInterstitialAdUnitID
        )
    }

    private var rewardedAdUnitID: String {
        resolveUnitID(
            plistKey: "MindRushRewardedAdUnitID",
            fallbackTestID: testRewardedAdUnitID
        )
    }

    private func resolveUnitID(plistKey: String, fallbackTestID: String) -> String {
        if let raw = Bundle.main.object(forInfoDictionaryKey: plistKey) as? String {
            let trimmed = raw.trimmingCharacters(in: .whitespacesAndNewlines)
            if trimmed.hasPrefix("ca-app-pub-") && trimmed.contains("/") {
                return trimmed
            }
        }
        return fallbackTestID
    }

    private func syncReadyStates() {
        AdMobManager.shared.updateReadyStates(
            interstitialReady: interstitialAd != nil,
            rewardedReady: rewardedAd != nil
        )
    }

    func initializeAds() {
        DispatchQueue.main.async {
            if !self.isInitialized {
                self.isInitialized = true
                GADMobileAds.sharedInstance().start { _ in
                    self.preloadInterstitial()
                    self.preloadRewarded()
                }
            } else {
                self.preloadInterstitial()
                self.preloadRewarded()
            }
        }
    }

    func preloadInterstitial() {
        DispatchQueue.main.async {
            if self.interstitialAd != nil || self.isInterstitialLoading { return }
            self.isInterstitialLoading = true
            GADInterstitialAd.load(
                withAdUnitID: self.interstitialAdUnitID,
                request: GADRequest()
            ) { [weak self] ad, error in
                guard let self = self else { return }
                self.isInterstitialLoading = false
                if let error = error {
                    print("[MindRushAdMob iOS] Interstitial failed to load: \(error.localizedDescription)")
                    self.interstitialAd = nil
                } else {
                    self.interstitialAd = ad
                    self.interstitialAd?.fullScreenContentDelegate = self
                }
                self.syncReadyStates()
            }
        }
    }

    func preloadRewarded() {
        DispatchQueue.main.async {
            if self.rewardedAd != nil || self.isRewardedLoading { return }
            self.isRewardedLoading = true
            GADRewardedAd.load(
                withAdUnitID: self.rewardedAdUnitID,
                request: GADRequest()
            ) { [weak self] ad, error in
                guard let self = self else { return }
                self.isRewardedLoading = false
                if let error = error {
                    print("[MindRushAdMob iOS] Rewarded ad failed to load: \(error.localizedDescription)")
                    self.rewardedAd = nil
                } else {
                    self.rewardedAd = ad
                    self.rewardedAd?.fullScreenContentDelegate = self
                }
                self.syncReadyStates()
            }
        }
    }

    func showPreGameInterstitial(callback: IosInterstitialAdCallback) {
        DispatchQueue.main.async {
            guard let ad = self.interstitialAd, let presenter = self.topViewController() else {
                self.preloadInterstitial()
                callback.onProceed()
                return
            }
            self.interstitialAd = nil
            self.syncReadyStates()
            self.activeInterstitialCallback = callback
            ad.fullScreenContentDelegate = self
            ad.present(fromRootViewController: presenter)
        }
    }

    func showRewardedUnlockAd(callback: IosRewardedAdCallback) {
        DispatchQueue.main.async {
            guard let presenter = self.topViewController() else {
                callback.onAdUnavailable(message: "Unable to open ad right now. Please try again.")
                return
            }

            if let cachedAd = self.rewardedAd {
                self.rewardedAd = nil
                self.syncReadyStates()
                self.presentLoadedRewardedAd(ad: cachedAd, from: presenter, callback: callback)
                return
            }

            callback.onLoadingChanged(isLoading: true)
            GADRewardedAd.load(
                withAdUnitID: self.rewardedAdUnitID,
                request: GADRequest()
            ) { [weak self] ad, error in
                DispatchQueue.main.async {
                    callback.onLoadingChanged(isLoading: false)
                    guard let self = self else { return }
                    if let error = error {
                        print("[MindRushAdMob iOS] On-demand RewardedAd failed: \(error.localizedDescription)")
                        callback.onAdUnavailable(message: "Ad unavailable right now. Check your connection and try again.")
                        return
                    }
                    guard let loadedAd = ad, let currentPresenter = self.topViewController() else {
                        callback.onAdUnavailable(message: "Ad unavailable right now. Please try again.")
                        return
                    }
                    self.presentLoadedRewardedAd(ad: loadedAd, from: currentPresenter, callback: callback)
                }
            }
        }
    }

    private func presentLoadedRewardedAd(
        ad: GADRewardedAd,
        from presenter: UIViewController,
        callback: IosRewardedAdCallback
    ) {
        rewardEarnedInCurrentAd = false
        activeRewardedCallback = callback
        ad.fullScreenContentDelegate = self
        ad.present(fromRootViewController: presenter) { [weak self] in
            self?.rewardEarnedInCurrentAd = true
        }
    }

    // MARK: - GADFullScreenContentDelegate

    func adWillPresentFullScreenContent(_ ad: GADFullScreenPresentingAd) {
        AdMobManager.shared.pauseAudioForAd()
    }

    func ad(_ ad: GADFullScreenPresentingAd, didFailToPresentFullScreenContentWithError error: Error) {
        print("[MindRushAdMob iOS] Failed to present full-screen ad: \(error.localizedDescription)")
        AdMobManager.shared.resumeAudioAfterAd()

        if let cb = activeInterstitialCallback {
            activeInterstitialCallback = nil
            preloadInterstitial()
            cb.onProceed()
        }
        if let cb = activeRewardedCallback {
            activeRewardedCallback = nil
            rewardEarnedInCurrentAd = false
            preloadRewarded()
            cb.onAdUnavailable(message: "Couldn't show ad right now. Please try again.")
        }
    }

    func adDidDismissFullScreenContent(_ ad: GADFullScreenPresentingAd) {
        AdMobManager.shared.resumeAudioAfterAd()

        if let cb = activeInterstitialCallback {
            activeInterstitialCallback = nil
            preloadInterstitial()
            cb.onProceed()
        }
        if let cb = activeRewardedCallback {
            activeRewardedCallback = nil
            let earned = rewardEarnedInCurrentAd
            rewardEarnedInCurrentAd = false
            preloadRewarded()
            if earned {
                cb.onRewardEarned()
            } else {
                cb.onAdUnavailable(message: "Watch the full ad to unlock this game.")
            }
        }
    }

    private func topViewController() -> UIViewController? {
        let scenes = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .filter { $0.activationState == .foregroundActive }
        let root = scenes.first?.windows.first(where: { $0.isKeyWindow })?.rootViewController
            ?? scenes.first?.windows.first?.rootViewController
        return Self.findTopViewController(from: root)
    }

    private static func findTopViewController(from controller: UIViewController?) -> UIViewController? {
        if let nav = controller as? UINavigationController {
            return findTopViewController(from: nav.visibleViewController)
        }
        if let tab = controller as? UITabBarController, let selected = tab.selectedViewController {
            return findTopViewController(from: selected)
        }
        if let presented = controller?.presentedViewController {
            return findTopViewController(from: presented)
        }
        return controller
    }
}
