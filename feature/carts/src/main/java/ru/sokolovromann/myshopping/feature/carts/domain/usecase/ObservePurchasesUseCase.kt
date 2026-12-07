package ru.sokolovromann.myshopping.feature.carts.domain.usecase

import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import ru.sokolovromann.myshopping.core.domain.di.IoDispatcher
import ru.sokolovromann.myshopping.core.domain.model.CalculateProductsTotal
import ru.sokolovromann.myshopping.core.domain.model.CartDirectory
import ru.sokolovromann.myshopping.core.domain.model.CartPriority
import ru.sokolovromann.myshopping.core.domain.model.CartTotal
import ru.sokolovromann.myshopping.core.domain.model.CartWithProducts
import ru.sokolovromann.myshopping.core.domain.model.FilterProductsByStatus
import ru.sokolovromann.myshopping.core.domain.model.GroupCartsByStatus
import ru.sokolovromann.myshopping.core.domain.model.SortCarts
import ru.sokolovromann.myshopping.core.domain.repository.CartsPreferencesRepository
import ru.sokolovromann.myshopping.core.domain.repository.CartsRepository
import ru.sokolovromann.myshopping.core.domain.repository.GeneralPreferencesRepository
import ru.sokolovromann.myshopping.feature.carts.domain.model.CartStatus
import ru.sokolovromann.myshopping.feature.carts.domain.model.CartWithFilteredProducts
import ru.sokolovromann.myshopping.feature.carts.domain.model.FilteredCartsByPriority
import ru.sokolovromann.myshopping.feature.carts.domain.model.Purchases
import ru.sokolovromann.myshopping.feature.carts.domain.model.PurchasesStatus
import java.math.BigDecimal
import kotlin.collections.sortedByDescending

class ObservePurchasesUseCase @Inject constructor(
    private val cartsRepository: CartsRepository,
    private val cartsPreferencesRepository: CartsPreferencesRepository,
    private val generalPreferencesRepository: GeneralPreferencesRepository,
    private val calculateProductsTotalUseCase: CalculateProductsTotalUseCase,
    private val prepareCartUseCase: PrepareCartUseCase,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {

    operator fun invoke(directory: CartDirectory): Flow<Purchases> = combine(
        flow = cartsRepository.observeCartsWithProducts(directory),
        flow2 = cartsPreferencesRepository.observeCartsPreferences(),
        flow3 = generalPreferencesRepository.observeGeneralPreferences(),
        transform = { cartsWithProducts, cartsPreferences, generalPreferences ->
            Purchases(
                filteredCartsByPriority = cartsWithProducts
                    .mapped()
                    .sorted(cartsPreferences.sort)
                    .grouped(cartsPreferences.groupByStatus)
                    .filteredByPriority(),
                status = cartsWithProducts.getStatus(),
                calculatedTotal = cartsWithProducts.getTotal(cartsPreferences.calculateProductsTotal),
                cartsPreferences = cartsPreferences,
                generalPreferences = generalPreferences
            )
        }
    ).flowOn(ioDispatcher)

    private fun Collection<CartWithProducts>.getStatus(): PurchasesStatus =
        if (isEmpty()) PurchasesStatus.NotFound else PurchasesStatus.Found

    private fun Collection<CartWithProducts>.getTotal(calculateTotal: CalculateProductsTotal): CartTotal? {
        return if (calculateTotal != CalculateProductsTotal.DoNotCalculate) {
            val money: BigDecimal = BigDecimal.ZERO
            forEach { cartWithProducts ->
                calculateProductsTotalUseCase(cartWithProducts, calculateTotal)?.let {
                    money.plus(it.getMoney())
                }
            }
            val filterProductsByStatus = when (calculateTotal) {
                is CalculateProductsTotal.AllProducts -> FilterProductsByStatus.All
                is CalculateProductsTotal.CompletedProducts -> FilterProductsByStatus.Completed
                is CalculateProductsTotal.ActiveProducts -> FilterProductsByStatus.Active
            }
            CartTotal(money, filterProductsByStatus)
        } else null
    }

    private suspend fun Collection<CartWithProducts>.mapped() = map { prepareCartUseCase(it) }

    private fun Collection<CartWithFilteredProducts>.sorted(
        sort: SortCarts
    ): Collection<CartWithFilteredProducts> {
        return when (sort) {
            is SortCarts.ByCreated -> {
                if (sort.byAscending) {
                    sortedBy { it.created.value }
                } else {
                    sortedByDescending { it.created.value }
                }
            }
            is SortCarts.ByLastModified -> {
                if (sort.byAscending) {
                    sortedBy { it.lastModified.value }
                } else {
                    sortedByDescending { it.lastModified.value }
                }
            }
            is SortCarts.ByName -> {
                if (sort.byAscending) {
                    sortedBy { it.name.lowercase() }
                } else {
                    sortedByDescending { it.name.lowercase() }
                }
            }
            is SortCarts.ByReminder -> {
                if (sort.byAscending) {
                    sortedBy { it.reminder?.time?.value ?: 0L }
                } else {
                    sortedByDescending { it.reminder?.time?.value ?: 0L }
                }
            }
            is SortCarts.ByTotal -> {
                if (sort.byAscending) {
                    sortedBy { it.total?.getMoney()?.toFloat() ?: 0f }
                } else {
                    sortedByDescending { it.total?.getMoney()?.toFloat() ?: 0f }
                }
            }
            SortCarts.DoNotSort -> {
                sortedBy { it.position.value }
            }
        }
    }

    private fun Collection<CartWithFilteredProducts>.grouped(
        group: GroupCartsByStatus
    ): Collection<CartWithFilteredProducts> {
        val partition = partition { it.status == CartStatus.Completed }
        return when (group) {
            is GroupCartsByStatus.CompletedFirst -> {
                partition.first.toMutableList().apply {
                    if (group.displayEmpty) partition.second else {
                        partition.second.filterNot { it.status == CartStatus.Empty }
                    }
                }
            }
            is GroupCartsByStatus.ActiveFirst -> {
                partition.second.toMutableList().apply {
                    if (group.displayEmpty) partition.first else {
                        partition.first.filterNot { it.status == CartStatus.Empty }
                    }
                }
            }
            is GroupCartsByStatus.HideCompleted -> {
                if (group.displayEmpty) partition.second else {
                    partition.second.filterNot { it.status == CartStatus.Empty }
                }
            }
            is GroupCartsByStatus.DoNotGroup -> {
                if (group.displayEmpty) this else filterNot { it.status == CartStatus.Empty }
            }
        }
    }

    private fun Collection<CartWithFilteredProducts>.filteredByPriority(): FilteredCartsByPriority {
        val partition = partition { it.priority == CartPriority.High }
        return FilteredCartsByPriority(partition.first, partition.second)
    }
}