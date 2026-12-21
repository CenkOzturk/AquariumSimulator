package com.kukurodev.mykukuroaquarium.managers

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.kukurodev.mykukuroaquarium.model.extras.DirtLevel
import com.kukurodev.mykukuroaquarium.model.fish.coinMultiplier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val INCOME_CYCLE_MS = 15 * 1000L

object CoinLoop {
    private var job: Job? = null

    fun start(
        lifecycleOwner: LifecycleOwner
    ) {
        job?.cancel()
        job = lifecycleOwner.lifecycleScope.launch {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                // Runs on every return (cold start or back from background).
                OfflineEarningsManager.creditOnReturn(incomePerCycle(withFeedBonus = false))

                while (isActive) {
                    val totalIncome = incomePerCycle(withFeedBonus = true)

                    CoinManager.addCoins(totalIncome) {
                        it.copy(lastIncomeTime = System.currentTimeMillis())
                    }

                    delay(INCOME_CYCLE_MS)
                }
            }
        }
    }

    // Feeding bonus is only for live play; offline earnings use the base income.
    private fun incomePerCycle(withFeedBonus: Boolean): Int {
        val dirtMultiplier = DirtLevel.fromValue(GameManager.state.dirtParticleCount).incomeMultiplier
        return FishManager.fishes.sumOf { fish ->
            val feedBonus = if (withFeedBonus) fish.coinMultiplier() else 1
            (fish.income * feedBonus * dirtMultiplier).toInt()
        }
    }

    /** Base fish income per minute (no feed bonus, no dirt), used to size daily task rewards. */
    fun baseIncomePerMinute(): Int {
        return FishManager.fishes.sumOf { it.income } * (60_000L / INCOME_CYCLE_MS).toInt()
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}