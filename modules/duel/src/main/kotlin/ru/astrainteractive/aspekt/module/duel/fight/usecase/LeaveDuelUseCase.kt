package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.LeaveResult
import ru.astrainteractive.aspekt.module.duel.fight.util.leave
import ru.astrainteractive.aspekt.module.duel.queue.api.QueueCache
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import kotlin.time.Clock

internal class LeaveDuelUseCase(
    private val fightCache: FightCache,
    private val queueCache: QueueCache,
    private val clock: Clock
) {

    operator fun invoke(id: PlayerId): LeaveResult {
        val fight = fightCache.findByFighter(id)
        return when {
            fight != null -> {
                fightCache.save(fight.leave(id, clock.now()))
                LeaveResult.LEFT_FIGHT
            }

            id in queueCache.queue.waiting -> {
                queueCache.remove(id)
                LeaveResult.LEFT_QUEUE
            }

            else -> LeaveResult.NOT_JOINED
        }
    }
}
