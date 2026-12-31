package ru.astrainteractive.aspekt.module.street.util

import org.bukkit.Bukkit
import org.bukkit.Location
import ru.astrainteractive.aspekt.module.street.model.StreetPosition

internal fun Location.toStreetPosition(): StreetPosition? {
    if (!isWorldLoaded) return null
    val worldName = world?.name ?: return null
    return StreetPosition(
        worldName = worldName,
        x = x,
        y = y,
        z = z,
        yaw = yaw,
        pitch = pitch
    )
}

internal fun StreetPosition.toLocation(): Location? {
    return Bukkit.getWorld(worldName)?.let { world ->
        Location(
            world,
            x,
            y,
            z,
            yaw,
            pitch
        )
    }
}
