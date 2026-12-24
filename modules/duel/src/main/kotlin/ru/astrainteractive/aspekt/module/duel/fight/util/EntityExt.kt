package ru.astrainteractive.aspekt.module.duel.fight.util

import org.bukkit.entity.AreaEffectCloud
import org.bukkit.entity.Entity
import org.bukkit.entity.EvokerFangs
import org.bukkit.entity.LightningStrike
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.entity.TNTPrimed
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal fun Entity.findAttacker(): LivingEntity? {
    val attacker = when (this) {
        is LivingEntity -> this
        is Projectile -> shooter
        is AreaEffectCloud -> source
        is TNTPrimed -> source
        is LightningStrike -> causingPlayer
        is EvokerFangs -> owner
        else -> null
    }
    return attacker?.tryCast<LivingEntity>()
}

internal fun Entity.findSourceId(): PlayerId? {
    return findAttacker()
        ?.tryCast<Player>()
        ?.let { player -> PlayerId(player.uniqueId) }
}
