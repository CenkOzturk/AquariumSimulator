package com.kukurodev.mykukuroaquarium.managers

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.kukurodev.mykukuroaquarium.model.AppLanguage
import java.util.Locale

object LanguageManager {
    private const val PREF_NAME = "settings"
    private const val LANGUAGE_KEY = "language"
    private const val OFFERED_PREFIX = "languageOffered_"

    // Players already picked between these two, so they are never offered.
    private val NOT_OFFERED = setOf(AppLanguage.ENGLISH, AppLanguage.TURKISH)

    var currentLanguage by mutableStateOf(AppLanguage.ENGLISH)
        private set

    /** A language that fits the player's phone better than the current one; shown once as a popup. */
    var languageOffer by mutableStateOf<AppLanguage?>(null)
        private set

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        // Locale.getDefault() is overwritten by applyLocale, so read the phone's own locale.
        val deviceLocale = Resources.getSystem().configuration.locales[0]

        if (!prefs.contains(LANGUAGE_KEY)) {
            val initialLanguage = AppLanguage.fromLocale(deviceLocale) ?: AppLanguage.ENGLISH
            prefs.edit().putString(LANGUAGE_KEY, initialLanguage.name).apply()
            currentLanguage = initialLanguage
        } else {
            val savedLanguage = prefs.getString(LANGUAGE_KEY, AppLanguage.ENGLISH.name)
            currentLanguage = runCatching {
                AppLanguage.valueOf(savedLanguage!!)
            }.getOrDefault(AppLanguage.ENGLISH)
        }

        languageOffer = AppLanguage.suggestedFor(deviceLocale)
            ?.takeIf {
                it != currentLanguage &&
                    it !in NOT_OFFERED &&
                    !prefs.getBoolean(OFFERED_PREFIX + it.name, false)
            }

        applyLocale(context, currentLanguage)
    }

    fun setLanguage(
        context: Context,
        language: AppLanguage,
        fromOffer: Boolean = false
    ) {
        currentLanguage = language
        AnalyticsManager.languageChanged(language.name, fromOffer)

        context
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(LANGUAGE_KEY, language.name)
            .apply()

        applyLocale(context, language)

        (context as? Activity)?.recreate()
    }

    fun acceptOffer(context: Context) {
        val language = languageOffer ?: return
        dismissOffer(context)
        setLanguage(context, language, fromOffer = true)
    }

    fun dismissOffer(context: Context) {
        val language = languageOffer ?: return
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(OFFERED_PREFIX + language.name, true)
            .apply()
        languageOffer = null
    }

    /** Context whose strings are in [language], whatever the game's current language is. */
    fun localizedContext(context: Context, language: AppLanguage): Context {
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(language.locale)
        return context.createConfigurationContext(configuration)
    }

    private fun applyLocale(
        context: Context,
        language: AppLanguage
    ) {
        val locale = language.locale

        Locale.setDefault(locale)

        val configuration = Configuration(
            context.resources.configuration
        )

        configuration.setLocale(locale)

        context.resources.updateConfiguration(
            configuration,
            context.resources.displayMetrics
        )
    }
}
