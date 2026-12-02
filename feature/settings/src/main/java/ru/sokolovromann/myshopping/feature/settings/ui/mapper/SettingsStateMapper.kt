package ru.sokolovromann.myshopping.feature.settings.ui.mapper

import jakarta.inject.Inject
import ru.sokolovromann.myshopping.feature.settings.domain.model.UserPreferences
import ru.sokolovromann.myshopping.feature.settings.ui.model.SettingsState
import ru.sokolovromann.myshopping.feature.settings.ui.model.UiUserPreferences

class SettingsStateMapper @Inject constructor(
    private val general: UiGeneralPreferencesMapper,
    private val carts: UiCartsPreferencesMapper,
    private val products: UiProductsPreferencesMapper,
    private val productsWidget: UiProductsWidgetPreferencesMapper,
    private val addEditProduct: UiAddEditProductPreferencesMapper,
    private val suggestions: UiSuggestionsPreferencesMapper,
    private val backup: UiBackupPreferencesMapper
) {

    fun createState(preferences: UserPreferences) = SettingsState(
        isProgress = false,
        userPreferences = listOf(
            UiUserPreferences.General(general.toPreferences(preferences.general)),
            UiUserPreferences.Carts(carts.toPreferences(preferences.carts)),
            UiUserPreferences.Products(products.toPreferences(preferences.products)),
            UiUserPreferences.AddEditProduct(
                addEditProduct.toPreferences(
                    preferences.addEditProduct,
                    preferences.general.moneyFormattingMode
                )
            ),
            UiUserPreferences.Suggestions(suggestions.toPreferences(preferences.suggestions),),
            UiUserPreferences.ProductsWidget(productsWidget.toPreferences(preferences.productsWidget),),
            UiUserPreferences.Backup(backup.toPreferences(preferences.backup))
        )
    )
}