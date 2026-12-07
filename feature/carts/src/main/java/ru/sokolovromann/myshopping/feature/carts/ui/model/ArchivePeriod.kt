package ru.sokolovromann.myshopping.feature.carts.ui.model

import androidx.compose.runtime.Immutable
import java.time.Period
import java.time.ZoneId
import java.time.ZonedDateTime

@Immutable
enum class ArchivePeriod(private val period: Period?) {

    All(null),

    Last1Month(Period.ofMonths(1)),

    Last3Months(Period.ofMonths(3)),

    Last6Months(Period.ofMonths(6)),

    Last1Year(Period.ofYears(1));

    fun toStartMillis(): Long =
        if (period != null) {
            ZonedDateTime.now(ZoneId.systemDefault())
                .minus(period)
                .toInstant()
                .toEpochMilli()
        } else 0L
}