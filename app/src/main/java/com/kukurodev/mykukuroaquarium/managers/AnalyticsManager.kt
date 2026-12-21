package com.kukurodev.mykukuroaquarium.managers

import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.Firebase
import com.kukurodev.mykukuroaquarium.model.GameProgress
import com.kukurodev.mykukuroaquarium.model.PlayerTier
import com.kukurodev.mykukuroaquarium.model.aquarium.AquariumType
import com.kukurodev.mykukuroaquarium.model.calculateTier
import com.kukurodev.mykukuroaquarium.model.shop.ShopTab
import com.kukurodev.mykukuroaquarium.model.tutorial.TutorialStep
import com.kukurodev.mykukuroaquarium.model.upgrade.UpgradeType

/**
 * Player journey events, in the order a player meets them:
 * tutorial -> first purchases -> daily rewards -> tier ups -> coming back (offline earnings) -> losing a fish.
 * Standard Firebase names are used where one exists, so they show up in the built-in reports.
 */
object AnalyticsManager {
    private const val TAG = "AnalyticsManager"
    private const val COINS = "coins"

    // Tutorial
    fun tutorialBegin() = log(FirebaseAnalytics.Event.TUTORIAL_BEGIN)

    fun tutorialStep(step: TutorialStep) = log("tutorial_step", "step" to step.name)

    fun tutorialComplete() = log(FirebaseAnalytics.Event.TUTORIAL_COMPLETE)

    fun tutorialSkip(step: TutorialStep) = log("tutorial_skip", "step" to step.name)

    // Economy
    // Each purchase kind has its own function; the item name Firebase wants is built here, not by the caller.
    fun itemBought(price: Int, shopTab: ShopTab, itemId: Int) =
        spendCoins(price, "${shopTab.name.lowercase()}_$itemId")

    fun cleanerBought(price: Int, cleanerId: Int) = spendCoins(price, "cleaner_$cleanerId")

    fun aquariumBought(price: Int, type: AquariumType) =
        spendCoins(price, "aquarium_${type.name.lowercase()}")

    fun upgradeBought(price: Int, type: UpgradeType, level: Int) =
        spendCoins(price, "upgrade_${type.name.lowercase()}_$level")

    private fun spendCoins(amount: Int, itemName: String) = log(
        FirebaseAnalytics.Event.SPEND_VIRTUAL_CURRENCY,
        FirebaseAnalytics.Param.VIRTUAL_CURRENCY_NAME to COINS,
        FirebaseAnalytics.Param.VALUE to amount.toLong(),
        FirebaseAnalytics.Param.ITEM_NAME to itemName
    )

    /** Only rewards (gifts, tasks, gold fish, offline); the 15 s income would flood the reports. */
    fun earnCoins(amount: Int, source: String) = log(
        FirebaseAnalytics.Event.EARN_VIRTUAL_CURRENCY,
        FirebaseAnalytics.Param.VIRTUAL_CURRENCY_NAME to COINS,
        FirebaseAnalytics.Param.VALUE to amount.toLong(),
        "source" to source
    )

    // Retention
    fun dailyTaskClaimed(reward: Int) {
        log("daily_task_claimed", FirebaseAnalytics.Param.VALUE to reward.toLong())
        earnCoins(reward, "daily_task")
    }

    fun welcomeGiftClaimed(day: Int, coins: Int, food: Int) {
        log("welcome_gift_claimed", "day" to day.toLong(), "food" to food.toLong())
        if (coins > 0) earnCoins(coins, "welcome_gift")
    }

    fun offlineEarningsShown(coins: Int) {
        log("offline_earnings", FirebaseAnalytics.Param.VALUE to coins.toLong())
        earnCoins(coins, "offline")
    }

    fun offlineEarningsDoubled(extraCoins: Int) {
        log("offline_earnings_doubled", FirebaseAnalytics.Param.VALUE to extraCoins.toLong())
        earnCoins(extraCoins, "offline_ad")
    }

    fun goldFishCaught(coins: Int) = earnCoins(coins, "gold_fish")

    fun fishDied(count: Int) = log("fish_died", "count" to count.toLong())

    fun ratingRequested() = log("rating_requested")

    fun languageChanged(language: String, fromOffer: Boolean) =
        log("language_changed", "language" to language, "from_offer" to fromOffer.toString())

    // Progress: Bronze / Silver / Gold
    /** Logs level_up if the tier is now higher than [tierBefore] (read it before a purchase). */
    fun logTierUp(tierBefore: PlayerTier) {
        val tier = GameProgress().calculateTier()
        if (tier.ordinal > tierBefore.ordinal) {
            log(
                FirebaseAnalytics.Event.LEVEL_UP,
                FirebaseAnalytics.Param.LEVEL to tier.ordinal.toLong(),
                FirebaseAnalytics.Param.CHARACTER to tier.name
            )
        }
    }

    private fun log(event: String, vararg params: Pair<String, Any>) {
        val bundle = Bundle()
        params.forEach { (key, value) ->
            when (value) {
                is Long -> bundle.putLong(key, value)
                else -> bundle.putString(key, value.toString())
            }
        }
        try {
            Firebase.analytics.logEvent(event, bundle)
        } catch (e: Exception) {
            // Analytics must never break the game.
            Log.w(TAG, "Could not log $event", e)
        }
    }
}
