package ru.sokolovromann.myshopping.feature.carts.ui.model

import androidx.compose.runtime.Immutable
import ru.sokolovromann.myshopping.core.domain.model.ProductStatus
import ru.sokolovromann.myshopping.core.domain.model.UID
import ru.sokolovromann.myshopping.core.ui.model.UiText
import ru.sokolovromann.myshopping.feature.carts.domain.model.CartStatus

@Immutable
data class UiArchivedCart(
    val uid: UID,
    val status: CartStatus,
    val name: String?,
    val products: List<Pair<ProductStatus, String>?>,
    val total: UiText?
)

sealed class UiCartsProducts {

    data class Products(val value: Pair<ProductStatus, String>) : UiCartsProducts()

    data object NotFound : UiCartsProducts()

    data object Hide : UiCartsProducts()
}