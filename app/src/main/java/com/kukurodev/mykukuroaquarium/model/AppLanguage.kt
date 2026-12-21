package com.kukurodev.mykukuroaquarium.model

import java.util.Locale

/** Every language the game ships. A new language needs an entry here and a values-xx/strings.xml. */
enum class AppLanguage(val tag: String, val nativeName: String) {
    ENGLISH("en", "English"),
    TURKISH("tr", "Türkçe"),
    MALAY("ms", "Bahasa Melayu"),
    INDONESIAN("id", "Bahasa Indonesia"),
    SPANISH("es", "Español"),
    PORTUGUESE("pt", "Português");

    val locale: Locale get() = Locale.forLanguageTag(tag)

    companion object {
        fun fromLocale(locale: Locale): AppLanguage? {
            // Android still reports Indonesian with the old code "in".
            val code = if (locale.language == "in") "id" else locale.language
            return entries.firstOrNull { it.tag == code }
        }

        /**
         * Best language for a phone. Malaysian phones are often set to English or Chinese,
         * so a Malaysian phone always gets Malay suggested.
         */
        fun suggestedFor(deviceLocale: Locale): AppLanguage? =
            if (deviceLocale.country == "MY") MALAY else fromLocale(deviceLocale)
    }
}
