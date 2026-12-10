package ru.sokolovromann.myshopping.core.ui.utils

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import java.math.BigDecimal
import java.text.DecimalFormat

object BigDecimalFormatter {

    fun formatAsTextFieldValue(
        bigDecimal: BigDecimal,
        decimalFormat: DecimalFormat
    ): TextFieldValue {
        val spaceChar = Char(code = 32)
        val periodChar = Char(code = 46)
        val noText = ""
        val localDecimalFormat = decimalFormat.apply {
            decimalFormatSymbols = decimalFormatSymbols.apply {
                groupingSeparator = spaceChar
                decimalSeparator = periodChar
                naN = noText
            }
        }
        val text = localDecimalFormat
            .format(bigDecimal)
            .replace(spaceChar.toString(), noText)
        val range = TextRange(text.length)
        return TextFieldValue(text, range, range)
    }
}