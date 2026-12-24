package ru.astrainteractive.aspekt.module.duel.ticket.usecase

import ru.astrainteractive.aspekt.module.duel.fight.api.ArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class RecoverPlayersUseCase(
    private val ticketRepository: TicketRepository,
    private val fightCache: FightCache,
    private val arenaTransfer: ArenaTransfer
) : Logger by JUtiltLogger("AspeKt-RecoverPlayersUseCase") {

    private fun recover(id: PlayerId) {
        runCatching { arenaTransfer.release(id, ReleaseReason.RECOVERY) }
            .onFailure { t -> error(t) { "Could not recover ${id.uuid} after a duel" } }
    }

    operator fun invoke() {
        ticketRepository.findHolders()
            .filter { id -> fightCache.findByFighter(id) == null }
            .forEach(::recover)
    }
}
