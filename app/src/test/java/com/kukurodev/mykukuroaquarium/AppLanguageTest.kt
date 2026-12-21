package com.kukurodev.mykukuroaquarium

import com.kukurodev.mykukuroaquarium.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class AppLanguageTest {
    private fun suggested(tag: String) = AppLanguage.suggestedFor(Locale.forLanguageTag(tag))

    @Test
    fun matchesPhoneLanguage() {
        assertEquals(AppLanguage.MALAY, suggested("ms-MY"))
        assertEquals(AppLanguage.SPANISH, suggested("es-MX"))
        assertEquals(AppLanguage.PORTUGUESE, suggested("pt-BR"))
        assertEquals(AppLanguage.TURKISH, suggested("tr-TR"))
        assertEquals(AppLanguage.ENGLISH, suggested("en-US"))
    }

    @Test
    fun acceptsBothIndonesianCodes() {
        assertEquals(AppLanguage.INDONESIAN, suggested("id-ID"))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromLocale(Locale("in", "ID")))
    }

    @Test
    fun suggestsMalayForMalaysianPhonesInOtherLanguages() {
        assertEquals(AppLanguage.MALAY, suggested("zh-MY"))
    }

    @Test
    fun englishPhoneInMalaysiaIsOfferedMalay() {
        assertEquals(AppLanguage.MALAY, suggested("en-MY"))
    }

    @Test
    fun unsupportedLanguageSuggestsNothing() {
        assertEquals(null, suggested("de-DE"))
    }
}
