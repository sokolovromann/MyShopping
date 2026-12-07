package ru.sokolovromann.myshopping.feature.carts.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ru.sokolovromann.myshopping.core.ui.component.NavigationTopAppBar
import ru.sokolovromann.myshopping.feature.carts.R

@Composable
fun ArchiveTopAppBar(
    onNavigationIconClick: () -> Unit
) {
    ArchiveNavigationTopAppBar(onNavigationIconClick)
}

@Composable
private fun ArchiveNavigationTopAppBar(
    onNavigationIconClick: () -> Unit
) {
    NavigationTopAppBar(
        header = stringResource(R.string.archive_header),
        onNavigationIconClick = onNavigationIconClick
    )
}