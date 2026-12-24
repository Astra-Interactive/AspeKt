package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.DamageVerdict
import ru.astrainteractive.aspekt.module.duel.fight.model.DuelDamage
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal fun judgeDamage(fight: Fight, damage: DuelDamage): DamageVerdict {
    val isPassing = when (val origin = damage.origin) {
        is DuelDamage.Origin.Player -> fight.canAffect(origin.id)
        is DuelDamage.Origin.Environment -> fight.isCausePassing(origin.cause)
        DuelDamage.Origin.Foreign -> false
        DuelDamage.Origin.Unstoppable -> !fight.stage.isOver()
    }
    return when {
        !isPassing -> DamageVerdict.CANCEL
        damage.amount >= damage.health -> DamageVerdict.LETHAL
        else -> DamageVerdict.PASS
    }
}

internal fun Fight.isInterference(sourceId: PlayerId?, targetId: PlayerId): Boolean {
    val isOwnItem = sourceId == targetId && canUseItems() && !stage.isOver()
    return !isOwnItem && !canAffect(sourceId)
}
