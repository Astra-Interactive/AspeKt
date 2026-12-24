package ru.astrainteractive.aspekt.module.duel.ticket.usecase

import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.util.withoutStrayItem
import java.util.UUID

internal class ForgetStrayItemUseCase(private val ticketRepository: TicketRepository) {

    operator fun invoke(entityUuid: UUID) {
        val id = ticketRepository.findStrayItemOwner(entityUuid) ?: return
        val ticket = ticketRepository.findTicket(id) ?: return
        ticketRepository.save(id, ticket.withoutStrayItem(entityUuid.toString()))
    }
}
