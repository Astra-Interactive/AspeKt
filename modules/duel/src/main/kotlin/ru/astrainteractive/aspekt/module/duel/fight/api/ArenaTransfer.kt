package ru.astrainteractive.aspekt.module.duel.fight.api

import ru.astrainteractive.aspekt.module.duel.arena.model.Arena
import ru.astrainteractive.aspekt.module.duel.fight.model.Fighter
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal interface ArenaTransfer {
    fun enter(fighter: Fighter, arena: Arena, rules: DuelConfiguration.Start): Boolean

    fun release(id: PlayerId, reason: ReleaseReason): Boolean
}
