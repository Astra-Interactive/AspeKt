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

internal fun DuelLocation.findProblems(key: String): List<String> {
    return listOfNotNull(
        "$key.world must not be blank".takeIf { world.isBlank() },
        "$key.x must be finite, it is $x".takeUnless { x.isFinite() },
        "$key.y must be finite, it is $y".takeUnless { y.isFinite() },
        "$key.z must be finite, it is $z".takeUnless { z.isFinite() },
        "$key.yaw must be finite, it is $yaw".takeUnless { yaw.isFinite() },
        "$key.pitch must be finite, it is $pitch".takeUnless { pitch.isFinite() }
    )
}
