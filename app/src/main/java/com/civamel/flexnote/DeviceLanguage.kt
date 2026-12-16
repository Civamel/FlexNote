package com.civamel.flexnote

import android.content.Context
import android.content.res.Resources
import java.util.Locale
import android.os.LocaleList

/**
 * Maps the Android system's primary language to Flex Note's translation table.
 * The system locale is used instead of the app resource configuration so an old
 * per-app English locale cannot override automatic device-language selection.
 * Unsupported system languages fall back to English (index 0).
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

/**
 * Resolves a saved language choice and migrates values written by older builds.
 * Before the explicit marker existed, index 0 was also written as the default;
 * therefore an uninitialized legacy 0 must become Auto, not manual English.
 */
internal fun migrateLanguageChoice(isInitialized: Boolean, storedChoice: Int?): Int {
    if (isInitialized) return (storedChoice ?: -1).coerceIn(-1, 19)
    return storedChoice?.takeIf { it in 1..19 } ?: -1
}

internal fun loadLanguagePreference(context: Context): Int {
    val preferences = context.getSharedPreferences("flexnote_settings", Context.MODE_PRIVATE)
    val initialized = preferences.getBoolean("language_preference_initialized", false)
    val storedChoice = if (preferences.contains("language_choice")) {
        preferences.getInt("language_choice", -1)
    } else {
        null
    }
    val resolvedChoice = migrateLanguageChoice(initialized, storedChoice)

    if (!initialized) {
        preferences.edit()
            .putInt("language_choice", resolvedChoice)
            .putBoolean("language_preference_initialized", true)
            .apply()
    }
    return resolvedChoice
}

internal fun deviceLanguageIndex(): Int {
    // Read Android's system Resources, not an Activity/app-specific configuration.
    // This prevents a previously selected in-app language from overriding Auto.
    val systemLocale = Resources.getSystem().configuration.locales.get(0) ?: Locale.getDefault()
    return languageIndexForLocale(systemLocale)
}


/** Localized labels for the current automatic/manual language mode. */
internal fun languageModeLabel(isAutomatic: Boolean, languageIndex: Int): String {
    val labels = listOf(
        listOf("Automatic", "Manual"),
        listOf("Otomatis", "Manual"),
        listOf("Automático", "Manual"),
        listOf("Automatique", "Manuel"),
        listOf("Automatisch", "Manuell"),
        listOf("Automático", "Manual"),
        listOf("Automatico", "Manuale"),
        listOf("自動", "手動"),
        listOf("자동", "수동"),
        listOf("自动", "手动"),
        listOf("تلقائي", "يدوي"),
        listOf("स्वचालित", "मैन्युअल"),
        listOf("Otomatik", "Manuel"),
        listOf("Автоматически", "Вручную"),
        listOf("Automatisch", "Handmatig"),
        listOf("อัตโนมัติ", "กำหนดเอง"),
        listOf("Tự động", "Thủ công"),
        listOf("স্বয়ংক্রিয়", "ম্যানুয়াল"),
        listOf("خودکار", "دستی"),
        listOf("Automatyczny", "Ręczny")
    )
    return labels.getOrNull(languageIndex)?.get(if (isAutomatic) 0 else 1)
        ?: if (isAutomatic) "Automatic" else "Manual"
}
