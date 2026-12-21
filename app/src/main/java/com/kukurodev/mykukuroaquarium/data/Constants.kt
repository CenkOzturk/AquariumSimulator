package com.kukurodev.mykukuroaquarium.data

object Constants {
    const val FISH_SIZE = 60f
    const val BASE_COIN_EXPIRE_TIME = 5 * 1000L
    const val BUBBLE_VALUE = 5
    const val BUBBLE_SPAWN_TIME = 20 * 1000L
    const val FEED_DURATION = 60 * 1000L
    const val INCOME_CYCLE_SECONDS = 15 * 1000L
    const val WELCOME_GIFT_DAYS = 7
    const val GOLD_FISH_SPAWN_INTERVAL = 3 * 60 * 1000L
    const val GOLD_FISH_REWARD = 200
    const val DAY_3_WARNING_MS = 3 * 24 * 60 * 60 * 1000L
    const val DAY_4_WARNING_MS = 4 * 24 * 60 * 60 * 1000L
    const val DEATH_GRACE_PERIOD_MS = 97 * 60 * 60 * 1000L
    const val OFFLINE_EARNINGS_MAX_MS = 4 * 60 * 60 * 1000L
    const val OFFLINE_EARNINGS_MIN_MS = 60 * 1000L
    // Offline pays once a minute (online pays every INCOME_CYCLE_SECONDS = 15 s).
    const val OFFLINE_INCOME_CYCLE_MS = 60 * 1000L
    const val OFFLINE_AD_MULTIPLIER = 2
    // Ask for a rating only after this many daily gifts were claimed.
    const val RATING_MIN_GIFT_DAY = 3
}