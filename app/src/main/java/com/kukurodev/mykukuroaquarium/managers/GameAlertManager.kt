package com.kukurodev.mykukuroaquarium.managers

import com.kukurodev.mykukuroaquarium.model.SoundEffect
import com.kukurodev.mykukuroaquarium.model.alert.GameAlertModel
import com.kukurodev.mykukuroaquarium.model.alert.GameAlertType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object GameAlertManager {
    private val _currentAlert = MutableStateFlow<GameAlertModel?>(null)
    val currentAlert: StateFlow<GameAlertModel?> = _currentAlert.asStateFlow()

    private var dismissJob: Job? = null

    /**
     * The caller says what the alert is about ([type]); its color and icon come from the type.
     * The text is never inspected, so alerts look the same in every language.
     */
    fun show(
        message: String,
        type: GameAlertType = GameAlertType.WARNING,
        icon: String = type.defaultIcon
    ) {
        dismissJob?.cancel()

        val alert = GameAlertModel(
            id = System.currentTimeMillis(),
            message = message,
            type = type,
            icon = icon
        )

        CoroutineScope(Dispatchers.Main).launch {
            AudioManager.playEffect(SoundEffect.BUBBLE_POP)

            if (_currentAlert.value != null) {
                _currentAlert.value = null
                delay(120)
            }

            _currentAlert.value = alert

            dismissJob = launch {
                delay(2800)
                if (_currentAlert.value?.id == alert.id) {
                    _currentAlert.value = null
                }
            }
        }
    }

    fun dismiss() {
        dismissJob?.cancel()
        _currentAlert.value = null
    }
}
