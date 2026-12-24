package ru.astrainteractive.aspekt.module.pvpguard.bukkit.util

import org.bukkit.entity.AbstractWindCharge
import org.bukkit.entity.AreaEffectCloud
import org.bukkit.entity.LightningStrike
import org.bukkit.entity.Projectile
import org.bukkit.entity.Tameable
import org.bukkit.entity.ThrownPotion
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDamageEvent.DamageCause
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmSource

internal fun EntityDamageByEntityEvent.selectHarmSource(): HarmSource {
    return when (damager) {
        is AbstractWindCharge -> HarmSource.WIND_CHARGE
        is ThrownPotion, is AreaEffectCloud -> HarmSource.POTION
        is Projectile -> HarmSource.PROJECTILE
        is LightningStrike -> HarmSource.LIGHTNING
        is Tameable -> HarmSource.PET
        else -> when (cause) {
            DamageCause.ENTITY_EXPLOSION, DamageCause.BLOCK_EXPLOSION -> HarmSource.EXPLOSION
            else -> HarmSource.MELEE
        }
    }
}
