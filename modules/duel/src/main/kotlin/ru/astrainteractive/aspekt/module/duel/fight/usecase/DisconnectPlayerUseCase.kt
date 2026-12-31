package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.fight.api.ArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.util.findLoserId
import ru.astrainteractive.aspekt.module.duel.fight.util.findOutcome
import ru.astrainteractive.aspekt.module.duel.fight.util.leave
import ru.astrainteractive.aspekt.module.duel.queue.api.QueueCache
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.duel.util.isLoserHealed
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import kotlin.time.Clock

internal class DisconnectPlayerUseCase(
    private val queueCache: QueueCache,
    private val fightCache: FightCache,
    private val fighterGateway: FighterGateway,
    private val arenaTransfer: ArenaTransfer,
    private val clock: Clock
) {

    operator fun invoke(id: PlayerId) {
        queueCache.remove(id)
        val fight = fightCache.findByFighter(id)?.leave(id, clock.now())
        if (fight != null) fightCache.save(fight)
        arenaTransfer.release(id, ReleaseReason.QUIT)
        val shouldRestoreHealth = fight != null && fight.rules.finish.isLoserHealed()
        val loserId = fight?.stage?.findOutcome()?.findLoserId()
        if (shouldRestoreHealth && loserId == id) fighterGateway.restoreHealth(id)
    }
}
