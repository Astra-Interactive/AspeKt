package ru.astrainteractive.aspekt.module.duel.fight.memory

import kotlinx.coroutines.flow.MutableStateFlow
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.util.hasFighter
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class InMemoryFightCache : FightCache {
    private val fightState = MutableStateFlow<Fight?>(null)

    override fun find(): Fight? = fightState.value

    override fun findByFighter(id: PlayerId): Fight? {
        return fightState.value?.takeIf { fight -> fight.hasFighter(id) }
    }

    override fun save(fight: Fight) {
        fightState.value = fight
    }

    override fun clear() {
        fightState.value = null
    }
}
