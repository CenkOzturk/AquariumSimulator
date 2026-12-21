package com.kukurodev.mykukuroaquarium

import com.kukurodev.mykukuroaquarium.data.Constants.OFFLINE_EARNINGS_MAX_MS
import com.kukurodev.mykukuroaquarium.managers.offlineEarnings
import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineEarningsTest {
    private val now = 1_000_000_000_000L
    private val minute = 60_000L

    @Test
    fun paysWholeCyclesForTimeAway() {
        // 10 min = 10 payouts (one per minute), 3 coins each
        assertEquals(30, offlineEarnings(incomePerCycle = 3, lastIncomeTime = now - 10 * minute, now = now))
    }

    @Test
    fun capsAtMaxTime() {
        // A day away pays like OFFLINE_EARNINGS_MAX_MS: one payout per minute
        val maxPayouts = (OFFLINE_EARNINGS_MAX_MS / minute).toInt()
        assertEquals(maxPayouts * 3, offlineEarnings(3, now - 24 * 60 * minute, now))
    }

    @Test
    fun paysNothingForShortBreaks() {
        assertEquals(0, offlineEarnings(3, now - 30_000L, now))
    }

    @Test
    fun paysNothingWithoutHistoryIncomeOrWhenClockWentBack() {
        assertEquals(0, offlineEarnings(3, lastIncomeTime = 0L, now = now))
        assertEquals(0, offlineEarnings(0, now - 10 * minute, now))
        assertEquals(0, offlineEarnings(3, now + 10 * minute, now))
    }
}
