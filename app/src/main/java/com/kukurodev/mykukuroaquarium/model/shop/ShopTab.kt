package com.kukurodev.mykukuroaquarium.model.shop

import com.kukurodev.mykukuroaquarium.managers.GameManager
import com.kukurodev.mykukuroaquarium.model.aquarium.AquariumType
import com.kukurodev.mykukuroaquarium.model.aquarium.toShopItem
import com.kukurodev.mykukuroaquarium.model.fish.FishCatalog
import com.kukurodev.mykukuroaquarium.model.fish.toShopItem
import com.kukurodev.mykukuroaquarium.model.item.CleanerCatalog
import com.kukurodev.mykukuroaquarium.model.item.FishFoodItemCatalog
import com.kukurodev.mykukuroaquarium.model.item.ItemCatalog
import com.kukurodev.mykukuroaquarium.model.item.toShopItem

enum class ShopTab {
    FISH,
    AQUARIUM,
    ITEMS
}

fun ShopTab.items(): List<ShopItem> {
    return when (this) {
        ShopTab.AQUARIUM ->
            buildList {
                addAll(
                    AquariumType.entries
                        .filter {
                            it.ordinal > AquariumType.valueOf(GameManager.state.aquariumType).ordinal
                        }
                        .map { it.toShopItem() }
                )
                addAll(FishFoodItemCatalog.getAllFishFeed().map { it.toShopItem() })
                addAll(CleanerCatalog.getAllCleaners().map { it.toShopItem() })
            }

        ShopTab.FISH -> {
            FishCatalog.getAllFishes()
                .filter { it.id !in GameManager.state.ownedFishIds }
                .map { it.toShopItem() }
        }

        ShopTab.ITEMS ->
            ItemCatalog.getAllItems()
                .filter { it.id !in GameManager.state.ownedItemIds }
                .map { it.toShopItem() }
    }
}
