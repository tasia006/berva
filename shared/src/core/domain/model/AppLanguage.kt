package org.example.berva.core.domain.model

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    BELARUSIAN("be", "Беларуская"),
    RUSSIAN("ru", "Русский");

    companion object {
        fun fromTag(tag: String?): AppLanguage? {
            val language = tag?.substringBefore('-')?.substringBefore('_')?.lowercase()
            return entries.firstOrNull { it.code == language }
        }
    }
}