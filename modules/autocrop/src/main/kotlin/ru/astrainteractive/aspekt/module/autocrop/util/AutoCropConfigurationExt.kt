package ru.astrainteractive.aspekt.module.autocrop.util

import ru.astrainteractive.aspekt.module.autocrop.model.AutoCropConfiguration

internal fun AutoCropConfiguration.dropAmountsOrNull(): IntRange? {
    return when {
        min < 0 || max < 1 -> null
        min < max -> min until max
        min == max -> min..max
        else -> null
    }
}
