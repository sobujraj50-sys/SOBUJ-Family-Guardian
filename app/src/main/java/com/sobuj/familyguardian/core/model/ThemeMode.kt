package com.sobuj.familyguardian.core.model

/** User-selectable app theme. [storageKey] is persisted and must never change once released. */
enum class ThemeMode(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    AMOLED("amoled"),
    ;

    fun isDark(systemInDarkTheme: Boolean): Boolean = when (this) {
        SYSTEM -> systemInDarkTheme
        LIGHT -> false
        DARK, AMOLED -> true
    }

    companion object {
        /** Unknown or missing values fall back to [SYSTEM] so a corrupted preference never crashes the app. */
        fun fromStorageKey(key: String?): ThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}
