package ru.astrainteractive.aspekt.module.pvpguard.bukkit.util

import org.bukkit.event.block.TNTPrimeEvent
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmOrigin

internal fun TNTPrimeEvent.findHarmOrigin(): HarmOrigin? {
    val entity = primingEntity
    return when {
        entity != null -> entity.toHarmOrigin()
        cause == TNTPrimeEvent.PrimeCause.EXPLOSION -> HarmOrigin.RespawnBlock
        else -> null
    }
}
