package ru.sokolovromann.myshopping.feature.carts.ui.model

import androidx.compose.runtime.Immutable
import ru.sokolovromann.myshopping.core.domain.model.CalculateProductsTotal
import ru.sokolovromann.myshopping.core.domain.model.CartsView
import ru.sokolovromann.myshopping.core.domain.model.GroupCartsByStatus
import ru.sokolovromann.myshopping.core.domain.model.SortCarts
import ru.sokolovromann.myshopping.core.domain.model.SwipeCart
import ru.sokolovromann.myshopping.core.domain.model.UID
import ru.sokolovromann.myshopping.core.domain.model.UserPreferencesDefaults
import ru.sokolovromann.myshopping.core.ui.model.UiText
import ru.sokolovromann.myshopping.feature.carts.domain.model.PurchasesStatus

@Immutable
data class ArchiveState(
    val isLoading: Boolean = true,
    val archivePeriod: ArchivePeriod = ArchivePeriod.Last1Month,
    val purchasesStatus: PurchasesStatus = PurchasesStatus.NotFound,
    val pinnedCarts: List<UiArchivedCart> = emptyList(),
    val otherCarts: List<UiArchivedCart> = emptyList(),
    val cells: Int = 1,
    val selected: Set<UID> = emptySet(),
    val total: UiText? = null,
    val calculateTotal: CalculateProductsTotal = UserPreferencesDefaults.Carts.calculateProductsTotal,
    val sort: SortCarts = UserPreferencesDefaults.Carts.sort,
    val view: CartsView = UserPreferencesDefaults.Carts.view,
    val group: GroupCartsByStatus = UserPreferencesDefaults.Carts.groupByStatus,
    val swipeLeft: SwipeCart.Left = UserPreferencesDefaults.Carts.swipeLeft,
    val swipeRight: SwipeCart.Right = UserPreferencesDefaults.Carts.swipeRight
)