package ru.sokolovromann.myshopping.feature.carts.domain.model

import ru.sokolovromann.myshopping.core.domain.model.Product

data class FilteredProductsByPriority(
    val high: Collection<Product>,
    val medium: Collection<Product>
)