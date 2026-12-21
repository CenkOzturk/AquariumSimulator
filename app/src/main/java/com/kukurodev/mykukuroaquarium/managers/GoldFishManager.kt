package com.kukurodev.mykukuroaquarium.managers

import com.kukurodev.mykukuroaquarium.model.task.DailyTaskType
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.random.Random

private const val GOLD_FISH_SPAWN_INTERVAL = 3 * 60 * 1000L
private const val GOLD_FISH_REWARD = 200

object GoldFishManager {
    var visible by mutableStateOf(false)
        private set

    var x by mutableFloatStateOf(0f)
        private set

    var y by mutableFloatStateOf(0f)
        private set

    fun update(screenWidth: Float, screenHeight: Float) {
        if (!GameManager.state.goldFishUnlocked) {
            visible = false
            return
        }

        if (visible) {
            return
        }

        val now = System.currentTimeMillis()
        val elapsed = now - GameManager.state.lastGoldFishTime
        if (elapsed >= GOLD_FISH_SPAWN_INTERVAL) {
            spawn(
                screenWidth,
                screenHeight
            )
        }
    }

    private fun spawn(screenWidth: Float, screenHeight: Float) {
        visible = true
        x = -180f
        y = Random.nextFloat() * (screenHeight * 0.65f) + screenHeight * 0.15f

        // ÖNEMLİ:
        // Balık çıktığı anda zamanı kaydediyoruz.
        GameManager.update {
            it.copy(
                lastGoldFishTime = System.currentTimeMillis()
            )
        }
    }

    fun move(screenWidth: Float, frameScale: Float) {
        if (!visible) return
        x += 1.2f * frameScale
        if (x > screenWidth + 180f) {
            visible = false
        }
    }

    fun collect() {
        if (!visible) return
        CoinManager.addCoins(GOLD_FISH_REWARD)
        AnalyticsManager.goldFishCaught(GOLD_FISH_REWARD)
        DailyTaskManager.addProgress(DailyTaskType.GOLD_FISH)
        visible = false
    }
}