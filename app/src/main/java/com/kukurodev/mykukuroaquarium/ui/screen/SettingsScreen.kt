package com.kukurodev.mykukuroaquarium.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kukurodev.mykukuroaquarium.BuildConfig
import com.kukurodev.mykukuroaquarium.R
import com.kukurodev.mykukuroaquarium.model.AppLanguage
import com.kukurodev.mykukuroaquarium.model.component.GameColors
import com.kukurodev.mykukuroaquarium.ui.component.buttons.GameMenuButton
import com.kukurodev.mykukuroaquarium.ui.component.settings.SettingsActionItem
import com.kukurodev.mykukuroaquarium.ui.component.settings.SettingsLanguageItem
import com.kukurodev.mykukuroaquarium.ui.component.settings.SettingsToggleItem
import com.kukurodev.mykukuroaquarium.ui.component.settings.SettingsVersionItem
import com.kukurodev.mykukuroaquarium.ui.popup.ResetProgressPopup


@Composable
fun SettingsScreen(
    music: Boolean,
    soundEffects: Boolean,
    language: AppLanguage,
    onMusicChanged: (Boolean) -> Unit,
    onSoundEffectsChanged: (Boolean) -> Unit,
    onLanguageChanged: (AppLanguage) -> Unit,
    onResetProgress: () -> Unit,
    onRateUs: () -> Unit,
    onPrivacyPolicy: () -> Unit,
    onBack: () -> Unit
) {
    var showResetPopup by rememberSaveable {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF65D5FF),
                        Color(0xFF45C4F4),
                        Color(0xFF2AA7E3),
                        Color(0xFF1286CF)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.settings_title),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(32.dp))

            SettingsToggleItem(
                title = stringResource(R.string.settings_music),
                checked = music,
                onCheckedChange = onMusicChanged
            )

            Spacer(Modifier.height(12.dp))

            SettingsToggleItem(
                title = stringResource(R.string.settings_sound_effects),
                checked = soundEffects,
                onCheckedChange = onSoundEffectsChanged
            )

            Spacer(Modifier.height(12.dp))

            SettingsLanguageItem(
                language = language,
                onLanguageSelected = onLanguageChanged
            )

            Spacer(Modifier.height(12.dp))

            SettingsActionItem(
                title = stringResource(R.string.settings_reset_progress),
                onClick = { showResetPopup = true }
            )

            Spacer(Modifier.height(12.dp))

            SettingsActionItem(
                title = stringResource(R.string.settings_rate_us),
                onClick = onRateUs
            )

            Spacer(Modifier.height(12.dp))

            SettingsActionItem(
                title = stringResource(R.string.settings_privacy_policy),
                onClick = onPrivacyPolicy
            )

            Spacer(Modifier.height(12.dp))

            SettingsVersionItem(
                version = BuildConfig.VERSION_NAME
            )

            Spacer(Modifier.weight(1f))

            GameMenuButton(
                text = stringResource(R.string.menu_back),
                gradient = GameColors.Sun,
                onClick = onBack
            )

            Spacer(Modifier.height(20.dp))
        }

        if (showResetPopup) {
            ResetProgressPopup(
                onClose = {
                    showResetPopup = false
                },
                onReset = {
                    onResetProgress()
                    showResetPopup = false
                }
            )
        }
    }
}