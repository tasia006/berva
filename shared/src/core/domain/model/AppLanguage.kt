package org.example.berva.core.domain.model

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    BELARUSIAN("be", "Беларуская"),
    RUSSIAN("ru", "Русский");

    companion object {
        fun fromSystemLocale(): AppLanguage {
            return fromCode(getSystemLanguageCode())
        }

        private fun fromCode(code: String): AppLanguage {
            return when {
                code.startsWith("ru") -> RUSSIAN
                code.startsWith("be") -> BELARUSIAN
                else -> ENGLISH
            }
        }
    }
}

expect fun getSystemLanguageCode(): String

// sets app's language to the one user chose
expect fun setAppLocale(languageCode: String)