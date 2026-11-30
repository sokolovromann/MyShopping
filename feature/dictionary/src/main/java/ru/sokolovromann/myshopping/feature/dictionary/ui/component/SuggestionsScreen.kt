package ru.sokolovromann.myshopping.feature.dictionary.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import ru.sokolovromann.myshopping.core.domain.model.SortSuggestions
import ru.sokolovromann.myshopping.core.domain.model.SuggestionsView
import ru.sokolovromann.myshopping.core.domain.model.UID
import ru.sokolovromann.myshopping.core.ui.component.NavigationDrawer
import ru.sokolovromann.myshopping.core.ui.component.SimpleScaffold
import ru.sokolovromann.myshopping.core.ui.component.isCloseableNavigationDrawer
import ru.sokolovromann.myshopping.core.ui.component.rememberDefaultDrawerState
import ru.sokolovromann.myshopping.core.ui.model.NavigationItem
import ru.sokolovromann.myshopping.feature.dictionary.ui.model.SuggestionsState
import ru.sokolovromann.myshopping.feature.dictionary.ui.viewmodel.SuggestionsViewModel

@Composable
fun SuggestionsScreen(suggestionsViewModel: SuggestionsViewModel = hiltViewModel()) {
    val suggestionsState by suggestionsViewModel.suggestionsState.collectAsStateWithLifecycle()
    SuggestionsScreenImpl(
        onNavigationItemSelected = { suggestionsViewModel.onNavigationItemSelected(it) },
        onBackClick = { suggestionsViewModel.onBackClick() },
        onSortSuggestionsSelected = { suggestionsViewModel.onSortSuggestionsSelected(it) },
        onSuggestionsViewSelected = { suggestionsViewModel.onSuggestionsViewSelected(it) },
        onAddSuggestionClick = { suggestionsViewModel.onAddSuggestionClick() },
        onDeleteSuggestionsClick = { suggestionsViewModel.onDeleteSuggestionsClick() },
        onSelectAllSuggestionsClick = { suggestionsViewModel.onSelectAllSuggestionsClick() },
        onDeselectAllSuggestionsClick = { suggestionsViewModel.onDeselectAllSuggestionsClick() },
        onSuggestionItemClick = { suggestionsViewModel.onSuggestionItemClick(it) },
        onSuggestionItemLongClick = { suggestionsViewModel.onSuggestionItemLongClick(it) },
        suggestionsState = suggestionsState
    )
}

@Composable
fun SuggestionsScreenImpl(
    onNavigationItemSelected: (NavigationItem) -> Unit,
    onBackClick: () -> Unit,
    onSortSuggestionsSelected: (SortSuggestions) -> Unit,
    onSuggestionsViewSelected: (SuggestionsView) -> Unit,
    onAddSuggestionClick: () -> Unit,
    onDeleteSuggestionsClick: () -> Unit,
    onSelectAllSuggestionsClick: () -> Unit,
    onDeselectAllSuggestionsClick: () -> Unit,
    onSuggestionItemClick: (UID) -> Unit,
    onSuggestionItemLongClick: (UID) -> Unit,
    suggestionsState: SuggestionsState
) {
    val drawerState = rememberDefaultDrawerState()
    val isCloseableNavigationDrawer = isCloseableNavigationDrawer()
    val scope = rememberCoroutineScope()
    fun openDrawer() = scope.launch { drawerState.open() }
    fun closeDrawer() = scope.launch { drawerState.close() }

    NavigationDrawer(
        drawerState = drawerState,
        initialItem = NavigationItem.Suggestions,
        onItemClick = {
            if (isCloseableNavigationDrawer) closeDrawer()
            onNavigationItemSelected(it)
        }
    ) {
        SimpleScaffold(
            topBar = {
                SuggestionsTopAppBar(
                    onNavigationIconClick = { openDrawer() },
                    onDeleteSuggestionsClick = onDeleteSuggestionsClick,
                    onSelectAllSuggestionsClick = onSelectAllSuggestionsClick,
                    onDeselectAllSuggestionsClick = onDeselectAllSuggestionsClick,
                    itemsSelected = suggestionsState.selected
                )
            },
            bottomBar = {
                SuggestionsBottomAppBar(
                    sortSuggestions = suggestionsState.sort,
                    onSortSuggestionsSelected = onSortSuggestionsSelected,
                    suggestionsView = suggestionsState.view,
                    onSuggestionsViewSelected = onSuggestionsViewSelected,
                    onAddSuggestionClick = onAddSuggestionClick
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
                SuggestionsContent(
                    onItemClick = onSuggestionItemClick,
                    onItemLongClick = onSuggestionItemLongClick,
                    onItemMoving = { onDeselectAllSuggestionsClick() },
                    suggestionsState = suggestionsState
                )
            }
        )
    }
}