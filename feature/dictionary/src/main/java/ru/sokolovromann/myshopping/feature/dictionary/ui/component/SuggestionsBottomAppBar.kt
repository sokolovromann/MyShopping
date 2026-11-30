package ru.sokolovromann.myshopping.feature.dictionary.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import ru.sokolovromann.myshopping.core.domain.model.SortSuggestions
import ru.sokolovromann.myshopping.core.domain.model.SuggestionsView
import ru.sokolovromann.myshopping.core.ui.component.DropdownMenuSelectableItem
import ru.sokolovromann.myshopping.core.ui.component.DropdownMenuTitle
import ru.sokolovromann.myshopping.feature.dictionary.R

@Composable
fun SuggestionsBottomAppBar(
    sortSuggestions: SortSuggestions,
    onSortSuggestionsSelected: (SortSuggestions) -> Unit,
    suggestionsView: SuggestionsView,
    onSuggestionsViewSelected: (SuggestionsView) -> Unit,
    onAddSuggestionClick: () -> Unit
) {
    BottomAppBar(
        actions = {
            SortButton(sortSuggestions, onSortSuggestionsSelected)
            ViewButton(suggestionsView, onSuggestionsViewSelected)
        },
        floatingActionButton = {
            SuggestionsFab { onAddSuggestionClick() }
        }
    )
}

@Composable
private fun SortButton(
    data: SortSuggestions,
    onSelected: (SortSuggestions) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    IconButton(
        onClick = { expanded = true }
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Sort,
            contentDescription = null
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuTitle(stringResource(R.string.suggestions_text_sort))
            DropdownMenuSelectableItem(
                text = stringResource(R.string.suggestions_text_sort_by_name),
                selected = data is SortSuggestions.ByName,
                onClick = {
                    val sort = SortSuggestions.ByName(data.isByAscending())
                    onSelected(sort)
                    expanded = false
                }
            )
            DropdownMenuSelectableItem(
                text = stringResource(R.string.suggestions_text_sort_by_popularity),
                selected = data is SortSuggestions.ByPopularity,
                onClick = {
                    val sort = SortSuggestions.ByPopularity(data.isByAscending())
                    onSelected(sort)
                    expanded = false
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
                    expanded = false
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
                    expanded = false
                }
            )
        }
    }
}

@Composable
private fun ViewButton(
    data: SuggestionsView,
    onSelected: (SuggestionsView) -> Unit
) {
    IconButton(
        onClick = {
            when (data) {
                is SuggestionsView.Grid -> onSelected(SuggestionsView.List(data.displayMode))
                is SuggestionsView.List -> onSelected(SuggestionsView.Grid(data.displayMode))
            }
        }
    ) {
        val image = when (data) {
            is SuggestionsView.Grid -> Icons.AutoMirrored.Filled.ViewList
            is SuggestionsView.List -> Icons.Default.GridView
        }
        Icon(
            imageVector = image,
            contentDescription = null
        )
    }
}