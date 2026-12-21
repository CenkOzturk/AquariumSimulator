package com.kukurodev.mykukuroaquarium.model.upgrade

data class UpgradeModel(
    val id: Int,
    val category: UpgradeCategoryTab,
    val type: UpgradeType,
    val nameResId: Int,
    val upgradeResId: Int,
    val descriptionResId: Int,
    val iconResId: Int,
    var currentLevel: Int,
    val levelList: List<UpgradeLevelModel>
)

// A level past the list (e.g. a save from a version with more levels) reads as the top level.
fun UpgradeModel.getLevel(level: Int): UpgradeLevelModel {
    return levelList.find { it.level == level } ?: levelList.last()
}

fun UpgradeModel.toUpgradeStateModel(): UpgradeStateModel {
    return UpgradeStateModel(
        this.id,
        this.currentLevel
    )
}