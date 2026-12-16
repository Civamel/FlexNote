package com.civamel.flexnote

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceLanguageTest {
    @Test
    fun allSupportedSystemLanguagesMapToTheExpectedTranslationIndex() {
        val supported = listOf(
            "en" to 0, "id" to 1, "es" to 2, "fr" to 3, "de" to 4,
            "pt" to 5, "it" to 6, "ja" to 7, "ko" to 8, "zh" to 9,
            "ar" to 10, "hi" to 11, "tr" to 12, "ru" to 13, "nl" to 14,
            "th" to 15, "vi" to 16, "bn" to 17, "ur" to 18, "pl" to 19
        )

        supported.forEach { (languageTag, expectedIndex) ->
            assertEquals(
                "Unexpected index for $languageTag",
                expectedIndex,
                languageIndexForLocale(Locale.forLanguageTag(languageTag))
            )
        }
    }

    @Test
    fun unsupportedSystemLanguageFallsBackToEnglish() {
        assertEquals(0, languageIndexForLocale(Locale.forLanguageTag("fil-PH")))
    }

    @Test
    fun legacyEnglishDefaultMigratesToAutomatic() {
        assertEquals(-1, migrateLanguageChoice(isInitialized = false, storedChoice = 0))
    }

    @Test
    fun missingLegacyChoiceMigratesToAutomatic() {
        assertEquals(-1, migrateLanguageChoice(isInitialized = false, storedChoice = null))
    }

    @Test
    fun legacyManualChoicesArePreserved() {
        assertEquals(1, migrateLanguageChoice(isInitialized = false, storedChoice = 1))
        assertEquals(19, migrateLanguageChoice(isInitialized = false, storedChoice = 19))
    }

    @Test
    fun explicitlySavedManualEnglishRemainsManual() {
        assertEquals(0, migrateLanguageChoice(isInitialized = true, storedChoice = 0))
    }

    @Test
    fun initializedChoicesAreKeptWithinSupportedRange() {
        assertEquals(-1, migrateLanguageChoice(isInitialized = true, storedChoice = -5))
        assertEquals(19, migrateLanguageChoice(isInitialized = true, storedChoice = 25))
    }
}
