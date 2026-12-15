package org.example.berva.core.data.system
import android.content.res.Resources
import org.example.berva.core.domain.system.SystemLanguageProvider

class AndroidSystemLanguageProvider : SystemLanguageProvider {
    override fun languageTag(): String? {
        val locales = Resources.getSystem().configuration.locales
        return if (locales.isEmpty) null else locales[0].toLanguageTag()
    }
}