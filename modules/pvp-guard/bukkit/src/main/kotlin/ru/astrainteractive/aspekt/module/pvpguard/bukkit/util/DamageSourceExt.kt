package ru.astrainteractive.aspekt.module.pvpguard.bukkit.util

import org.bukkit.damage.DamageSource
import org.bukkit.damage.DamageType
import org.bukkit.tag.DamageTypeTags
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmOrigin

internal fun DamageSource.isExplosion(): Boolean {
    return DamageTypeTags.IS_EXPLOSION.isTagged(damageType)
}

internal fun DamageSource.findHarmOrigin(): HarmOrigin? {
    if (damageType == DamageType.BAD_RESPAWN_POINT) return HarmOrigin.RespawnBlock
    return (causingEntity ?: directEntity)?.toHarmOrigin()
}
