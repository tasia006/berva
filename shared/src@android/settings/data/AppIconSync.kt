package org.example.berva.settings.data

import org.example.berva.settings.domain.model.AppIconController
import org.example.berva.settings.domain.model.toIcon
import org.example.berva.settings.domain.repository.UserPreferencesRepository

class AppIconSync(
    private val prefs: UserPreferencesRepository,
    private val controller: AppIconController,
) {
    fun syncNow() {
        if (controller.isSupported) controller.apply(prefs.getTheme().toIcon())
    }
}
