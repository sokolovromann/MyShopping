package ru.sokolovromann.myshopping.feature.carts.domain.model

import ru.sokolovromann.myshopping.core.domain.model.CartBudget
import ru.sokolovromann.myshopping.core.domain.model.CartDirectory
import ru.sokolovromann.myshopping.core.domain.model.CartDiscount
import ru.sokolovromann.myshopping.core.domain.model.CartPriority
import ru.sokolovromann.myshopping.core.domain.model.CartReminder
import ru.sokolovromann.myshopping.core.domain.model.GroupProductsByStatus
import ru.sokolovromann.myshopping.core.domain.model.Position
import ru.sokolovromann.myshopping.core.domain.model.SortProducts
import ru.sokolovromann.myshopping.core.domain.model.TimeInMillis
import ru.sokolovromann.myshopping.core.domain.model.UID

data class CartWithFilteredProducts(
    val uid: UID,
    val directory: CartDirectory,
    val position: Position,
    val created: TimeInMillis,
    val lastModified: TimeInMillis,
    val status: CartStatus,
    val priority: CartPriority,
    val name: String,
    val reminder: CartReminder?,
    val discount: CartDiscount?,
    val total: ProductsTotal?,
    val budget: CartBudget?,
    val note: String,
    val sortProducts: SortProducts?,
    val groupProductsByStatus: GroupProductsByStatus?,
    val filteredProductsByPriority: FilteredProductsByPriority
)