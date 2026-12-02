package ru.sokolovromann.myshopping.feature.settings.ui.model

import androidx.compose.runtime.Immutable

@Immutable
data class SettingsState(
    val isProgress: Boolean = true,
    val userPreferences: List<UiUserPreferences> = emptyList()
)