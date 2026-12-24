package ru.astrainteractive.aspekt.module.duel.util

import org.bukkit.Location
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation

internal fun Location.toDuelLocation(): DuelLocation {
    return DuelLocation(
        world = if (isWorldLoaded) world.name else "",
        x = x,
        y = y,
        z = z,
        yaw = yaw,
        pitch = pitch
    )
}
