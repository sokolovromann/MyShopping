package ru.sokolovromann.myshopping.core.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.sokolovromann.myshopping.core.ui.utils.getWindowSize
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyStaggeredGridState

@Composable
fun <T> ReorderableVerticalGrid(
    columns: StaggeredGridCells,
    items: List<T>,
    key: (T) -> Any,
    onOrderChanged: (List<T>) -> Unit,
    modifier: Modifier = Modifier,
    onItemClick: ((T) -> Unit)? = null,
    onItemLongClick: ((T) -> Unit)? = null,
    onItemMoving: (T) -> Unit = {},
    span: ((T) -> StaggeredGridItemSpan)? = null,
    isDraggable: (T) -> Boolean = { true },
    contentPadding: PaddingValues = PaddingValues(16.dp),
    itemPadding: Dp = 12.dp,
    itemContent: @Composable (item: T, isDragging: Boolean, itemModifier: Modifier) -> Unit
) {
    var localItems by remember(items) { mutableStateOf(items) }
    val gridState = rememberLazyStaggeredGridState()
    val haptic = LocalHapticFeedback.current

    val reorderableState = rememberReorderableLazyStaggeredGridState(gridState) { from, to ->
        if (!isDraggable(localItems[to.index])) return@rememberReorderableLazyStaggeredGridState

        onItemMoving(localItems[from.index])
        localItems = localItems.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    LazyVerticalStaggeredGrid(
        modifier = Modifier
            .fillMaxSize()
            .then(modifier),
        columns = columns,
        state = gridState,
        contentPadding = contentPadding,
        verticalItemSpacing = itemPadding,
        horizontalArrangement = Arrangement.spacedBy(itemPadding)
    ) {
        items(
            items = localItems,
            key = key,
            span = span
        ) { item ->
            if (isDraggable(item)) {
                ReorderableItem(
                    state = reorderableState,
                    key = key(item)
                ) { isDragging ->
                    val clickableModifier = if (onItemClick != null) {
                        Modifier.clickable(onClick = { onItemClick(item) })
                    } else { Modifier }
                    val itemModifier = clickableModifier
                        .longPressDraggableHandle(
                            onDragStarted = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onItemLongClick?.let { it(item) }
                            },
                            onDragStopped = {
                                if (localItems != items) {
                                    onOrderChanged(localItems)
                                }
                            }
                        )
                    itemContent(item, isDragging, itemModifier)
                }
            } else {
                val onLongClick = if (onItemLongClick != null) {
                    { onItemLongClick(item) }
                } else null
                val itemModifier = if (onItemClick != null) {
                    Modifier.combinedClickable(
                        onClick = { onItemClick(item) },
                        onLongClick = onLongClick
                    )
                } else { Modifier }
                itemContent(item, false, itemModifier)
            }
        }
    }
}

@Composable
fun GridHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp)
            .then(modifier),
        text = text,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelLarge
    )
}

@Composable
fun GridItem(
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    GridCardImpl(
        modifier = modifier,
        shape = RectangleShape,
        border = null,
        content = content
    )
}

@Composable
fun SelectableGridItem(
    modifier: Modifier,
    isSelected: Boolean,
    content: @Composable () -> Unit
) {
    val shape = RectangleShape
    val color by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        label = "CardBackgroundAnimation"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        label = "ContentColorAnimation"
    )
    val tonalElevation = if (isSelected) 0.dp else 1.dp
    GridCardImpl(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        border = null,
        content = content
    )
}

@Composable
fun GridCard(
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    GridCardImpl(
        modifier = modifier,
        content = content
    )
}

@Composable
fun SelectableGridCard(
    modifier: Modifier,
    isSelected: Boolean,
    content: @Composable () -> Unit
) {
    val shape = MaterialTheme.shapes.medium
    val color by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "CardBackgroundAnimation"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        label = "ContentColorAnimation"
    )
    val tonalElevation = if (isSelected) 0.dp else 1.dp
    val border = if (isSelected) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }
    GridCardImpl(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        border = border,
        content = content
    )
}

@Composable
private fun GridCardImpl(
    modifier: Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    tonalElevation: Dp = 1.dp,
    border: BorderStroke? = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(modifier),
        shape = shape,
        color = color,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        border = border,
        content = content
    )
}

