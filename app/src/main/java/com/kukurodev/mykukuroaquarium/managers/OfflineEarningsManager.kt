package com.kukurodev.mykukuroaquarium.managers

import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.kukurodev.mykukuroaquarium.data.Constants.OFFLINE_AD_MULTIPLIER
import com.kukurodev.mykukuroaquarium.data.Constants.OFFLINE_EARNINGS_MAX_MS

private const val OFFLINE_EARNINGS_MIN_MS = 60 * 1000L
// Offline pays once a minute (online pays every 15 s, INCOME_CYCLE_MS in CoinLoop).
private const val OFFLINE_INCOME_CYCLE_MS = 60 * 1000L

/** Coins earned while away: one income payout per whole minute since the last payout, capped at OFFLINE_EARNINGS_MAX_MS. */
fun offlineEarnings(incomePerCycle: Int, lastIncomeTime: Long, now: Long): Int {
    if (lastIncomeTime <= 0L || incomePerCycle <= 0) return 0
    val elapsed = (now - lastIncomeTime).coerceIn(0L, OFFLINE_EARNINGS_MAX_MS)
    if (elapsed < OFFLINE_EARNINGS_MIN_MS) return 0
    return (elapsed / OFFLINE_INCOME_CYCLE_MS).toInt() * incomePerCycle
}

object OfflineEarningsManager {
    // The reward is credited on return, so it is never lost if the popup is skipped.
    // The popup only shows it and offers the ad that doubles it.
    var pendingReward by mutableIntStateOf(0)
        private set

    var doubled by mutableStateOf(false)
        private set

    fun creditOnReturn(incomePerCycle: Int, now: Long = System.currentTimeMillis()) {
        val reward = offlineEarnings(incomePerCycle, GameManager.state.lastIncomeTime, now)
        if (reward <= 0) return

        CoinManager.addCoins(reward, countsForTask = false) { it.copy(lastIncomeTime = now) }
        pendingReward = reward
        doubled = false
        AnalyticsManager.offlineEarningsShown(reward)
    }

    fun doubleWithAd(activity: Activity) {
        if (doubled || pendingReward <= 0) return
        AdManager.showRewarded(
            activity = activity,
            onRewarded = {
                // The base reward is already credited; add only the extra part.
                val total = pendingReward * OFFLINE_AD_MULTIPLIER
                CoinManager.addCoins(total - pendingReward, countsForTask = false)
                AnalyticsManager.offlineEarningsDoubled(total - pendingReward)
                pendingReward = total
                doubled = true
            }
        )
    }

    fun dismiss() {
        pendingReward = 0
        doubled = false
    }
}
