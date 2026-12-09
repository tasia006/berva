package org.example.berva.settings.domain.repository

import android.content.Context
import androidx.core.content.edit
import org.example.berva.core.presentation.theme.AppTheme

class AndroidUserPreferencesRepository(context: Context) : UserPreferencesRepository {
    private val prefs = context.getSharedPreferences("berva_settings", Context.MODE_PRIVATE)

    override fun getTheme(): AppTheme {
        val themeOrdinal = prefs.getInt("app_theme", AppTheme.CLASSIC.ordinal)
        return AppTheme.entries.getOrElse(themeOrdinal) { AppTheme.CLASSIC }
    }

    override fun saveTheme(theme: AppTheme) {
        prefs.edit { putInt("app_theme", theme.ordinal) }
    }
}