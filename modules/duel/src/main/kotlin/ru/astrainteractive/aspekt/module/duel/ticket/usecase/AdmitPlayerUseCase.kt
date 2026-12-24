package ru.astrainteractive.aspekt.module.duel.ticket.usecase

import ru.astrainteractive.aspekt.module.duel.api.DuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.arena.util.isInBounds
import ru.astrainteractive.aspekt.module.duel.fight.api.ArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinObstacle
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.duel.util.findArena
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class AdmitPlayerUseCase(
    private val duelConfigurationRepository: DuelConfigurationRepository,
    private val ticketRepository: TicketRepository,
    private val fighterGateway: FighterGateway,
    private val arenaTransfer: ArenaTransfer
) : Logger by JUtiltLogger("AspeKt-AdmitPlayerUseCase") {

    operator fun invoke(id: PlayerId) {
        ticketRepository.readTicket(id)
            .onFailure { t -> error(t) { "Could not read the duel ticket of ${id.uuid}, it is kept, no duels" } }
        arenaTransfer.release(id, ReleaseReason.JOIN)
        if (fighterGateway.findObstacle(id) == JoinObstacle.DEAD) return
        val arena = duelConfigurationRepository.find()?.findArena() ?: return
        val location = fighterGateway.findLocation(id) ?: return
        if (!isInBounds(location, arena.bounds)) return
        if (!fighterGateway.moveTo(id, arena.exit)) warn { "Could not move ${id.uuid} from the arena to the exit" }
    }
}
