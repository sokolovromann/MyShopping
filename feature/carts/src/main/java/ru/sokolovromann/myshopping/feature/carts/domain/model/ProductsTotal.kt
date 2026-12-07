package ru.sokolovromann.myshopping.feature.carts.domain.model

import ru.sokolovromann.myshopping.core.domain.model.CartTotal
import ru.sokolovromann.myshopping.core.domain.model.FilterProductsByStatus
import java.math.BigDecimal

sealed class ProductsTotal {

    data class Calculated(val total: CartTotal) : ProductsTotal()

    data class Edited(val total: CartTotal) : ProductsTotal()

    fun getMoney(): BigDecimal = when (this) {
        is Calculated -> total.money
        is Edited -> total.money
    }

    fun getFilterByStatus(): FilterProductsByStatus = when (this) {
        is Calculated -> total.filterByStatus
        is Edited -> total.filterByStatus
    }
}