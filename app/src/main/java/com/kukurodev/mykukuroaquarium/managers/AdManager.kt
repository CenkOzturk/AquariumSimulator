package com.kukurodev.mykukuroaquarium.managers

import android.app.Activity
import com.kukurodev.mykukuroaquarium.BuildConfig

/**
 * Single entry point for rewarded ads.
 * shortcut: no ad SDK yet. Debug builds grant the reward at once so the flow can be tested;
 * release builds report no ad, so the "watch ad" button stays hidden. Plug the SDK
 * (e.g. AdMob RewardedAd) into [isRewardedAvailable] and [showRewarded] when it is added.
 */
object AdManager {
    val isRewardedAvailable: Boolean
        get() = BuildConfig.DEBUG

    fun showRewarded(
        activity: Activity,
        onRewarded: () -> Unit,
        onFailed: () -> Unit = {}
    ) {
        if (BuildConfig.DEBUG) onRewarded() else onFailed()
    }
}
