package ru.sokolovromann.myshopping.core.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.sokolovromann.myshopping.core.domain.model.CalculateProductsTotal
import ru.sokolovromann.myshopping.core.domain.model.CartsPreferences
import ru.sokolovromann.myshopping.core.domain.model.CartsView
import ru.sokolovromann.myshopping.core.domain.model.GroupCartsByStatus
import ru.sokolovromann.myshopping.core.domain.model.SortCarts

interface CartsPreferencesRepository {

    fun observeCartsPreferences(): Flow<CartsPreferences>

    suspend fun updateCartsPreferences(preferences: CartsPreferences)

    suspend fun updateCartsView(view: CartsView)

    suspend fun updateSortCarts(sort: SortCarts)

    suspend fun updateGroupCartsByStatus(group: GroupCartsByStatus)

    suspend fun updateCalculateTotal(calculateTotal: CalculateProductsTotal)
}