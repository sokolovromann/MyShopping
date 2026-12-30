package ru.sokolovromann.myshopping.core.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import ru.sokolovromann.myshopping.core.ui.R

@Composable
fun AddIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = Icons.Default.Add,
        contentDescription = stringResource(R.string.core_add),
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun CancelIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = Icons.Default.Cancel,
        contentDescription = stringResource(R.string.core_cancel),
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun DeleteIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = Icons.Default.Delete,
        contentDescription = stringResource(R.string.core_delete),
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun MoreMenuIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = Icons.Default.MoreVert,
        contentDescription = stringResource(R.string.core_more_menu),
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun MoreItemMenuIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = Icons.Default.ChevronRight,
        contentDescription = null,
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun NavigationMenuIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = Icons.Default.Menu,
        contentDescription = stringResource(R.string.core_navigation_menu),
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun SearchIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = Icons.Default.Search,
        contentDescription = stringResource(R.string.core_search),
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun SelectAllIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = Icons.Default.SelectAll,
        contentDescription = stringResource(R.string.core_select_all),
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun SelectedItemRightIcon() {
    Icon(
        imageVector = Icons.Filled.Check,
        contentDescription = stringResource(R.string.text_selected),
        tint = MaterialTheme.colorScheme.primary
    )
}