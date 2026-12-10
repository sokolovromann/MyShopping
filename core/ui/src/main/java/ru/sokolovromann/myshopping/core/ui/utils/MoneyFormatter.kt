package ru.sokolovromann.myshopping.core.ui.utils

import ru.sokolovromann.myshopping.core.domain.model.Currency
import ru.sokolovromann.myshopping.core.domain.model.DiscountMeasurementUnit
import ru.sokolovromann.myshopping.core.domain.model.MoneyFormattingMode
import ru.sokolovromann.myshopping.core.domain.model.ProductDiscount
import ru.sokolovromann.myshopping.core.domain.model.Tax
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat

object MoneyFormatter {

    fun formatAsString(
        bigDecimal: BigDecimal,
        currency: Currency,
        formattingMode: MoneyFormattingMode
    ): String {
        val formatted = createDefaultDecimalFormat(formattingMode).format(bigDecimal)
        return when (currency) {
            is Currency.Left -> "${currency.currencySign}$formatted"
            is Currency.Right -> "$formatted${currency.currencySign}"
        }
    }

    fun formatAsString(
        discount: ProductDiscount,
        currency: Currency,
        formattingMode: MoneyFormattingMode
    ): String {
        val formatted = createDefaultDecimalFormat(formattingMode).format(discount.money)
        return when (discount.measurementUnit) {
            DiscountMeasurementUnit.Percent -> "$formatted %"
            DiscountMeasurementUnit.Money -> when (currency) {
                is Currency.Left -> "${currency.currencySign}$formatted"
                is Currency.Right -> "$formatted${currency.currencySign}"
            }
        }
    }

    fun formatAsString(
        tax: Tax,
        formattingMode: MoneyFormattingMode
    ): String {
        val formatted = createDefaultDecimalFormat(formattingMode).format(tax.value)
        return "$formatted %"
    }

    fun formatAsTextFieldValue(
        bigDecimal: BigDecimal,
        formattingMode: MoneyFormattingMode
    ) = BigDecimalFormatter.formatAsTextFieldValue(
        bigDecimal,
        createDefaultDecimalFormat(formattingMode)
    )

    private fun createDefaultDecimalFormat(
        formattingMode: MoneyFormattingMode
    ) = DecimalFormat().apply {
        minimumFractionDigits = when (formattingMode) {
            MoneyFormattingMode.Simple -> 2
            MoneyFormattingMode.Advanced -> 0
        }
        maximumFractionDigits = 2
        roundingMode = RoundingMode.HALF_UP
    }
}