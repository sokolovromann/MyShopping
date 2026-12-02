package ru.sokolovromann.myshopping.feature.settings.ui.model

sealed class UiUserPreferences(val key: String) {

    data class General(val preferences: UiGeneralPreferences) : UiUserPreferences("General")

    data class Carts(val preferences: UiCartsPreferences) : UiUserPreferences("Carts")

    data class Products(val preferences: UiProductsPreferences) : UiUserPreferences("Products")

    data class AddEditProduct(val preferences: UiAddEditProductPreferences) : UiUserPreferences("AddEditProduct")

    data class Suggestions(val preferences: UiSuggestionsPreferences) : UiUserPreferences("Suggestions")

    data class ProductsWidget(val preferences: UiProductsWidgetPreferences) : UiUserPreferences("ProductsWidget")

    data class Backup(val preferences: UiBackupPreferences) : UiUserPreferences("Backup")
}