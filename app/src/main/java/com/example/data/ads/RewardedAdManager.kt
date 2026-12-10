package com.example.data.ads

import android.app.Activity
import android.os.Bundle
import android.util.Log
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

sealed interface RewardedAdStatus {
    data object Idle : RewardedAdStatus
    data object Loading : RewardedAdStatus
    data object Showing : RewardedAdStatus
    data class RewardEarned(val coins: Int, val txNonce: String) : RewardedAdStatus
    data class Unavailable(val message: String) : RewardedAdStatus
    data class DismissedWithoutReward(val message: String) : RewardedAdStatus
}

/**
 * Strictly user-controlled Google AdMob Rewarded Ad controller.
 * NEVER loads or presents ads automatically on app launch, navigation, lessons, or quizzes.
 * Only executes when the user explicitly taps "Watch Ad & Earn 10 Sakura Coins" in Reward Center.
 */
class RewardedAdManager {
    companion object {
        private const val TAG = "RewardedAdManager"
        // Google's official test Rewarded Ad Unit ID (replace with production Ad Unit ID before release)
        const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
        const val REWARD_COINS_AMOUNT = 10
    }

    private var sdkInitialized = false

    fun applySafetyConfiguration(childDirected: Boolean) {
        val builder = RequestConfiguration.Builder()
            .setMaxAdContentRating(
                if (childDirected) RequestConfiguration.MAX_AD_CONTENT_RATING_G
                else RequestConfiguration.MAX_AD_CONTENT_RATING_PG
            )
        if (childDirected) {
            builder.setTagForChildDirectedTreatment(
                RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE
            )
        } else {
            builder.setTagForChildDirectedTreatment(
                RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_UNSPECIFIED
            )
        }
        MobileAds.setRequestConfiguration(builder.build())
    }

    /**
     * Explicit user-triggered Rewarded Ad flow.
     * Rules:
     * 1. Never deducts coins when opening or failing an ad.
     * 2. Never rewards incomplete, failed, or offline attempts.
     * 3. Uses AtomicBoolean to guarantee a single verified reward callback per ad session.
     */
    fun watchRewardedAdExplicitly(
        activity: Activity?,
        isOnline: Boolean,
        childDirected: Boolean,
        onStatusChanged: (RewardedAdStatus) -> Unit,
        onVerifiedRewardEarned: (rewardNonce: String) -> Unit
    ) {
        if (!isOnline) {
            onStatusChanged(
                RewardedAdStatus.Unavailable(
                    "Internet connection is required to load a Rewarded Ad. Your coins were not affected."
                )
            )
            return
        }
        if (activity == null || activity.isFinishing) {
            onStatusChanged(
                RewardedAdStatus.Unavailable(
                    "Unable to open ad right now. Please try again from the Reward Center."
                )
            )
            return
        }

        onStatusChanged(RewardedAdStatus.Loading)

        try {
            applySafetyConfiguration(childDirected)
            if (!sdkInitialized) {
                MobileAds.initialize(activity.applicationContext)
                sdkInitialized = true
            }

            val requestBuilder = AdRequest.Builder()
            if (childDirected) {
                // Enforce non-personalized ads for child-directed users
                val extras = Bundle().apply { putString("npa", "1") }
                requestBuilder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
            }

            RewardedAd.load(
                activity,
                TEST_REWARDED_AD_UNIT_ID,
                requestBuilder.build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        Log.w(TAG, "Rewarded ad unavailable: ${loadAdError.message}")
                        onStatusChanged(
                            RewardedAdStatus.Unavailable(
                                "No rewarded advertisement is currently available (${loadAdError.message}). Please try again later."
                            )
                        )
                    }

                    override fun onAdLoaded(rewardedAd: RewardedAd) {
                        val rewardCredited = AtomicBoolean(false)
                        val sessionNonce = UUID.randomUUID().toString().replace("-", "").take(16)

                        rewardedAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                            override fun onAdShowedFullScreenContent() {
                                onStatusChanged(RewardedAdStatus.Showing)
                            }

                            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                                Log.w(TAG, "Failed to show rewarded ad: ${adError.message}")
                                onStatusChanged(
                                    RewardedAdStatus.Unavailable(
                                        "Advertisement could not be displayed (${adError.message}). No coins were deducted."
                                    )
                                )
                            }

                            override fun onAdDismissedFullScreenContent() {
                                if (!rewardCredited.get()) {
                                    onStatusChanged(
                                        RewardedAdStatus.DismissedWithoutReward(
                                            "Ad was closed before completion. Watch the full ad to earn 10 Sakura Coins."
                                        )
                                    )
                                }
                            }
                        }

                        rewardedAd.show(activity) { _ ->
                            // Guard strictly against duplicate reward callbacks
                            if (rewardCredited.compareAndSet(false, true)) {
                                onStatusChanged(
                                    RewardedAdStatus.RewardEarned(
                                        coins = REWARD_COINS_AMOUNT,
                                        txNonce = sessionNonce
                                    )
                                )
                                onVerifiedRewardEarned(sessionNonce)
                            }
                        }
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected AdMob error", e)
            onStatusChanged(
                RewardedAdStatus.Unavailable(
                    "Rewarded ads are currently unavailable on this device (${e.localizedMessage ?: "SDK error"})."
                )
            )
        }
    }
}
