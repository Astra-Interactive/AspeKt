package ru.astrainteractive.aspekt.module.duel.util

import org.bukkit.Bukkit
import org.bukkit.Location
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation

internal fun DuelLocation.toBukkitLocation(): Location? {
    val bukkitWorld = Bukkit.getWorld(world) ?: return null
    return Location(
        bukkitWorld,
        x,
        y,
        z,
        yaw,
        pitch
    )
}
