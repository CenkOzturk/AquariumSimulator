package com.kukurodev.mykukuroaquarium.managers

import androidx.compose.runtime.mutableStateListOf
import com.kukurodev.mykukuroaquarium.model.upgrade.UpgradeCategoryTab
import com.kukurodev.mykukuroaquarium.model.upgrade.UpgradeCatalog
import com.kukurodev.mykukuroaquarium.model.upgrade.UpgradeModel
import com.kukurodev.mykukuroaquarium.model.upgrade.UpgradeState
import com.kukurodev.mykukuroaquarium.model.upgrade.UpgradeType
import com.kukurodev.mykukuroaquarium.model.upgrade.getLevel
import com.kukurodev.mykukuroaquarium.model.upgrade.toUpgradeStateModel

object UpgradeManager {
    val upgrades = mutableStateListOf<UpgradeModel>()

    fun initializeUpgrades() {
        upgrades.clear()
        upgrades.addAll(UpgradeCatalog.getAllUpgrades())

        if (GameManager.state.ownedUpgrades.list.isNotEmpty()) {
            for (item in GameManager.state.ownedUpgrades.list) {
                upgrades.find { it.id == item.id }?.currentLevel = item.currentLevel
            }
        }
    }

    fun buyUpgrade(upgradeModel: UpgradeModel) {
        // No next level means the upgrade is already at max.
        val next = upgradeModel.levelList.find { it.level == upgradeModel.currentLevel + 1 } ?: return
        if (!CoinManager.trySpendCoins(next.cost)) return
        AnalyticsManager.upgradeBought(next.cost, upgradeModel.type, next.level)

        updateUpgrades(upgrades.map {
            if (it.id == upgradeModel.id) it.copy(currentLevel = next.level) else it
        })
    }

    fun getUpgradeValue(type: UpgradeType): Int {
        val upgrade = upgrades.firstOrNull { it.type == type } ?: return 1
        if (upgrade.currentLevel <= 0) {
            return 0
        }
        return upgrade.getLevel(upgrade.currentLevel).value
    }

    fun getUpgrades(
        type: UpgradeType
    ): List<UpgradeModel> {
        return upgrades.filter {
            it.type == type
        }
    }

    fun getUpgrades(
        category: UpgradeCategoryTab
    ): List<UpgradeModel> {
        return upgrades.filter {
            it.category == category
        }
    }

    private fun updateUpgrades(updatedUpgrades: List<UpgradeModel>) {
        upgrades.clear()
        upgrades.addAll(updatedUpgrades)

        GameManager.update { state ->
            state.copy(
                ownedUpgrades = UpgradeState(
                    list = upgrades.map {
                        it.toUpgradeStateModel()
                    }
                )
            )
        }
    }
}