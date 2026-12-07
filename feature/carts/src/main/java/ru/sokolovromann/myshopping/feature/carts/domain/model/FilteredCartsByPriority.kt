package ru.sokolovromann.myshopping.feature.carts.domain.model

data class FilteredCartsByPriority(
    val high: Collection<CartWithFilteredProducts>,
    val medium: Collection<CartWithFilteredProducts>
)