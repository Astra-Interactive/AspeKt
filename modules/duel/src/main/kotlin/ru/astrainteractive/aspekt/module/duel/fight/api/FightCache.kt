package ru.astrainteractive.aspekt.module.duel.fight.api

import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal interface FightCache {
    fun find(): Fight?

    fun findByFighter(id: PlayerId): Fight?

    fun save(fight: Fight)

    fun clear()
}
