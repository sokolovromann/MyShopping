package ru.sokolovromann.myshopping.feature.carts.ui.mapper

import jakarta.inject.Inject
import ru.sokolovromann.myshopping.core.domain.model.CartTotal
import ru.sokolovromann.myshopping.core.domain.model.CartsPreferences
import ru.sokolovromann.myshopping.core.domain.model.CartsProductsDisplayMode
import ru.sokolovromann.myshopping.core.domain.model.CartsView
import ru.sokolovromann.myshopping.core.domain.model.FilterProductsByStatus
import ru.sokolovromann.myshopping.core.domain.model.GeneralPreferences
import ru.sokolovromann.myshopping.core.domain.model.UID
import ru.sokolovromann.myshopping.core.domain.utils.MoneyUtils
import ru.sokolovromann.myshopping.core.domain.utils.QuantityUtils
import ru.sokolovromann.myshopping.core.ui.model.UiText
import ru.sokolovromann.myshopping.feature.carts.R
import ru.sokolovromann.myshopping.feature.carts.domain.model.CartWithFilteredProducts
import ru.sokolovromann.myshopping.feature.carts.domain.model.FilteredProductsByPriority
import ru.sokolovromann.myshopping.feature.carts.domain.model.ProductsTotal
import ru.sokolovromann.myshopping.feature.carts.domain.model.Purchases
import ru.sokolovromann.myshopping.feature.carts.domain.model.PurchasesStatus
import ru.sokolovromann.myshopping.feature.carts.ui.model.ArchivePeriod
import ru.sokolovromann.myshopping.feature.carts.ui.model.ArchiveState
import ru.sokolovromann.myshopping.feature.carts.ui.model.UiArchivedCart
import kotlin.text.ifEmpty

class ArchiveStateMapper @Inject constructor() {

    fun toArchiveState(purchases: Purchases) = ArchiveState(
        isLoading = false,
        archivePeriod = ArchivePeriod.Last1Month,
        purchasesStatus = purchases.status,
        pinnedCarts = createCarts(
            purchases.filteredCartsByPriority.high,
            purchases.cartsPreferences,
            purchases.generalPreferences
        ),
        otherCarts = createCarts(
            purchases.filteredCartsByPriority.medium,
            purchases.cartsPreferences,
            purchases.generalPreferences
        ),
        cells = createCells(purchases.cartsPreferences.view),
        selected = emptySet(),
        total = createProductsTotal(purchases.calculatedTotal, purchases.generalPreferences),
        calculateTotal = purchases.cartsPreferences.calculateProductsTotal,
        sort = purchases.cartsPreferences.sort,
        group = purchases.cartsPreferences.groupByStatus,
        swipeLeft = purchases.cartsPreferences.swipeLeft,
        swipeRight = purchases.cartsPreferences.swipeRight
    )

    fun toUids(items: List<UiArchivedCart>): Set<UID> = items.map { it.uid }.toSet()

    private fun createCarts(
        cartsWithProducts: Collection<CartWithFilteredProducts>,
        cartsPreferences: CartsPreferences,
        generalPreferences: GeneralPreferences
    ) = cartsWithProducts.map { cartWithProducts ->
        val total: UiText? = when (val productsTotal = cartWithProducts.total) {
            is ProductsTotal.Calculated -> createProductsTotal(productsTotal.total, generalPreferences)
            is ProductsTotal.Edited -> createProductsTotal(productsTotal.total, generalPreferences)
            null -> null
        }
        UiArchivedCart(
            uid = cartWithProducts.uid,
            status = cartWithProducts.status,
            name = cartWithProducts.name.ifEmpty { null },
            products = createProducts(
                cartWithProducts.filteredProductsByPriority,
                cartsPreferences,
                generalPreferences
            ),
            total = total
        )
    }

    private fun createProducts(
        filteredProducts: FilteredProductsByPriority,
        cartsPreferences: CartsPreferences,
        generalPreferences: GeneralPreferences
    ) = filteredProducts.high.toMutableList()
            .apply { addAll(filteredProducts.medium) }
            .map { product ->
                when (cartsPreferences.view.getProductsDisplayMode()) {
                    CartsProductsDisplayMode.ProductsVertically -> {
                        val text = StringBuilder()
                        text.append(product.name)
                        product.quantity?.let {
                            text.append("•")
                            text.append(QuantityUtils.format(it))
                        }
                        product.cost?.let {
                            text.append("•")

                            val money = MoneyUtils.format(
                                it,
                                generalPreferences.currency,
                                generalPreferences.moneyFormattingMode
                            )
                            text.append(money)
                        }
                        Pair(product.status, text.toString())
                    }
                    CartsProductsDisplayMode.ProductsHorizontally -> Pair(product.status, product.name)
                    CartsProductsDisplayMode.HideProducts -> null
                }
            }

    private fun createProductsTotal(
        cartTotal: CartTotal?,
        generalPreferences: GeneralPreferences
    ): UiText? =
        when (cartTotal?.filterByStatus) {
            FilterProductsByStatus.All -> UiText.FromResourcesWithArgs(
                R.string.carts_text_total_all_args,
                MoneyUtils.format(
                    cartTotal.money,
                    generalPreferences.currency,
                    generalPreferences.moneyFormattingMode
                )
            )
            FilterProductsByStatus.Completed -> UiText.FromResourcesWithArgs(
                R.string.carts_text_total_completed_args,
                MoneyUtils.format(
                    cartTotal.money,
                    generalPreferences.currency,
                    generalPreferences.moneyFormattingMode
                )
            )
            FilterProductsByStatus.Active -> UiText.FromResourcesWithArgs(
                R.string.carts_text_total_active_args,
                MoneyUtils.format(
                    cartTotal.money,
                    generalPreferences.currency,
                    generalPreferences.moneyFormattingMode
                )
            )
            null -> null
        }

    private fun createCells(view: CartsView) = when (view) {
        is CartsView.Grid -> 2
        is CartsView.List -> 1
    }
}