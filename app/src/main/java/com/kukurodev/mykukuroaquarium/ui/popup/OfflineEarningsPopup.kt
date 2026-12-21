package com.kukurodev.mykukuroaquarium.ui.popup

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kukurodev.mykukuroaquarium.R
import com.kukurodev.mykukuroaquarium.data.Constants.OFFLINE_AD_MULTIPLIER
import com.kukurodev.mykukuroaquarium.data.Constants.OFFLINE_EARNINGS_MAX_MS
import com.kukurodev.mykukuroaquarium.model.component.GameColors
import com.kukurodev.mykukuroaquarium.ui.component.buttons.RoundedGameButton

@Composable
fun OfflineEarningsPopup(
    reward: Int,
    doubled: Boolean,
    canDouble: Boolean,
    onDouble: () -> Unit,
    onClose: () -> Unit
) {
    val colors = GameColors.Sun

    GeneralPopup(onClose = onClose) { popupModifier, dismiss ->
        GamePopup(
            modifier = popupModifier,
            title = stringResource(R.string.offline_earnings_title),
            subtitle = stringResource(R.string.offline_earnings_subtitle),
            gradient = colors,
            buttonText = stringResource(R.string.offline_earnings_collect),
            onButtonClick = dismiss,
            onClose = dismiss
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(colors.top, colors.light)))
                    .border(2.dp, colors.dark.copy(alpha = .6f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.offline_earnings_amount, reward),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = colors.border,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = stringResource(
                        R.string.offline_earnings_limit,
                        (OFFLINE_EARNINGS_MAX_MS / (60 * 60 * 1000L)).toInt()
                    ),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = colors.dark,
                    textAlign = TextAlign.Center
                )
            }

            if (canDouble && !doubled) {
                Spacer(Modifier.height(14.dp))

                RoundedGameButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.offline_earnings_double, OFFLINE_AD_MULTIPLIER),
                    enabled = true,
                    onClick = onDouble
                )
            }
        }
    }
}
