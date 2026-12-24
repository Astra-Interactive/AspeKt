package ru.astrainteractive.aspekt.module.duel.fight.util

import org.bukkit.entity.Entity
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDamageEvent
import ru.astrainteractive.aspekt.module.duel.fight.model.DuelDamage
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal fun EntityDamageEvent.toOrigin(): DuelDamage.Origin {
    val attackers = listOfNotNull(damageSource.causingEntity, tryCast<EntityDamageByEntityEvent>()?.damager)
        .mapNotNull(Entity::findAttacker)
    val sourceId = attackers.firstNotNullOfOrNull(Entity::findSourceId)
    return when {
        cause.isUnstoppable() -> DuelDamage.Origin.Unstoppable
        sourceId != null -> DuelDamage.Origin.Player(sourceId)
        attackers.isNotEmpty() -> DuelDamage.Origin.Foreign
        else -> DuelDamage.Origin.Environment(cause.findConfiguredCause())
    }
}
