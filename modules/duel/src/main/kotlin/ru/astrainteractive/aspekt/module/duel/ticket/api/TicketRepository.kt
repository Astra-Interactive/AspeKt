package ru.astrainteractive.aspekt.module.duel.ticket.api

import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.util.UUID

internal interface TicketRepository {
    fun hasTicket(id: PlayerId): Boolean

    fun readTicket(id: PlayerId): Result<FighterTicket?>

    fun findTicket(id: PlayerId): FighterTicket?

    fun findHolders(): List<PlayerId>

    fun findStrayItemOwner(entityUuid: UUID): PlayerId?

    fun save(id: PlayerId, ticket: FighterTicket): Boolean

    fun delete(id: PlayerId)
}
