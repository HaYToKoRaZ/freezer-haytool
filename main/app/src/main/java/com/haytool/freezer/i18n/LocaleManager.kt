package com.haytool.freezer.i18n

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

enum class AppLanguage(val tag: String, val displayLabel: String) {
    SYSTEM("", ""),
    TURKISH("tr", "🇹🇷 Türkçe"),
    ENGLISH("en", "🇬🇧 English"),
    GERMAN("de", "🇩🇪 Deutsch"),
    SPANISH("es", "🇪🇸 Español"),
    PORTUGUESE("pt", "🇵🇹 Português"),
    RUSSIAN("ru", "🇷🇺 Русский"),
    ARABIC("ar", "🇸🇦 العربية")
}

object LocaleManager {

    fun getCurrentLanguage(): AppLanguage {
        val tags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        if (tags.isBlank()) return AppLanguage.SYSTEM
        val prefix = tags.substringBefore("-").substringBefore(",").lowercase()
        return AppLanguage.entries.firstOrNull { it.tag == prefix } ?: AppLanguage.SYSTEM
    }

    fun applyLanguage(language: AppLanguage) {
        val locales = if (language == AppLanguage.SYSTEM) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(language.tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
