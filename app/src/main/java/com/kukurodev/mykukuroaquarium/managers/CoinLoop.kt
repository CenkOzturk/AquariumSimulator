package com.kukurodev.mykukuroaquarium.managers

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.kukurodev.mykukuroaquarium.data.Constants.INCOME_CYCLE_SECONDS
import com.kukurodev.mykukuroaquarium.model.extras.DirtLevel
import com.kukurodev.mykukuroaquarium.model.fish.coinMultiplier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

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

                    delay(INCOME_CYCLE_SECONDS)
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

    fun stop() {
        job?.cancel()
        job = null
    }
}