package org.example.berva.core.domain.model

import java.util.Locale

actual fun getSystemLanguageCode(): String = Locale.getDefault().language

actual fun setAppLocale(languageCode: String) {
    val locale = Locale.forLanguageTag(languageCode)
    Locale.setDefault(locale)
}
