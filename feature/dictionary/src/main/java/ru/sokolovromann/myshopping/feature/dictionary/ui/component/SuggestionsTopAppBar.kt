package ru.sokolovromann.myshopping.feature.dictionary.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import ru.sokolovromann.myshopping.core.domain.model.SortSuggestions
import ru.sokolovromann.myshopping.core.domain.model.SuggestionsView
import ru.sokolovromann.myshopping.core.domain.model.UID
import ru.sokolovromann.myshopping.core.ui.component.DropdownMenuSelectableItem
import ru.sokolovromann.myshopping.core.ui.component.DropdownMenuTitle
import ru.sokolovromann.myshopping.core.ui.component.NavigationTopAppBar
import ru.sokolovromann.myshopping.core.ui.component.SelectedTopAppBar
import ru.sokolovromann.myshopping.feature.dictionary.R

@Composable
fun SuggestionsTopAppBar(
    onNavigationIconClick: () -> Unit,
    sortSuggestions: SortSuggestions,
    onSortSuggestionsSelected: (SortSuggestions) -> Unit,
    suggestionsView: SuggestionsView,
    onSuggestionsViewSelected: (SuggestionsView) -> Unit,
    onDeleteSuggestionsClick: () -> Unit,
    onSelectAllSuggestionsClick: () -> Unit,
    onDeselectAllSuggestionsClick: () -> Unit,
    itemsSelected: Set<UID>
) {
    if (itemsSelected.isEmpty()) {
        SuggestionsNavigationTopAppBar(
            onNavigationIconClick = onNavigationIconClick,
            sortSuggestions = sortSuggestions,
            onSortSuggestionsSelected = onSortSuggestionsSelected,
            suggestionsView = suggestionsView,
            onSuggestionsViewSelected = onSuggestionsViewSelected
        )
    } else {
        SuggestionsSelectModeTopAppBar(
            onDeleteSuggestionsClick = onDeleteSuggestionsClick,
            onSelectAllSuggestionsClick = onSelectAllSuggestionsClick,
            onDeselectAllSuggestionsClick = onDeselectAllSuggestionsClick,
            count = itemsSelected.count()
        )
    }
}

@Composable
private fun SuggestionsNavigationTopAppBar(
    onNavigationIconClick: () -> Unit,
    sortSuggestions: SortSuggestions,
    onSortSuggestionsSelected: (SortSuggestions) -> Unit,
    suggestionsView: SuggestionsView,
    onSuggestionsViewSelected: (SuggestionsView) -> Unit,
) {
    NavigationTopAppBar(
        header = stringResource(R.string.dictionary_header),
        onNavigationIconClick = onNavigationIconClick,
        actions = {
            SuggestionsMenu(
                sortSuggestions = sortSuggestions,
                onSortSuggestionsSelected = onSortSuggestionsSelected,
                suggestionsView = suggestionsView,
                onSuggestionsViewSelected = onSuggestionsViewSelected
            )
        }
    )
}

@Composable
private fun SuggestionsSelectModeTopAppBar(
    onDeleteSuggestionsClick: () -> Unit,
    onSelectAllSuggestionsClick: () -> Unit,
    onDeselectAllSuggestionsClick: () -> Unit,
    count: Int,
) {
    SelectedTopAppBar(
        count = count,
        onCancelClick = onDeselectAllSuggestionsClick,
        actions = {
            IconButton(onClick = onDeleteSuggestionsClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.dictionary_icon_delete_suggestions)
                )
            }
            IconButton(onClick = onSelectAllSuggestionsClick) {
                Icon(
                    imageVector = Icons.Default.SelectAll,
                    contentDescription = stringResource(R.string.dictionary_icon_select_all_suggestions)
                )
            }
        }
    )
}

