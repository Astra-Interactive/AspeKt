package ru.astrainteractive.aspekt.module.duel.ticket.util

import org.bukkit.entity.Player
import ru.astrainteractive.aspekt.module.duel.ticket.model.PlayerCondition

internal fun Player.toPlayerCondition(): PlayerCondition {
    return PlayerCondition(
        health = health,
        foodLevel = foodLevel,
        saturation = saturation,
        exhaustion = exhaustion,
        fireTicks = fireTicks
    )
}
