package ru.astrainteractive.aspekt.module.pvpguard.bukkit.util

import io.papermc.paper.event.entity.EntityKnockbackEvent
import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent

internal fun EntityKnockbackEvent.isExplosionWithoutEntity(): Boolean {
    return cause == EntityKnockbackEvent.Cause.EXPLOSION && this !is EntityPushedByEntityAttackEvent
}
