package org.example.berva.root.presentation
import org.example.berva.resources.Res
import org.example.berva.resources.ic_analytics
import org.example.berva.resources.ic_settings
import org.example.berva.resources.ic_text_ai
import org.jetbrains.compose.resources.DrawableResource


enum class NavigationTab(
    val title: String,
    val iconRes: DrawableResource
) {
    Analytics(
        title = "Analytics",
        iconRes = Res.drawable.ic_analytics
    ),
    Home(
        title = "Home",
        iconRes = Res.drawable.ic_text_ai
    ),
    Settings(
        title = "Settings",
        iconRes = Res.drawable.ic_settings
    )
}