package ru.astrainteractive.aspekt.module.duel.ticket.bukkit

import kotlinx.serialization.StringFormat
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.persistence.PersistentDataType
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import ru.astrainteractive.aspekt.module.duel.ticket.util.findProblems
import ru.astrainteractive.aspekt.module.duel.ticket.util.hasStrayItem
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.persistence.BukkitConstant
import java.util.UUID

internal class BukkitTicketRepository(private val stringFormat: StringFormat) : TicketRepository {
    private val ticketConstant = BukkitConstant(
        "aspekt",
        "duel_ticket",
        PersistentDataType.BYTE_ARRAY
    )

    private fun readTicket(player: Player): Result<FighterTicket?> {
        val text = player.persistentDataContainer
            .get(ticketConstant.value, ticketConstant.dataType)
            ?.decodeToString()
            ?: return Result.success(null)
        val decodedTicket = runCatching { stringFormat.decodeFromString<FighterTicket>(text) }
        val problems = decodedTicket.getOrNull()?.findProblems().orEmpty()
        if (problems.isEmpty()) return decodedTicket
        return Result.failure(IllegalStateException("Wrong values in the duel ticket: ${problems.joinToString()}"))
    }

    override fun readTicket(id: PlayerId): Result<FighterTicket?> {
        return Bukkit.getPlayer(id.uuid)?.let(::readTicket) ?: Result.success(null)
    }

    override fun findTicket(id: PlayerId): FighterTicket? = readTicket(id).getOrNull()

    override fun hasTicket(id: PlayerId): Boolean = findTicket(id) != null

    override fun findHolders(): List<PlayerId> {
        return Bukkit.getOnlinePlayers()
            .map { player -> PlayerId(player.uniqueId) }
            .filter(::hasTicket)
    }

    override fun findStrayItemOwner(entityUuid: UUID): PlayerId? {
        return Bukkit.getOnlinePlayers()
            .map { player -> PlayerId(player.uniqueId) }
            .firstOrNull { id -> findTicket(id)?.hasStrayItem(entityUuid.toString()) == true }
    }

    override fun save(id: PlayerId, ticket: FighterTicket): Boolean {
        val player = Bukkit.getPlayer(id.uuid) ?: return false
        if (readTicket(player).isFailure) return false
        player.persistentDataContainer.set(
            ticketConstant.value,
            ticketConstant.dataType,
            stringFormat.encodeToString(ticket).encodeToByteArray()
        )
        return true
    }

    override fun delete(id: PlayerId) {
        Bukkit.getPlayer(id.uuid)?.persistentDataContainer?.remove(ticketConstant.value)
    }
}
