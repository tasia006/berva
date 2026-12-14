package org.example.berva.settings.data

import org.example.berva.core.domain.repository.UserPreferencesRepository
import org.example.berva.settings.domain.model.AppIconController
import org.example.berva.settings.domain.model.toIcon

class AppIconSync(
    private val prefs: UserPreferencesRepository,
    private val controller: AppIconController,
) {
    fun syncNow() {
        if (controller.isSupported) controller.apply(prefs.getTheme().toIcon())
    }
}
