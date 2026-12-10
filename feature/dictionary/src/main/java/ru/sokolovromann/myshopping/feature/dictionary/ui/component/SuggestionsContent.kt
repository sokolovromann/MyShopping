package ru.sokolovromann.myshopping.feature.dictionary.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.sokolovromann.myshopping.core.domain.model.UID
import ru.sokolovromann.myshopping.core.ui.component.LoadingContent
import ru.sokolovromann.myshopping.core.ui.component.NotFoundContent
import ru.sokolovromann.myshopping.core.ui.component.ReorderableVerticalGrid
import ru.sokolovromann.myshopping.core.ui.component.SelectableGridCard
import ru.sokolovromann.myshopping.core.ui.component.SelectableGridItem
import ru.sokolovromann.myshopping.core.ui.model.UiText
import ru.sokolovromann.myshopping.feature.dictionary.R
import ru.sokolovromann.myshopping.feature.dictionary.ui.model.SuggestionsState
import ru.sokolovromann.myshopping.feature.dictionary.ui.model.UiSuggestion

@Composable
fun SuggestionsContent(
    onItemClick: (UID) -> Unit,
    onItemLongClick: (UID) -> Unit,
    onItemMoving: (UID) -> Unit,
    suggestionsState: SuggestionsState
) {
    if (suggestionsState.isProgress) {
        LoadingContent()
    } else {
        if (suggestionsState.suggestions.isEmpty()) {
            NotFoundContent(
                text = UiText.FromResources(R.string.dictionary_text_suggestions_not_found)
            )
        } else {
            var isMovingUid: UID? by rememberSaveable { mutableStateOf(null) }
            val contentPadding = if (suggestionsState.cells > 1) 16.dp else 0.dp
            val itemPadding = if (suggestionsState.cells > 1) 12.dp else 0.dp
            ReorderableVerticalGrid(
                columns = StaggeredGridCells.Fixed(suggestionsState.cells),
                items = suggestionsState.suggestions,
                key = { it.uid.value },
                onOrderChanged = { isMovingUid = null },
                onItemClick = { onItemClick(it.uid) },
                onItemLongClick = { onItemLongClick(it.uid) },
                onItemMoving = {
                    onItemMoving(it.uid)
                    isMovingUid = it.uid
                },
                isDraggable = { false },
                contentPadding = PaddingValues(contentPadding),
                itemPadding = itemPadding
            ) { item, _, itemModifier ->
                val isSelected = suggestionsState.selected
                    .contains(item.uid) || isMovingUid == item.uid
                if (suggestionsState.cells > 1) {
                    SelectableGridCard(
                        modifier = itemModifier,
                        isSelected = isSelected,
                        content = { SuggestionItemContent(item) }
                    )
                } else {
                    Column {
                        SelectableGridItem(
                            modifier = itemModifier,
                            isSelected = isSelected,
                            content = { SuggestionItemContent(item) }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionItemContent(
    item: UiSuggestion
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = item.name.asCompose(),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.size(4.dp))
        if (item.fabrics.isEmpty()) {
            Text(
                text = stringResource(R.string.suggestions_items_no_details),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            item.fabrics.forEach {
                Text(
                    text = "${it.key.asCompose()}${it.value}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}