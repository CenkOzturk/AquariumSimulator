package com.kukurodev.mykukuroaquarium.managers

import com.kukurodev.mykukuroaquarium.model.alert.GameAlertType
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kukurodev.mykukuroaquarium.R
import com.kukurodev.mykukuroaquarium.model.CoinModel
import com.kukurodev.mykukuroaquarium.model.GameState
import com.kukurodev.mykukuroaquarium.model.item.CleanerCatalog.getCleaner
import com.kukurodev.mykukuroaquarium.model.item.CleanerCatalog.isCleaner
import com.kukurodev.mykukuroaquarium.model.item.FishFoodItemCatalog.getFoodCountByIds
import com.kukurodev.mykukuroaquarium.model.item.FishFoodItemCatalog.isFood
import com.kukurodev.mykukuroaquarium.model.shop.ShopTab
import com.kukurodev.mykukuroaquarium.model.task.DailyTaskType
import com.kukurodev.mykukuroaquarium.utils.Utils

object CoinManager {
    private val _coins = mutableStateListOf<CoinModel>()
    val coins: List<CoinModel>
        get() = _coins

    private var nextCoinId = 0L
    fun purchaseItem(
        shopTab: ShopTab,
        price: Int,
        shopItemId: Int,
        onFail: () -> Unit = {},
        onSuccess: () -> Unit = {}
    ) {
        if (trySpendCoins(price)) {
            AnalyticsManager.itemBought(price, shopTab, shopItemId)
            onSuccess()
        } else {
            onFail()
            return
        }

        when (shopTab) {
            ShopTab.ITEMS -> controlAndUpdate(shopItemId)
            ShopTab.FISH -> FishManager.updateFish(shopItemId)
            ShopTab.AQUARIUM -> {}
        }
    }

    fun controlAndUpdate(itemId: Int) {
        if (isFood(itemId)) {
            FishFoodManager.updateFood(getFoodCountByIds(itemId))
        } else if (isCleaner(itemId)) {
            CleanerManager.updateCleaner((getCleaner(itemId) ?: return).cleanerCount)
        } else {
            ItemManager.updateItems(itemId)
        }
    }

    /** Spends [amount] if the player has it; otherwise shows "not enough coins" and returns false. */
    fun trySpendCoins(amount: Int): Boolean {
        return if (GameManager.state.coins < amount) {
            Utils.showToast(R.string.shop_no_coin_error, type = GameAlertType.CURRENCY)
            false
        }
        else {
            spendCoins(amount)
            true
        }
    }

    private fun spendCoins(amount: Int) {
        GameManager.update { it.copy(coins = it.coins - amount) }
    }

    /** [also] changes other fields in the same update, so the game is saved only once. */
    fun addCoins(
        amount: Int,
        countsForTask: Boolean = true,
        also: (GameState) -> GameState = { it }
    ) {
        GameManager.update { also(it.copy(coins = it.coins + amount)) }
        if (countsForTask) DailyTaskManager.addProgress(DailyTaskType.COLLECT_COIN, amount)
    }

    fun spawnCoin(x: Float, y: Float, direction: Int = 1, count: Int, amount: Int = 1) {
        val coinAmounts = mutableListOf<Int>()
        var remainingIncome = count

        while (remainingIncome > 0) {
            val coinAmount = minOf(
                amount,
                remainingIncome
            )
            coinAmounts.add(coinAmount)
            remainingIncome -= coinAmount
        }

        coinAmounts.forEachIndexed { index, coinAmount ->
            val spawnX = getSpawnX(fishX = x, direction = direction, index = index, count = coinAmounts.size)

            _coins += CoinModel(
                id = nextCoinId++,
                x = spawnX,
                startY = y,
                targetY = AquariumManager.currentAquariumBottom(),
                amount = coinAmount
            )
        }
    }

    fun removeCoin(id: Long) {
        _coins.removeAll {
            it.id == id
        }
    }

    private fun getSpawnX(fishX: Float, direction: Int, index: Int, count: Int): Float {
        if (count <= 1) return fishX

        val maxOffset = 48f
        val offset = maxOffset * index / (count - 1)

        return if (direction > 0) { fishX + offset } else { fishX - offset }
    }

    fun getCoinSize(amount: Int): Dp {
        return when {
            amount <= 1 -> 64.dp
            amount <= 5 -> 80.dp
            amount <= 20 -> 100.dp
            amount <= 100 -> 128.dp
            amount <= 200 -> 156.dp
            else -> 104.dp
        }
    }
}