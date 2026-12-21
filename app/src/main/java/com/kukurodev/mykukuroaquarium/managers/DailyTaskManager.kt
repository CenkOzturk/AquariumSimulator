package com.kukurodev.mykukuroaquarium.managers

import com.kukurodev.mykukuroaquarium.R
import com.kukurodev.mykukuroaquarium.model.PlayerTier
import com.kukurodev.mykukuroaquarium.model.alert.GameAlertType
import com.kukurodev.mykukuroaquarium.model.task.DailyTaskCatalog
import com.kukurodev.mykukuroaquarium.model.task.DailyTaskModel
import com.kukurodev.mykukuroaquarium.model.task.DailyTaskType
import com.kukurodev.mykukuroaquarium.model.task.TaskModel
import com.kukurodev.mykukuroaquarium.utils.Utils
import kotlin.math.ceil

// A brand-new player earns almost nothing yet; rewards still start from this income.
private const val MIN_INCOME_PER_MINUTE = 4

object DailyTaskManager {
    fun refreshIfNeeded(playerTier: PlayerTier) {
        val current = GameManager.state.dailyTask

        // Also replaces a saved day that has a task no longer in the pool (e.g. the old "buy fish").
        if (current == null ||
            Utils.isExpired(current.resetAt) ||
            current.tasks.any { it.type !in DailyTaskCatalog.activeTypes }
        ) {
            createDailyTask(playerTier)
        }
    }

    fun addProgress(
        type: DailyTaskType,
        amount: Int = 1
    ) {
        val dailyTask = GameManager.state.dailyTask ?: return

        if (dailyTask.claimed) return

        GameManager.update {
            it.copy(
                dailyTask = dailyTask.copy(
                    tasks = dailyTask.tasks.map { task ->
                        if (task.type != type) {
                            task
                        } else {
                            task.copy(
                                progress = (task.progress + amount)
                                    .coerceAtMost(task.target)
                            )
                        }
                    }
                )
            )
        }
    }

    fun claimReward() {
        val dailyTask = GameManager.state.dailyTask ?: return

        if (dailyTask.claimed) return
        if (!dailyTask.isCompleted) return

        CoinManager.addCoins(dailyTask.totalReward)
        AnalyticsManager.dailyTaskClaimed(dailyTask.totalReward)

        GameManager.update {
            it.copy(
                dailyTask = dailyTask.copy(
                    claimed = true
                )
            )
        }

        Utils.showToast(
            R.string.daily_task_reward_claimed,
            type = GameAlertType.SUCCESS
        )
    }

    private fun createDailyTask(playerTier: PlayerTier) {
        // Rewards follow what the player earns, so they matter at every stage of the game.
        val incomePerMinute = CoinLoop.baseIncomePerMinute().coerceAtLeast(MIN_INCOME_PER_MINUTE)

        val tasks = DailyTaskCatalog.groups.mapIndexed { index, group ->
            val template = group.templates
                .filter { it.type != DailyTaskType.GOLD_FISH || GameManager.state.goldFishUnlocked }
                .random()

            TaskModel(
                id = index,
                nameResId = template.nameResId,
                type = template.type,
                target = ceil(template.baseTarget * targetMultiplier(playerTier)).toInt(),
                reward = incomePerMinute * group.rewardMinutes
            )
        }

        GameManager.update {
            it.copy(
                dailyTask = DailyTaskModel(
                    tasks = tasks,
                    claimed = false,
                    resetAt = Utils.tomorrowAtMidnight()
                )
            )
        }
    }

    // Targets grow a little with the tier; rewards already grow with income.
    private fun targetMultiplier(playerTier: PlayerTier): Float {
        return when (playerTier) {
            PlayerTier.FREE -> 1f
            PlayerTier.BRONZE -> 1.25f
            PlayerTier.SILVER -> 1.5f
            PlayerTier.GOLD -> 2f
        }
    }
}
