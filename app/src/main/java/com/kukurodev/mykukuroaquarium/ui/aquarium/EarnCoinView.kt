package com.kukurodev.mykukuroaquarium.ui.aquarium

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kukurodev.mykukuroaquarium.R
import com.kukurodev.mykukuroaquarium.model.extras.FloatingTextModel
import com.kukurodev.mykukuroaquarium.managers.FloatingTextManager
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun EarnCoinView(
    coin: FloatingTextModel
) {
    val offsetY = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(coin.id) {
        // Both animations run together; the text is removed once they finish.
        coroutineScope {
            launch {
                offsetY.animateTo(
                    targetValue = -60f, // yukarı çıkış
                    animationSpec = tween(
                        durationMillis = 900
                    )
                )
            }

            launch {
                alpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(900)
                )
            }
        }
        FloatingTextManager.remove(coin.id)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.coin_floating_text, coin.amount),
            color = Color.Yellow.copy(alpha = alpha.value),
            modifier = Modifier
                .offset(
                    x = coin.x.dp,
                    y = (coin.y + offsetY.value).dp
                )
        )
    }
}