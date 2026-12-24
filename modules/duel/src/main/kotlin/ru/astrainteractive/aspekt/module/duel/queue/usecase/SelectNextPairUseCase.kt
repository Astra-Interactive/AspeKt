package ru.astrainteractive.aspekt.module.duel.queue.usecase

import ru.astrainteractive.aspekt.module.duel.api.DuelNotifier
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.duel.queue.api.QueueCache
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinObstacle
import ru.astrainteractive.aspekt.module.duel.queue.util.findNextPair
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair

internal class SelectNextPairUseCase(
    private val queueCache: QueueCache,
    private val fightCache: FightCache,
    private val ticketRepository: TicketRepository,
    private val fighterGateway: FighterGateway,
    private val duelNotifier: DuelNotifier
) {

    private fun findObstacle(id: PlayerId): JoinObstacle? {
        return JoinObstacle.UNREADABLE_TICKET.takeIf { ticketRepository.readTicket(id).isFailure }
            ?: fighterGateway.findObstacle(id)
    }

    operator fun invoke(): PlayerPair? {
        val isArenaBusy = fightCache.find() != null || ticketRepository.findHolders().isNotEmpty()
        if (isArenaBusy) return null
        val pair = queueCache.queue.findNextPair() ?: return null
        val obstacles = listOf(pair.first, pair.second).associateWith(::findObstacle)
        obstacles.forEach { (id, obstacle) ->
            if (obstacle == null) return@forEach
            queueCache.remove(id)
            duelNotifier.send(id, DuelNotice.Refused(obstacle))
        }
        return pair.takeIf { obstacles.values.all { obstacle -> obstacle == null } }
    }
}
