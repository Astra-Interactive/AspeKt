package ru.astrainteractive.aspekt.module.duel.ticket.usecase

import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.StrayItem
import ru.astrainteractive.aspekt.module.duel.ticket.util.withStrayItem
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class TrackStrayItemUseCase(private val ticketRepository: TicketRepository) {

    operator fun invoke(id: PlayerId, strayItem: StrayItem): Boolean {
        val ticket = ticketRepository.findTicket(id) ?: return false
        return ticketRepository.save(id, ticket.withStrayItem(strayItem))
    }
}
