package ru.sokolovromann.myshopping.feature.carts.domain.usecase

import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import ru.sokolovromann.myshopping.core.domain.di.IoDispatcher
import ru.sokolovromann.myshopping.core.domain.model.CartWithProducts
import ru.sokolovromann.myshopping.core.domain.model.CartsPreferences
import ru.sokolovromann.myshopping.core.domain.model.GroupProductsByStatus
import ru.sokolovromann.myshopping.core.domain.model.Product
import ru.sokolovromann.myshopping.core.domain.model.ProductPriority
import ru.sokolovromann.myshopping.core.domain.model.ProductStatus
import ru.sokolovromann.myshopping.core.domain.model.ProductsPreferences
import ru.sokolovromann.myshopping.core.domain.model.SortProducts
import ru.sokolovromann.myshopping.core.domain.repository.CartsPreferencesRepository
import ru.sokolovromann.myshopping.core.domain.repository.ProductsPreferencesRepository
import ru.sokolovromann.myshopping.feature.carts.domain.model.CartStatus
import ru.sokolovromann.myshopping.feature.carts.domain.model.CartWithFilteredProducts
import ru.sokolovromann.myshopping.feature.carts.domain.model.FilteredProductsByPriority

class PrepareCartUseCase @Inject constructor(
    private val cartsPreferencesRepository: CartsPreferencesRepository,
    private val productsPreferencesRepository: ProductsPreferencesRepository,
    private val calculateProductsTotalUseCase: CalculateProductsTotalUseCase,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {

    private var cartsPref: CartsPreferences? = null
    private var productsPref: ProductsPreferences? = null

    suspend operator fun invoke(cartWithProducts: CartWithProducts): CartWithFilteredProducts {
        val cart = cartWithProducts.cart
        val products = cartWithProducts.products
        return CartWithFilteredProducts(
            uid = cart.uid,
            directory = cart.directory,
            position = cart.position,
            created = cart.created,
            lastModified = cart.lastModified,
            status = products.getStatus(),
            priority = cart.priority,
            name = cart.name,
            reminder = cart.reminder,
            discount = cart.discount,
            total = calculateProductsTotalUseCase(
                cartWithProducts,
                getCartsPreferences().calculateProductsTotal
            ),
            budget = cart.budget,
            note = cart.note,
            sortProducts = cart.sortProducts,
            groupProductsByStatus = cart.groupProductsByStatus,
            filteredProductsByPriority = products
                .sorted(cart.sortProducts ?: getProductsPreferences().sort)
                .groupedByStatus(cart.groupProductsByStatus ?: getProductsPreferences().groupByStatus)
                .filteredByPriority()
        )
    }

    private fun Collection<Product>.getStatus(): CartStatus {
        if (isEmpty()) return CartStatus.Empty

        val active = find { it.status == ProductStatus.Active }
        return if (active == null) CartStatus.Completed else CartStatus.Active
    }

    private fun Collection<Product>.sorted(sort: SortProducts): Collection<Product> {
        return when (sort) {
            is SortProducts.ByCreated -> {
                if (sort.byAscending) {
                    sortedBy { it.created.value }
                } else {
                    sortedByDescending { it.created.value }
                }
            }
            is SortProducts.ByLastModified -> {
                if (sort.byAscending) {
                    sortedBy { it.lastModified.value }
                } else {
                    sortedByDescending { it.lastModified.value }
                }
            }
            is SortProducts.ByName -> {
                if (sort.byAscending) {
                    sortedBy { it.name.lowercase() }
                } else {
                    sortedByDescending { it.name.lowercase() }
                }
            }
            is SortProducts.ByCost -> {
                if (sort.byAscending) {
                    sortedBy { it.cost?.toFloat() ?: 0f }
                } else {
                    sortedByDescending { it.cost?.toFloat() ?: 0f }
                }
            }
            SortProducts.DoNotSort -> {
                sortedBy { it.position.value }
            }
        }
    }

    private fun Collection<Product>.groupedByStatus(group: GroupProductsByStatus): Collection<Product> {
        val partition = partition { it.status == ProductStatus.Completed }
        return when (group) {
            GroupProductsByStatus.CompletedFirst -> {
                partition.first.toMutableList().apply {
                    partition.second
                }
            }
            GroupProductsByStatus.ActiveFirst -> {
                partition.second.toMutableList().apply {
                    partition.first
                }
            }
            GroupProductsByStatus.HideCompleted -> {
                partition.second
            }
            GroupProductsByStatus.DoNotGroup -> {
                this
            }
        }
    }

    private fun Collection<Product>.filteredByPriority(): FilteredProductsByPriority {
        val partition = partition { it.priority == ProductPriority.High }
        return FilteredProductsByPriority(partition.first, partition.second)
    }

    private suspend fun getCartsPreferences() = withContext(ioDispatcher) {
        cartsPref ?: cartsPreferencesRepository.observeCartsPreferences().first()
    }

    private suspend fun getProductsPreferences() = withContext(ioDispatcher) {
        productsPref ?: productsPreferencesRepository.observeProductsPreferences().first()
    }
}