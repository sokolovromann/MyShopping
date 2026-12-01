package ru.sokolovromann.myshopping.feature.dictionary.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import ru.sokolovromann.myshopping.core.domain.model.UID
import ru.sokolovromann.myshopping.core.ui.component.ErrorSupportingText
import ru.sokolovromann.myshopping.core.ui.model.UiText
import ru.sokolovromann.myshopping.feature.dictionary.R
import ru.sokolovromann.myshopping.feature.dictionary.ui.model.AddEditSuggestionState
import ru.sokolovromann.myshopping.feature.dictionary.ui.model.UiFabric
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AddEditSuggestionContent(
    onSuggestionNameChange: (TextFieldValue) -> Unit,
    onDoneClick: () -> Unit,
    onDeleteFabricClick: (UID) -> Unit,
    addEditSuggestionState: AddEditSuggestionState
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        NameTextField(
            onChange = onSuggestionNameChange,
            onDoneClick = onDoneClick,
            name = addEditSuggestionState.name,
            isNameError = addEditSuggestionState.isNameError,
            showKeyboard = addEditSuggestionState.showKeyboard
        )
        addEditSuggestionState.fabrics.forEach { (text, fabrics) ->
            FabricsSurface(
                onDeleteClick = onDeleteFabricClick,
                text = text,
                fabrics = fabrics
            )
        }
    }
}

@Composable
private fun NameTextField(
    onChange: (TextFieldValue) -> Unit,
    onDoneClick: () -> Unit,
    name: TextFieldValue,
    isNameError: Boolean,
    showKeyboard: Boolean
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(key1 = showKeyboard) {
        if (showKeyboard) {
            delay(100.milliseconds)
            focusRequester.requestFocus()
        }
    }

    OutlinedTextField(
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        value = name,
        onValueChange = onChange,
        label = {
            Text(stringResource(R.string.add_edit_suggestion_label_name))
        },
        isError = isNameError,
        supportingText = {
            if (isNameError) {
                ErrorSupportingText(stringResource(R.string.add_edit_suggestion_supporting_text_name_error))
            }
        },
        keyboardOptions = KeyboardOptions.Default.copy(
            capitalization = KeyboardCapitalization.Sentences,
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDoneClick() }
        ),
        singleLine = true
    )
}

@Composable
private fun FabricsSurface(
    onDeleteClick: (UID) -> Unit,
    text: UiText,
    fabrics: List<UiFabric>
) {
    if (fabrics.isEmpty()) return

    val scrollState = rememberScrollState()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 8.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text.asCompose())
            Spacer(Modifier.size(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                content = {
                    fabrics.forEach { fabric ->
                        FabricInputChip(onDeleteClick, fabric)
                    }
                }
            )
        }
    }
}

@Composable
private fun FabricInputChip(
    onDeleteClick: (UID) -> Unit,
    fabric: UiFabric
) {
    InputChip(
        selected = false,
        onClick = {},
        label = { Text(fabric.text) },
        trailingIcon = {
            IconButton(
                onClick = { onDeleteClick(fabric.uid) },
                modifier = Modifier.size(InputChipDefaults.IconSize)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        },
        colors = InputChipDefaults.inputChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            labelColor = MaterialTheme.colorScheme.onSurface,
            trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    )
    Spacer(Modifier.size(4.dp))
}