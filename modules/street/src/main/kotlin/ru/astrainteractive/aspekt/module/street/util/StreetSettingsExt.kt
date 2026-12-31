package ru.astrainteractive.aspekt.module.street.util

import ru.astrainteractive.aspekt.module.street.model.StreetSettings
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.time.Duration.Companion.seconds

internal fun StreetSettings.findProblem(): String? {
    return when {
        town.isBlank() -> "town is empty"
        checkInterval < 5.seconds -> "check_interval must be 5s or more"
        shop.command.isBlank() || market.command.isBlank() || orders.command.isBlank() -> "every npc needs a command"
        else -> null
    }
}

internal fun StreetSettings.toUsableSettings(logger: Logger): StreetSettings? {
    val problem = findProblem() ?: return this
    logger.error { "Plots are not claimed and NPCs are not placed until street.yml is fixed: $problem" }
    return null
}
