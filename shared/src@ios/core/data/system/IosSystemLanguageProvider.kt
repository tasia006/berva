package org.example.berva.core.data.system

import org.example.berva.core.domain.system.SystemLanguageProvider
import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

class IosSystemLanguageProvider : SystemLanguageProvider {
    override fun languageTag(): String? =
        NSLocale.preferredLanguages.firstOrNull() as? String
}