@Composable
private fun SuggestionsMenu(
    sortSuggestions: SortSuggestions,
    onSortSuggestionsSelected: (SortSuggestions) -> Unit,
    suggestionsView: SuggestionsView,
    onSuggestionsViewSelected: (SuggestionsView) -> Unit
) {
    var suggestionsExpanded by rememberSaveable { mutableStateOf(false) }
    var sortExpanded by rememberSaveable { mutableStateOf(false) }
    var viewExpanded by rememberSaveable { mutableStateOf(false) }
    IconButton(
        onClick = { suggestionsExpanded = true }
    ) {
        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = null
        )
        DropdownMenu(
            expanded = suggestionsExpanded,
            onDismissRequest = { suggestionsExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.suggestions_text_sort)) },
                trailingIcon = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
                onClick = {
                    suggestionsExpanded = false
                    sortExpanded = true
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.suggestions_text_view)) },
                trailingIcon = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
                onClick = {
                    suggestionsExpanded = false
                    viewExpanded = true
                }
            )
        }
        SortMenu(
            expanded = sortExpanded,
            data = sortSuggestions,
            onSelected = { newSort ->
                sortExpanded = false
                newSort?.let { onSortSuggestionsSelected(it) }
            }
        )
        ViewMenu(
            expanded = viewExpanded,
            data = suggestionsView,
            onSelected = { newView ->
                viewExpanded = false
                newView?.let { onSuggestionsViewSelected(it) }
            }
        )
    }
}

@Composable
private fun SortMenu(
    expanded: Boolean,
    data: SortSuggestions,
    onSelected: (SortSuggestions?) -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { onSelected(null) }
    ) {
        DropdownMenuTitle(stringResource(R.string.suggestions_text_sort))
        DropdownMenuSelectableItem(
            text = stringResource(R.string.suggestions_text_sort_by_name),
            selected = data is SortSuggestions.ByName,
            onClick = {
                val sort = SortSuggestions.ByName(data.isByAscending())
                onSelected(sort)
            }
        )
        DropdownMenuSelectableItem(
            text = stringResource(R.string.suggestions_text_sort_by_popularity),
            selected = data is SortSuggestions.ByPopularity,
            onClick = {
                val sort = SortSuggestions.ByPopularity(data.isByAscending())
                onSelected(sort)
            }
        )
        HorizontalDivider()
        DropdownMenuSelectableItem(
            text = stringResource(R.string.suggestions_text_sort_by_ascending),
            selected = data.isByAscending(),
            onClick = {
                val sort = when (data) {
                    is SortSuggestions.ByName -> SortSuggestions.ByName(byAscending = true)
                    is SortSuggestions.ByPopularity -> SortSuggestions.ByPopularity(byAscending = true)
                }
                onSelected(sort)
            }
        )
        DropdownMenuSelectableItem(
            text = stringResource(R.string.suggestions_text_sort_by_descending),
            selected = data.isByDescending(),
            onClick = {
                val sort = when (data) {
                    is SortSuggestions.ByName -> SortSuggestions.ByName(byAscending = false)
                    is SortSuggestions.ByPopularity -> SortSuggestions.ByPopularity(byAscending = false)
                }
                onSelected(sort)
            }
        )
    }
}

@Composable
private fun ViewMenu(
    expanded: Boolean,
    data: SuggestionsView,
    onSelected: (SuggestionsView?) -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { onSelected(null) }
    ) {
        DropdownMenuTitle(stringResource(R.string.suggestions_text_view))
        DropdownMenuSelectableItem(
            text = stringResource(R.string.suggestions_text_view_list),
            selected = data is SuggestionsView.List,
            onClick = {
                val view = SuggestionsView.List(data.getFieldsDisplayMode())
                onSelected(view)
            }
        )
        DropdownMenuSelectableItem(
            text = stringResource(R.string.suggestions_text_view_grid),
            selected = data is SuggestionsView.Grid,
            onClick = {
                val view = SuggestionsView.Grid(data.getFieldsDisplayMode())
                onSelected(view)
            }
        )
    }
}