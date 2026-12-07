package ru.sokolovromann.myshopping.feature.carts.domain.model

import ru.sokolovromann.myshopping.core.domain.model.CartTotal
import ru.sokolovromann.myshopping.core.domain.model.CartsPreferences
import ru.sokolovromann.myshopping.core.domain.model.GeneralPreferences

data class Purchases(
    val filteredCartsByPriority: FilteredCartsByPriority,
    val status: PurchasesStatus,
    val calculatedTotal: CartTotal?,
    val cartsPreferences: CartsPreferences,
    val generalPreferences: GeneralPreferences
)