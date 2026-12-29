package com.example.localization

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val isRtl: Boolean,
    val greeting: String,
    val locale: Locale,
) {
    ARABIC(
        code = "ar",
        nativeName = "العربية",
        englishName = "Arabic",
        isRtl = true,
        greeting = "مرحباً",
        locale = Locale.forLanguageTag("ar"),
    ),
    ENGLISH(
        code = "en",
        nativeName = "English",
        englishName = "English",
        isRtl = false,
        greeting = "Hello",
        locale = Locale.ENGLISH,
    ),
    FRENCH(
        code = "fr",
        nativeName = "Français",
        englishName = "French",
        isRtl = false,
        greeting = "Bonjour",
        locale = Locale.FRENCH,
    ),
    GERMAN(
        code = "de",
        nativeName = "Deutsch",
        englishName = "German",
        isRtl = false,
        greeting = "Hallo",
        locale = Locale.GERMAN,
    ),
    ITALIAN(
        code = "it",
        nativeName = "Italiano",
        englishName = "Italian",
        isRtl = false,
        greeting = "Ciao",
        locale = Locale.ITALIAN,
    );

    companion object {
        fun fromNameSafe(name: String?): AppLanguage =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ENGLISH
    }
}
