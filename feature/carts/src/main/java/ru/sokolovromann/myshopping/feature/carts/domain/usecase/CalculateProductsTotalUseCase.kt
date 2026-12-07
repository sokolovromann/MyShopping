package ru.sokolovromann.myshopping.feature.carts.domain.usecase

import jakarta.inject.Inject
import ru.sokolovromann.myshopping.core.domain.model.CalculateProductsTotal
import ru.sokolovromann.myshopping.core.domain.model.CartTotal
import ru.sokolovromann.myshopping.core.domain.model.CartWithProducts
import ru.sokolovromann.myshopping.core.domain.model.FilterProductsByStatus
import ru.sokolovromann.myshopping.core.domain.model.ProductStatus
import ru.sokolovromann.myshopping.feature.carts.domain.model.ProductsTotal
import java.math.BigDecimal

class CalculateProductsTotalUseCase @Inject constructor() {

    operator fun invoke(
        cartWithProducts: CartWithProducts,
        calculateTotal: CalculateProductsTotal
    ): ProductsTotal? {
        val editedTotal = cartWithProducts.cart.total
        val products = cartWithProducts.products
        return if (calculateTotal != CalculateProductsTotal.DoNotCalculate) {
            if (editedTotal != null) {
                ProductsTotal.Edited(editedTotal)
            } else {
                val calculatedTotal = when (calculateTotal) {
                    is CalculateProductsTotal.AllProducts -> {
                        val money = products.sumOf { it.cost ?: BigDecimal.ZERO }
                        CartTotal(money, FilterProductsByStatus.All)
                    }
                    is CalculateProductsTotal.CompletedProducts -> {
                        val money = products.filter { it.status == ProductStatus.Completed }
                            .sumOf { it.cost ?: BigDecimal.ZERO }
                        CartTotal(money, FilterProductsByStatus.Completed)
                    }
                    is CalculateProductsTotal.ActiveProducts -> {
                        val money = products.filter { it.status == ProductStatus.Active }
                            .sumOf { it.cost ?: BigDecimal.ZERO }
                        CartTotal(money, FilterProductsByStatus.Active)
                    }
                }
                ProductsTotal.Calculated(calculatedTotal)
            }
        } else null
    }
}