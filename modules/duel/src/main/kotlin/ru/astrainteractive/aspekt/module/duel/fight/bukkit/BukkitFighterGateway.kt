package ru.astrainteractive.aspekt.module.duel.fight.bukkit

import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.attribute.Attribute
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause
import org.bukkit.util.Vector
import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinObstacle
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.util.withFullHealth
import ru.astrainteractive.aspekt.module.duel.util.toBukkitLocation
import ru.astrainteractive.aspekt.module.duel.util.toDuelLocation
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class BukkitFighterGateway(
    private val essentialsGodModeReader: EssentialsGodModeReader,
    private val ticketRepository: TicketRepository
) : FighterGateway {

    private fun settle(player: Player) {
        player.velocity = Vector()
        player.fallDistance = 0f
        player.fireTicks = 0
        player.freezeTicks = 0
    }

    override fun findObstacle(id: PlayerId): JoinObstacle? {
        val player = Bukkit.getPlayer(id.uuid) ?: return JoinObstacle.OFFLINE
        return when {
            player.isDead -> JoinObstacle.DEAD
            player.isSleeping -> JoinObstacle.SLEEPING
            player.gameMode != GameMode.SURVIVAL -> JoinObstacle.NOT_SURVIVAL
            player.allowFlight || player.isFlying -> JoinObstacle.FLYING
            player.isInvulnerable || essentialsGodModeReader.hasGodMode(id) -> JoinObstacle.GOD_MODE
            else -> null
        }
    }

    override fun findLocation(id: PlayerId): DuelLocation? = Bukkit.getPlayer(id.uuid)?.location?.toDuelLocation()

    override fun findHealth(id: PlayerId): Double? = Bukkit.getPlayer(id.uuid)?.health

    override fun moveTo(id: PlayerId, location: DuelLocation): Boolean {
        val player = Bukkit.getPlayer(id.uuid)?.takeUnless(Player::isDead) ?: return false
        val destination = location.toBukkitLocation() ?: return false
        player.leaveVehicle()
        player.eject()
        player.clearActiveItem()
        player.isGliding = false
        if (!player.teleport(destination, TeleportCause.UNKNOWN)) return false
        settle(player)
        return true
    }

    override fun restoreHealth(id: PlayerId) {
        val player = Bukkit.getPlayer(id.uuid) ?: return
        ticketRepository.findTicket(id)?.let { ticket -> ticketRepository.save(id, ticket.withFullHealth()) }
        if (player.isDead) return
        val maxHealth = player.getAttribute(Attribute.MAX_HEALTH)?.value ?: return
        player.health = maxHealth
    }

    override fun takeFlight(id: PlayerId) {
        val player = Bukkit.getPlayer(id.uuid) ?: return
        if (player.gameMode == GameMode.SURVIVAL && player.allowFlight) player.allowFlight = false
    }
}
