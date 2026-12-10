package ru.sokolovromann.myshopping.feature.dictionary.ui.mapper

import jakarta.inject.Inject
import ru.sokolovromann.myshopping.core.domain.model.SuggestionsView
import ru.sokolovromann.myshopping.core.domain.model.UID
import ru.sokolovromann.myshopping.core.ui.extension.toUiText
import ru.sokolovromann.myshopping.core.ui.model.UiText
import ru.sokolovromann.myshopping.core.ui.model.UiTextBuilder
import ru.sokolovromann.myshopping.feature.dictionary.R
import ru.sokolovromann.myshopping.feature.dictionary.domain.model.Dictionary
import ru.sokolovromann.myshopping.feature.dictionary.ui.model.SuggestionsState
import ru.sokolovromann.myshopping.feature.dictionary.ui.model.UiSuggestion

class SuggestionsStateMapper @Inject constructor() {

    fun toSuggestionsState(dictionary: Dictionary) = SuggestionsState(
        isProgress = false,
        suggestions = createSuggestion(dictionary),
        cells = createCells(dictionary.suggestionsPreferences.view),
        selected = emptySet(),
        sort = dictionary.suggestionsPreferences.sort,
        view = dictionary.suggestionsPreferences.view
    )

    fun toUids(items: List<UiSuggestion>): Set<UID> = items.map { it.uid }.toSet()

    private fun createSuggestion(
        dictionary: Dictionary
    ) = dictionary.suggestionsWithFabrics.map { (suggestion, fabrics) ->
        val fabricsStrings = mutableListOf<UiText>()
        if (fabrics.quantities.isNotEmpty()) {
            fabricsStrings.add(UiText.FromResources(R.string.dictionary_item_quantities))
        }
        if (fabrics.unitPrices.isNotEmpty()) {
            fabricsStrings.add(UiText.FromResources(R.string.dictionary_item_unit_price))
        }
        if (fabrics.discounts.isNotEmpty()) {
            fabricsStrings.add(UiText.FromResources(R.string.dictionary_item_discounts))
        }
        if (fabrics.taxes.isNotEmpty()) {
            fabricsStrings.add(UiText.FromResources(R.string.dictionary_item_taxes))
        }
        if (fabrics.costs.isNotEmpty()) {
            fabricsStrings.add(UiText.FromResources(R.string.dictionary_item_costs))
        }
        if (fabrics.manufacturers.isNotEmpty()) {
            fabricsStrings.add(UiText.FromResources(R.string.dictionary_item_manufacturers))
        }
        if (fabrics.brands.isNotEmpty()) {
            fabricsStrings.add(UiText.FromResources(R.string.dictionary_item_brands))
        }
        if (fabrics.sizes.isNotEmpty()) {
            fabricsStrings.add(UiText.FromResources(R.string.dictionary_item_sizes))
        }
        if (fabrics.colors.isNotEmpty()) {
            fabricsStrings.add(UiText.FromResources(R.string.dictionary_item_colors))
        }
        val builder: UiTextBuilder = if (fabricsStrings.isEmpty()) {
            UiTextBuilder().apply { append(UiText.FromResources(R.string.suggestions_items_no_details)) }
        } else {
            UiTextBuilder(separator = ", ").apply { appendAll(fabricsStrings) }
        }
        UiSuggestion(
            uid = suggestion.uid,
            name = suggestion.name.toUiText(),
            data = builder
        )
    }

    private fun createCells(view: SuggestionsView) = when (view) {
        is SuggestionsView.Grid -> 2
        is SuggestionsView.List -> 1
    }
}