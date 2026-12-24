package ru.astrainteractive.aspekt.module.duel.fight.fake

import ru.astrainteractive.aspekt.module.duel.arena.model.Arena
import ru.astrainteractive.aspekt.module.duel.fight.api.ArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.model.Fighter
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class FakeArenaTransfer(
    private val fightCache: FightCache
) : ArenaTransfer {
    val refusedIds = mutableSetOf<PlayerId>()
    val failingIds = mutableSetOf<PlayerId>()
    val entered = mutableListOf<PlayerId>()
    val released = mutableListOf<Release>()
    var duringRelease: (PlayerId) -> Unit = {}

    override fun enter(fighter: Fighter, arena: Arena, rules: DuelConfiguration.Start): Boolean {
        val isEntered = fighter.id !in refusedIds
        if (isEntered) entered += fighter.id
        return isEntered
    }

    override fun release(id: PlayerId, reason: ReleaseReason): Boolean {
        check(id !in failingIds) { "The release fails: ${id.uuid}" }
        duringRelease.invoke(id)
        released += Release(
            id = id,
            reason = reason,
            fightAtRelease = fightCache.find()
        )
        return true
    }

    data class Release(
        val id: PlayerId,
        val reason: ReleaseReason,
        val fightAtRelease: Fight?
    )
}
