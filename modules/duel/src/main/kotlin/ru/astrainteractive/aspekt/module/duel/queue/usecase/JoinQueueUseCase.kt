package ru.astrainteractive.aspekt.module.duel.queue.usecase

import ru.astrainteractive.aspekt.module.duel.api.DuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.api.WinRepository
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.queue.api.QueueCache
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinObstacle
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinResult
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.util.findArena
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class JoinQueueUseCase(
    private val duelConfigurationRepository: DuelConfigurationRepository,
    private val winRepository: WinRepository,
    private val queueCache: QueueCache,
    private val fightCache: FightCache,
    private val ticketRepository: TicketRepository,
    private val fighterGateway: FighterGateway
) {

    operator fun invoke(id: PlayerId): JoinResult {
        val isReady = duelConfigurationRepository.find()?.findArena() != null && winRepository.isReady()
        val obstacle = JoinObstacle.UNREADABLE_TICKET.takeIf { ticketRepository.readTicket(id).isFailure }
            ?: fighterGateway.findObstacle(id)
        return when {
            fightCache.findByFighter(id) != null -> JoinResult.AlreadyFighting
            id in queueCache.queue.waiting -> JoinResult.AlreadyQueued
            !isReady -> JoinResult.NotReady
            obstacle != null -> JoinResult.Refused(obstacle)
            else -> {
                queueCache.add(id)
                JoinResult.Queued(position = queueCache.queue.waiting.indexOf(id) + 1)
            }
        }
    }
}
