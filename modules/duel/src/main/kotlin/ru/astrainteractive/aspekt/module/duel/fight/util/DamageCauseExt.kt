package ru.astrainteractive.aspekt.module.duel.fight.util

import org.bukkit.event.entity.EntityDamageEvent.DamageCause
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration

internal fun DamageCause.isUnstoppable(): Boolean {
    return this == DamageCause.KILL || this == DamageCause.VOID || this == DamageCause.SUICIDE
}

internal fun DamageCause.findConfiguredCause(): DuelConfiguration.Damage.Cause? {
    return DuelConfiguration.Damage.Cause.entries.firstOrNull { cause -> cause.name == name }
}
