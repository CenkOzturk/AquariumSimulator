package com.kukurodev.mykukuroaquarium.managers

import com.kukurodev.mykukuroaquarium.model.task.DailyTaskType
import com.kukurodev.mykukuroaquarium.model.alert.GameAlertType
import com.kukurodev.mykukuroaquarium.R
import com.kukurodev.mykukuroaquarium.model.extras.DirtLevel
import com.kukurodev.mykukuroaquarium.model.item.CleanerCatalog
import com.kukurodev.mykukuroaquarium.utils.Utils

object CleanerManager {
    fun buyCleaner(id: Int, price: Int) {
        val cleaner = CleanerCatalog.getCleaner(id) ?: return
        if (!CoinManager.trySpendCoins(price)) return
        AnalyticsManager.cleanerBought(price, id)
        GameManager.update {
            it.copy(
                cleanerCount = it.cleanerCount + cleaner.cleanerCount
            )
        }
    }

    fun cleanDirt() {
        if (GameManager.state.cleanerCount == 0) {
            Utils.showToast(R.string.no_cleaner_error, type = GameAlertType.CLEANER)
            return
        }

        val currentLevel = DirtLevel.fromValue(
            GameManager.state.dirtParticleCount
        )

        if (currentLevel == DirtLevel.CLEAN)
            DirtManager.clear()

        val newLevel = currentLevel.previous()

        GameManager.update {
            it.copy(
                cleanerCount = it.cleanerCount - 1,
                dirtParticleCount = newLevel.minValue
            )
        }

        DirtManager.updateParticles()
        DailyTaskManager.addProgress(DailyTaskType.CLEAN_AQUARIUM)
    }

    fun updateCleaner(value: Int) {
        GameManager.update {
            it.copy(
                cleanerCount = it.cleanerCount + value,
                dirtParticleCount = 0
            )
        }
    }
}