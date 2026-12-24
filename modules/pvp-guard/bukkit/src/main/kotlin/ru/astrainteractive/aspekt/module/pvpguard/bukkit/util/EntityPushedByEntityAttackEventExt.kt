package ru.astrainteractive.aspekt.module.pvpguard.bukkit.util

import io.papermc.paper.event.entity.EntityKnockbackEvent
import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent
import org.bukkit.entity.Creeper
import org.bukkit.entity.EnderCrystal
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.entity.TNTPrimed
import org.bukkit.entity.minecart.ExplosiveMinecart
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmSource

internal fun EntityPushedByEntityAttackEvent.selectHarmSources(): List<HarmSource> {
    return when (cause) {
        EntityKnockbackEvent.Cause.EXPLOSION -> when (pushedBy) {
            is TNTPrimed,
            is Creeper,
            is EnderCrystal,
            is ExplosiveMinecart -> listOf(HarmSource.EXPLOSION, HarmSource.WIND_CHARGE)

            else -> listOf(HarmSource.WIND_CHARGE)
        }

        EntityKnockbackEvent.Cause.PUSH -> {
            val isMaceSmash = pushedBy is Player && entity is LivingEntity
            if (isMaceSmash) listOf(HarmSource.MACE_SMASH) else emptyList()
        }

        else -> emptyList()
    }
}
