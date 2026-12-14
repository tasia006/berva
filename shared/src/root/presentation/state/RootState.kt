package org.example.berva.root.presentation.state

import androidx.compose.runtime.Immutable
import org.example.berva.core.domain.model.AppLanguage
import org.example.berva.core.domain.model.AppTheme

@Immutable
data class RootState (
    val currentTheme: AppTheme = AppTheme.CLASSIC,
    val currentLanguage: AppLanguage = AppLanguage.ENGLISH
)
