package com.kukurodev.mykukuroaquarium.ui.popup

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.kukurodev.mykukuroaquarium.R
import com.kukurodev.mykukuroaquarium.managers.LanguageManager
import com.kukurodev.mykukuroaquarium.model.AppLanguage
import com.kukurodev.mykukuroaquarium.model.component.GameColors

/** Offers [language] once. Written in that language, so the player can read it before switching. */
@Composable
fun LanguageOfferPopup(
    language: AppLanguage,
    onSwitch: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val texts = remember(language) { LanguageManager.localizedContext(context, language) }
    val colors = GameColors.Ocean

    GeneralPopup(onClose = onClose) { popupModifier, dismiss ->
        GamePopup(
            modifier = popupModifier,
            title = texts.getString(R.string.language_offer_title),
            gradient = colors,
            buttonText = texts.getString(R.string.language_offer_switch),
            onButtonClick = onSwitch,
            onClose = dismiss
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = texts.getString(R.string.language_offer_message, language.nativeName),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.border,
                textAlign = TextAlign.Center
            )
        }
    }
}
