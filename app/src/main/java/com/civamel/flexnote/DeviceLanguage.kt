package com.civamel.flexnote

import android.content.Context
import java.util.Locale

/**
 * Maps the device's primary language to Flex Note's existing translation table.
 * Keep these indices aligned with the language order used by MainActivity.
 * Unsupported languages intentionally fall back to English (index 0).
 */
internal fun languageIndexForLocale(locale: Locale): Int = when (locale.language.lowercase(Locale.ROOT)) {
    "en" -> 0
    "id" -> 1
    "es" -> 2
    "fr" -> 3
    "de" -> 4
    "pt" -> 5
    "it" -> 6
    "ja" -> 7
    "ko" -> 8
    "zh" -> 9
    "ar" -> 10
    "hi" -> 11
    "tr" -> 12
    "ru" -> 13
    "nl" -> 14
    "th" -> 15
    "vi" -> 16
    "bn" -> 17
    "ur" -> 18
    "pl" -> 19
    else -> 0
}

internal fun deviceLanguageIndex(context: Context): Int {
    val savedChoice = context.getSharedPreferences("flexnote_settings", Context.MODE_PRIVATE)
        .getInt("language_choice", -1)
    if (savedChoice in 0..19) return savedChoice

    val locales = context.resources.configuration.locales
    val locale = locales.get(0) ?: Locale.getDefault()
    return languageIndexForLocale(locale)
}
