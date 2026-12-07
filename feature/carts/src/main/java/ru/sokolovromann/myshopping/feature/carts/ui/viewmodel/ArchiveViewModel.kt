package ru.sokolovromann.myshopping.feature.carts.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.sokolovromann.myshopping.core.domain.di.MainDispatcher
import ru.sokolovromann.myshopping.core.domain.model.CartDirectory
import ru.sokolovromann.myshopping.core.domain.model.UID
import ru.sokolovromann.myshopping.core.navigation.Navigator
import ru.sokolovromann.myshopping.core.navigation.Screen
import ru.sokolovromann.myshopping.core.ui.model.NavigationItem
import ru.sokolovromann.myshopping.feature.carts.domain.usecase.ObservePurchasesUseCase
import ru.sokolovromann.myshopping.feature.carts.ui.mapper.ArchiveStateMapper
import ru.sokolovromann.myshopping.feature.carts.ui.model.ArchiveState

@HiltViewModel
class ArchiveViewModel @Inject constructor(
    private val observePurchasesUseCase: ObservePurchasesUseCase,
    private val archiveStateMapper: ArchiveStateMapper,
    private val navigator: Navigator,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _archiveState: MutableStateFlow<ArchiveState> = MutableStateFlow(ArchiveState())
    val archiveState: StateFlow<ArchiveState> = _archiveState

    init { onInit() }

    fun onNavigationItemSelected(navigationItem: NavigationItem) = when (navigationItem) {
        NavigationItem.Purchases -> navigator.navigateTo(Screen.Purchases)
        NavigationItem.Archive -> {}
        NavigationItem.Trash -> navigator.navigateTo(Screen.Trash)
        NavigationItem.Suggestions -> navigator.navigateTo(Screen.Suggestions)
        NavigationItem.Settings -> navigator.navigateTo(Screen.Settings)
        NavigationItem.About -> navigator.navigateTo(Screen.About)
    }

    fun onBackClick() {
        val oldState = _archiveState.value
        if (oldState.selected.isEmpty()) {
            navigator.finish()
        } else {
            val newState = oldState.copy(selected = emptySet())
            _archiveState.tryEmit(newState)
        }
    }

    fun onCartItemClick(uid: UID) {
        val oldState = _archiveState.value
        if (oldState.selected.isNotEmpty()) {
            val newItemSelected = oldState.selected.toMutableSet().apply {
                if (contains(uid)) remove(uid) else add(uid)
            }
            val newState = oldState.copy(selected = newItemSelected)
            _archiveState.tryEmit(newState)
        }
    }

    fun onCartItemLongClick(uid: UID) {
        val oldState = _archiveState.value
        if (oldState.selected.isEmpty()) {
            val itemSelected = setOf(uid)
            val newState = oldState.copy(selected = itemSelected)
            _archiveState.tryEmit(newState)
        } else { onCartItemClick(uid) }
    }

    private fun onInit() = viewModelScope.launch {
        observePurchasesUseCase(CartDirectory.Archived)
            .onStart {
                withContext(mainDispatcher) {
                    val state = ArchiveState(isLoading = true)
                    _archiveState.tryEmit(state)
                }
            }
            .filter { purchases ->
                val carts = purchases.filteredCartsByPriority
                val period = archiveState.value.archivePeriod
                carts.high.any { it.lastModified.value >= period.toStartMillis() } ||
                        carts.medium.any { it.lastModified.value >= period.toStartMillis() }
            }
            .collect { purchases ->
                withContext(mainDispatcher) {
                    val state = archiveStateMapper.toArchiveState(purchases)
                    _archiveState.tryEmit(state)
                }
            }
    }
}