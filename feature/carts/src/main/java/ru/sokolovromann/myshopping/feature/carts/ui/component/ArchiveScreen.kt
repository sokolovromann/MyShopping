package ru.sokolovromann.myshopping.feature.carts.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import ru.sokolovromann.myshopping.core.domain.model.UID
import ru.sokolovromann.myshopping.core.ui.component.NavigationDrawer
import ru.sokolovromann.myshopping.core.ui.component.SimpleScaffold
import ru.sokolovromann.myshopping.core.ui.component.isCloseableNavigationDrawer
import ru.sokolovromann.myshopping.core.ui.component.rememberDefaultDrawerState
import ru.sokolovromann.myshopping.core.ui.model.NavigationItem
import ru.sokolovromann.myshopping.feature.carts.ui.model.ArchiveState
import ru.sokolovromann.myshopping.feature.carts.ui.viewmodel.ArchiveViewModel

@Composable
fun ArchiveScreen(archiveViewModel: ArchiveViewModel = hiltViewModel()) {
    val archiveState by archiveViewModel.archiveState.collectAsStateWithLifecycle()
    ArchiveScreenImpl(
        onNavigationItemSelected = { archiveViewModel.onNavigationItemSelected(it) },
        onBackClick = { archiveViewModel.onBackClick() },
        onCartItemClick = { archiveViewModel.onCartItemClick(it) },
        onCartItemLongClick = { archiveViewModel.onCartItemLongClick(it) },
        archiveState = archiveState
    )
}

@Composable
private fun ArchiveScreenImpl(
    onNavigationItemSelected: (NavigationItem) -> Unit,
    onBackClick: () -> Unit,
    onCartItemClick: (UID) -> Unit,
    onCartItemLongClick: (UID) -> Unit,
    archiveState: ArchiveState
) {
    val drawerState = rememberDefaultDrawerState()
    val isCloseableNavigationDrawer = isCloseableNavigationDrawer()
    val scope = rememberCoroutineScope()
    fun openDrawer() = scope.launch { drawerState.open() }
    fun closeDrawer() = scope.launch { drawerState.close() }

    NavigationDrawer(
        drawerState = drawerState,
        initialItem = NavigationItem.Purchases,
        onItemClick = {
            if (isCloseableNavigationDrawer) closeDrawer()
            onNavigationItemSelected(it)
        }
    ) {
        SimpleScaffold(
            topBar = {
                ArchiveTopAppBar(
                    onNavigationIconClick = { openDrawer() }
                )
            },
            onBackClick = {
                if (isCloseableNavigationDrawer && drawerState.isOpen) {
                    closeDrawer()
                } else {
                    onBackClick()
                }
            },
            content = {
                ArchiveContent(
                    onItemClick = onCartItemClick,
                    onItemLongClick = onCartItemLongClick,
                    archiveState = archiveState
                )
            }
        )
    }
}