@Composable
fun SimpleVerticalGrid(
    modifier: Modifier = Modifier,
    cells: Int = getDefaultGridCells(),
    state: LazyStaggeredGridState = rememberLazyStaggeredGridState(),
    itemSpacingEnabled: Boolean = true,
    contentPadding: Dp = createContentPadding(itemSpacingEnabled),
    itemSpacing: Dp = createItemSpacing(itemSpacingEnabled),
    flingBehavior: FlingBehavior = ScrollableDefaults.flingBehavior(),
    content: LazyStaggeredGridScope.() -> Unit
) {
    LazyVerticalStaggeredGrid(
        modifier = modifier,
        columns = StaggeredGridCells.Fixed(cells),
        state = state,
        contentPadding = PaddingValues(all = contentPadding),
        verticalItemSpacing = itemSpacing,
        horizontalArrangement = Arrangement.spacedBy(itemSpacing),
        flingBehavior = flingBehavior,
        content = content
    )
}

@Composable
fun GridItem(
    title: @Composable () -> Unit,
    body: @Composable (() -> Unit)? = null,
    leftIcon: @Composable (() -> Unit)? = null,
    rightIcon: @Composable (() -> Unit)? = null,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    borderEnabled: Boolean = true
) {
    if (borderEnabled) {
        GridItemContent(
            title = title,
            body = body,
            leftIcon = leftIcon,
            rightIcon = rightIcon,
            onClick = onClick,
            onLongClick = onLongClick,
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        )
    } else {
        GridItemContent(
            title = title,
            body = body,
            leftIcon = leftIcon,
            rightIcon = rightIcon,
            onClick = onClick,
            onLongClick = onLongClick
        )
    }
}

@Composable
fun GridSelectableItem(
    isSelected: Boolean,
    title: @Composable () -> Unit,
    body: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    borderEnabled: Boolean = true
) {
    val rightIcon = if (isSelected) {
        @Composable { SelectedItemRightIcon() }
    } else null
    val color by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "CardBackgroundAnimation"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        label = "ContentColorAnimation"
    )
    if (borderEnabled) {
        val tonalElevation = if (isSelected) 0.dp else 1.dp
        val border = if (isSelected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
        GridItemContent(
            title = title,
            body = body,
            leftIcon = icon,
            rightIcon = rightIcon,
            onClick = onClick,
            onLongClick = onLongClick,
            shape = MaterialTheme.shapes.medium,
            color = color,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
            border = border
        )
    } else {
        GridItemContent(
            title = title,
            body = body,
            leftIcon = icon,
            rightIcon = rightIcon,
            onClick = onClick,
            onLongClick = onLongClick,
            color = color,
            contentColor = contentColor
        )
    }
}

@Composable
fun GridBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .padding(horizontal = 16.dp)
            .then(modifier),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun BottomGridSpacer() {
    Spacer(Modifier
        .fillMaxWidth()
        .height(156.dp)
    )
}

@Composable
fun getDefaultGridCells(): Int {
    val windowSize = getWindowSize()
    val widthSize = windowSize.widthSizeClass
    val heightSize = windowSize.heightSizeClass
    return when (widthSize) {
        WindowWidthSizeClass.Compact -> 1
        WindowWidthSizeClass.Medium -> {
            if (heightSize == WindowHeightSizeClass.Compact) 1 else 2
        }
        WindowWidthSizeClass.Expanded -> 3
        else -> 1
    }
}

@Composable
private fun GridItemContent(
    title: @Composable () -> Unit,
    body: @Composable (() -> Unit)?,
    leftIcon: @Composable (() -> Unit)?,
    rightIcon: @Composable (() -> Unit)?,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    shape: Shape = RectangleShape,
    color: Color = Color.Transparent,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    tonalElevation: Dp = 0.dp,
    border: BorderStroke? = null
) {
    Surface(
        modifier = Modifier
            .clip(shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = shape,
        color = color,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        border = border,
    ) {
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
        ) {
            leftIcon?.let {
                it()
                Spacer(Modifier.size(8.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                CompositionLocalProvider(
                    values = arrayOf(
                        LocalContentColor provides contentColor,
                        LocalTextStyle provides MaterialTheme.typography.bodyLarge
                    ),
                    content = title
                )
                body?.let {
                    CompositionLocalProvider(
                        values = arrayOf(
                            LocalContentColor provides contentColor.copy(alpha = 0.7f),
                            LocalTextStyle provides MaterialTheme.typography.bodyMedium,
                        ),
                        content = {
                            Spacer(Modifier.size(4.dp))
                            it()
                        }
                    )
                }
            }
            rightIcon?.let {
                Spacer(Modifier.size(8.dp))
                it()
            }
        }
    }
}

@Composable
private fun createContentPadding(itemSpacingEnabled: Boolean) =
    if (itemSpacingEnabled) 8.dp else 0.dp

@Composable
private fun createItemSpacing(itemSpacingEnabled: Boolean) =
    if (itemSpacingEnabled) 8.dp else 0.dp