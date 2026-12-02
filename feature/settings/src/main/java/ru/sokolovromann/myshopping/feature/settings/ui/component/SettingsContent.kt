package ru.sokolovromann.myshopping.feature.settings.ui.component

import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import ru.sokolovromann.myshopping.core.ui.component.LoadingContent
import ru.sokolovromann.myshopping.core.ui.component.ReorderableVerticalGrid
import ru.sokolovromann.myshopping.feature.settings.ui.action.AddEditProductSettingsAction
import ru.sokolovromann.myshopping.feature.settings.ui.action.BackupSettingsAction
import ru.sokolovromann.myshopping.feature.settings.ui.action.CartsSettingsAction
import ru.sokolovromann.myshopping.feature.settings.ui.action.GeneralSettingsAction
import ru.sokolovromann.myshopping.feature.settings.ui.action.ProductsSettingsAction
import ru.sokolovromann.myshopping.feature.settings.ui.action.ProductsWidgetSettingsAction
import ru.sokolovromann.myshopping.feature.settings.ui.action.SuggestionsSettingsAction
import ru.sokolovromann.myshopping.feature.settings.ui.model.SettingsState
import ru.sokolovromann.myshopping.feature.settings.ui.model.UiUserPreferences

@Composable
fun SettingsContent(
    onGeneralSettingsAction: (GeneralSettingsAction) -> Unit,
    onCartsSettingsAction: (CartsSettingsAction) -> Unit,
    onProductsSettingsAction: (ProductsSettingsAction) -> Unit,
    onProductsWidgetSettingsAction: (ProductsWidgetSettingsAction) -> Unit,
    onAddEditProductSettingsAction: (AddEditProductSettingsAction) -> Unit,
    onSuggestionsSettingsAction: (SuggestionsSettingsAction) -> Unit,
    onBackupSettingsAction: (BackupSettingsAction) -> Unit,
    settingsState: SettingsState
) {
    if (settingsState.isProgress) {
        LoadingContent()
    } else {
        ReorderableVerticalGrid(
            columns = StaggeredGridCells.Adaptive(320.dp),
            items = settingsState.userPreferences,
            key = { it.key },
            onOrderChanged = {},
            isDraggable = { false }
        ) { item, _, itemModifier ->
            when (item) {
                is UiUserPreferences.General -> SettingsGeneralCard(
                    modifier = itemModifier,
                    onAction = onGeneralSettingsAction,
                    preferences = item.preferences
                )
                is UiUserPreferences.Carts -> SettingsCartsCard(
                    modifier = itemModifier,
                    onAction = onCartsSettingsAction,
                    preferences = item.preferences
                )
                is UiUserPreferences.Products -> SettingsProductsCard(
                    modifier = itemModifier,
                    onAction = onProductsSettingsAction,
                    preferences = item.preferences
                )
                is UiUserPreferences.AddEditProduct -> SettingsAddEditProductCard(
                    modifier = itemModifier,
                    onAction = onAddEditProductSettingsAction,
                    preferences = item.preferences
                )
                is UiUserPreferences.Suggestions -> SettingsSuggestionsCard(
                    modifier = itemModifier,
                    onAction = onSuggestionsSettingsAction,
                    preferences = item.preferences
                )
                is UiUserPreferences.ProductsWidget -> SettingsProductsWidgetCard(
                    modifier = itemModifier,
                    onAction = onProductsWidgetSettingsAction,
                    preferences = item.preferences
                )
                is UiUserPreferences.Backup -> SettingsBackupCard(
                    modifier = itemModifier,
                    onAction = onBackupSettingsAction,
                    preferences = item.preferences
                )
            }
        }
    }
}