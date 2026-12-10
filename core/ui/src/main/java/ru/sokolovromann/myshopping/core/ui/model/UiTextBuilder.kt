package ru.sokolovromann.myshopping.core.ui.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

@Immutable
class UiTextBuilder(
    private val separator: String = "",
    private val prefix: String = "",
    private val postfix: String = ""
) {

    private val texts: MutableList<UiText> = mutableListOf()

    fun append(text: UiText) {
        texts.add(text)
    }

    fun appendAll(text: Collection<UiText>) {
        texts.addAll(text)
    }

    @Composable
    fun asCompose(): String {
        val builder = StringBuilder()
        builder.append(prefix)
        texts.forEachIndexed { index, text ->
            builder.append(text.asCompose())
            if (index < texts.lastIndex) {
                builder.append(separator)
            }
        }
        builder.append(postfix)
        return builder.toString()
    }
}