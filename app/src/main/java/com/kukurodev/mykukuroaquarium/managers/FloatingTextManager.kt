package com.kukurodev.mykukuroaquarium.managers

import androidx.compose.runtime.mutableStateListOf
import com.kukurodev.mykukuroaquarium.model.extras.FloatingTextModel

object FloatingTextManager {
    val texts = mutableStateListOf<FloatingTextModel>()

    // A counter, not the clock: two texts in the same millisecond would share an id.
    private var nextId = 0L

    fun spawn(amount: Int, x: Float, y: Float) {
        texts.add(
            FloatingTextModel(
                id = nextId++,
                amount = amount,
                x = x,
                y = y
            )
        )
    }

    /** Called when a text's animation ends, so the list does not grow for the whole session. */
    fun remove(id: Long) {
        texts.removeAll { it.id == id }
    }
}
