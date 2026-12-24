package ru.astrainteractive.aspekt.module.duel.ticket.fake

import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID

internal class FakeTicketRepository : TicketRepository {
    val unreadableIds = mutableSetOf<PlayerId>()
    private val tickets = mutableMapOf<PlayerId, FighterTicket>()

    override fun hasTicket(id: PlayerId): Boolean = id !in unreadableIds && id in tickets

    override fun readTicket(id: PlayerId): Result<FighterTicket?> {
        if (id in unreadableIds) return Result.failure(IllegalStateException("The ticket is unreadable: ${id.uuid}"))
        return Result.success(tickets[id])
    }

    override fun findTicket(id: PlayerId): FighterTicket? = tickets[id].takeIf { id !in unreadableIds }

    override fun findHolders(): List<PlayerId> = tickets.keys.filter { id -> id !in unreadableIds }

    override fun findStrayItemOwner(entityUuid: UUID): PlayerId? {
        return tickets.entries.firstOrNull { entry ->
            entry.value.strayItems.any { item -> item.entityUuid == entityUuid.toString() }
        }?.key
    }

    override fun save(id: PlayerId, ticket: FighterTicket): Boolean {
        if (id in unreadableIds) return false
        tickets[id] = ticket
        return true
    }

    override fun delete(id: PlayerId) {
        tickets.remove(id)
    }
}
