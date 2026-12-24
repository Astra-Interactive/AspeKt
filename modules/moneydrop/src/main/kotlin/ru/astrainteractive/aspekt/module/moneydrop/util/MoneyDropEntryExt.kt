package ru.astrainteractive.aspekt.module.moneydrop.util

import ru.astrainteractive.aspekt.module.moneydrop.model.MoneyDropConfiguration
import kotlin.random.Random

internal fun MoneyDropConfiguration.MoneyDropEntry.randomAmountOrNull(random: Random): Double? {
    return when {
        !min.isFinite() || !max.isFinite() -> null
        min < max -> random.nextDouble(min, max)
        min == max -> min
        else -> null
    }
}
