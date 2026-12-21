package com.kukurodev.mykukuroaquarium.model.task

import com.kukurodev.mykukuroaquarium.R

data class TaskTemplate(
    val type: DailyTaskType,
    val nameResId: Int,
    val baseTarget: Int
)

/** Every task in a group pays [rewardMinutes] minutes of the player's base fish income. */
data class TaskGroup(
    val rewardMinutes: Int,
    val templates: List<TaskTemplate>
)

object DailyTaskCatalog {
    // One task is picked from each group, so every day has a quick tap task,
    // a fish care task and a bigger goal. Every task here can always be done
    // (no "buy fish", which is impossible with a full tank).
    val groups = listOf(
        TaskGroup(
            rewardMinutes = 5,
            templates = listOf(
                TaskTemplate(
                    DailyTaskType.POP_BUBBLE,
                    R.string.daily_task_pop_bubble,
                    baseTarget = 8
                ),
                TaskTemplate(
                    DailyTaskType.COLLECT_COIN,
                    R.string.daily_task_collect_coin,
                    baseTarget = 15
                )
            )
        ),
        TaskGroup(
            rewardMinutes = 10,
            templates = listOf(
                TaskTemplate(
                    DailyTaskType.FEED_FISH,
                    R.string.daily_task_feed_fish,
                    baseTarget = 5
                ),
                TaskTemplate(
                    DailyTaskType.CLEAN_AQUARIUM,
                    R.string.daily_task_clean_aquarium,
                    baseTarget = 2
                )
            )
        ),
        TaskGroup(
            rewardMinutes = 15,
            templates = listOf(
                TaskTemplate(
                    DailyTaskType.BUY_FISH_FEED,
                    R.string.daily_task_buy_fish_feed,
                    baseTarget = 1
                ),
                // Only offered after the welcome gift unlocks the gold fish.
                TaskTemplate(
                    DailyTaskType.GOLD_FISH,
                    R.string.daily_task_gold_fish,
                    baseTarget = 2
                )
            )
        )
    )

    val activeTypes: Set<DailyTaskType> =
        groups.flatMap { group -> group.templates.map { it.type } }.toSet()
}
