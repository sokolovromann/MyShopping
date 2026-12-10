package ru.sokolovromann.myshopping.core.ui.utils

import ru.sokolovromann.myshopping.core.domain.model.ProductQuantity
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat

object QuantityFormatter {

    private val decimalFormat = DecimalFormat().apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 3
        roundingMode = RoundingMode.HALF_UP
    }

    fun formatAsString(quantity: ProductQuantity): String {
        val formatted = decimalFormat.format(quantity.number)
        return "$formatted ${quantity.measurementUnit}"
    }

    fun formatAsTextFieldValue(bigDecimal: BigDecimal) =
        BigDecimalFormatter.formatAsTextFieldValue(bigDecimal, decimalFormat)
}