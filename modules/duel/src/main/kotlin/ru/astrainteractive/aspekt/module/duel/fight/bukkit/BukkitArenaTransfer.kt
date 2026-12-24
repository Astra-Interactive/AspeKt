package ru.astrainteractive.aspekt.module.duel.fight.bukkit

import org.bukkit.Bukkit
import org.bukkit.attribute.Attribute
import org.bukkit.entity.EnderPearl
import org.bukkit.entity.Player
import org.bukkit.potion.PotionEffect
import ru.astrainteractive.aspekt.module.duel.arena.model.Arena
import ru.astrainteractive.aspekt.module.duel.arena.util.isInBounds
import ru.astrainteractive.aspekt.module.duel.fight.api.ArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.model.Fighter
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.ticket.api.StrayItemGateway
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.model.EffectRestoration
import ru.astrainteractive.aspekt.module.duel.ticket.model.FighterTicket
import ru.astrainteractive.aspekt.module.duel.ticket.model.ReleaseReason
import ru.astrainteractive.aspekt.module.duel.ticket.model.RemovedEffect
import ru.astrainteractive.aspekt.module.duel.ticket.util.computeClippedHealth
import ru.astrainteractive.aspekt.module.duel.ticket.util.computeReturnedHealth
import ru.astrainteractive.aspekt.module.duel.ticket.util.createTicket
import ru.astrainteractive.aspekt.module.duel.ticket.util.isBoundToFight
import ru.astrainteractive.aspekt.module.duel.ticket.util.isLeftInPlace
import ru.astrainteractive.aspekt.module.duel.ticket.util.selectEffectRestoration
import ru.astrainteractive.aspekt.module.duel.ticket.util.selectReleaseDestinations
import ru.astrainteractive.aspekt.module.duel.ticket.util.toPotionEffect
import ru.astrainteractive.aspekt.module.duel.ticket.util.toRemovedEffect
import ru.astrainteractive.aspekt.module.duel.ticket.util.unfoldFromDeepest
import ru.astrainteractive.aspekt.module.duel.util.findProblems
import ru.astrainteractive.aspekt.module.duel.util.toDuelLocation
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.math.max

internal class BukkitArenaTransfer(
    private val ticketRepository: TicketRepository,
    private val fighterGateway: FighterGateway,
    private val strayItemGateway: StrayItemGateway
) : ArenaTransfer,
    Logger by JUtiltLogger("AspeKt-BukkitArenaTransfer") {

    private fun feed(player: Player) {
        player.foodLevel = FULL_FOOD_LEVEL
        player.saturation = STARTING_SATURATION
        player.exhaustion = 0f
    }

    private fun moveOut(
        player: Player,
        ticket: FighterTicket,
        reason: ReleaseReason
    ): Boolean {
        val worldSpawn = Bukkit.getWorlds()
            .firstOrNull()
            ?.spawnLocation
            ?.toDuelLocation()
        return selectReleaseDestinations(ticket, reason)
            .plus(listOfNotNull(worldSpawn).filterNot { location -> isInBounds(location, ticket.bounds) })
            .any { destination ->
                val isMoved = fighterGateway.moveTo(PlayerId(player.uniqueId), destination)
                isMoved && !isInBounds(player.location.toDuelLocation(), ticket.bounds)
            }
    }

    private fun takeOut(
        player: Player,
        ticket: FighterTicket,
        reason: ReleaseReason
    ): Boolean {
        player.enderPearls
            .filter { enderPearl ->
                enderPearl.isBoundToFight() || isInBounds(enderPearl.location.toDuelLocation(), ticket.bounds)
            }
            .forEach(EnderPearl::remove)
        strayItemGateway.collectHeldItems(PlayerId(player.uniqueId))
        player.closeInventory()
        val isOut = moveOut(
            player = player,
            ticket = ticket,
            reason = reason
        )
        if (!isOut) error { "Could not take ${player.uniqueId} out of the arena, the ticket is kept: $reason" }
        return isOut
    }

    private fun findMaxHealth(player: Player): Double {
        return player.getAttribute(Attribute.MAX_HEALTH)?.value ?: player.health
    }

    private fun removeEffects(player: Player) {
        val id = PlayerId(player.uniqueId)
        val health = player.health
        player.clearActivePotionEffects()
        val ticket = ticketRepository.findTicket(id) ?: return
        val clippedHealth = computeClippedHealth(health = health, maxHealth = findMaxHealth(player))
        ticketRepository.save(id, ticket.copy(clippedHealth = clippedHealth))
    }

    private fun giveEffectsBack(
        player: Player,
        ticket: FighterTicket,
        restoration: EffectRestoration
    ) {
        if (restoration == EffectRestoration.NOTHING) return
        val health = player.health
        val shouldReplace = restoration == EffectRestoration.REPLACE_PRESENT
        val presentAbsorption = if (shouldReplace) 0.0 else player.absorptionAmount
        if (shouldReplace) player.clearActivePotionEffects()
        ticket.removedEffects
            .orEmpty()
            .flatMap(RemovedEffect::unfoldFromDeepest)
            .mapNotNull(RemovedEffect::toPotionEffect)
            .forEach(player::addPotionEffect)
        player.absorptionAmount = max(presentAbsorption, ticket.absorption)
        player.health = computeReturnedHealth(
            health = health,
            clippedHealth = ticket.clippedHealth,
            maxHealth = findMaxHealth(player)
        )
    }

    private fun giveItemsBack(
        id: PlayerId,
        ticket: FighterTicket,
        reason: ReleaseReason
    ) {
        val leftovers = strayItemGateway.giveBack(id)
        val canDrop = reason != ReleaseReason.QUIT && !Bukkit.isStopping()
        if (leftovers.isEmpty() || canDrop) {
            ticketRepository.delete(id)
            strayItemGateway.drop(id, leftovers)
        } else {
            ticketRepository.save(id, ticket.copy(removedEffects = null, strayItems = leftovers))
        }
    }

    override fun enter(
        fighter: Fighter,
        arena: Arena,
        rules: DuelConfiguration.Start
    ): Boolean {
        val player = Bukkit.getPlayer(fighter.id.uuid) ?: return false
        player.leaveVehicle()
        val gameMode = player.gameMode
        val isFalling = player.isGliding || player.fallDistance > SAFE_FALL_DISTANCE
        val location = player.location.toDuelLocation()
        val canReturn = !isFalling && location.findProblems("return_point").isEmpty()
        val ticket = createTicket(
            arena = arena,
            returnPoint = if (canReturn) location else arena.exit,
            effects = player.activePotionEffects.map(PotionEffect::toRemovedEffect),
            absorption = player.absorptionAmount,
            shouldRemoveEffects = rules.shouldRemoveEffects
        )
        if (!ticketRepository.save(fighter.id, ticket)) return false
        strayItemGateway.collectHeldItems(fighter.id)
        player.closeInventory()
        val isMoved = fighterGateway.moveTo(fighter.id, fighter.start)
        if (!isMoved || !isInBounds(player.location.toDuelLocation(), arena.bounds)) {
            error { "Could not bring ${player.uniqueId} into the arena" }
            return false
        }
        player.gameMode = gameMode
        if (rules.shouldRestoreHealth) player.health = findMaxHealth(player)
        if (rules.shouldRemoveEffects) removeEffects(player)
        if (rules.shouldRestoreFood) feed(player)
        player.saveData()
        return true
    }

    override fun release(id: PlayerId, reason: ReleaseReason): Boolean {
        val player = Bukkit.getPlayer(id.uuid) ?: return false
        strayItemGateway.takeFromWorld(id)
        if (player.isDead && reason == ReleaseReason.FIGHT_OVER) player.spigot().respawn()
        if (player.isDead) return false
        val ticket = ticketRepository.findTicket(id) ?: return true
        val isLeftInPlace = isLeftInPlace(
            ticket = ticket,
            reason = reason,
            location = player.location.toDuelLocation()
        )
        val isReleased = isLeftInPlace || takeOut(
            player = player,
            ticket = ticket,
            reason = reason
        )
        if (!isReleased) return false
        giveEffectsBack(
            player = player,
            ticket = ticket,
            restoration = ticket.selectEffectRestoration(isLeftInPlace)
        )
        giveItemsBack(
            id = id,
            ticket = ticket,
            reason = reason
        )
        if (reason != ReleaseReason.QUIT) player.saveData()
        return true
    }

    companion object {
        private const val SAFE_FALL_DISTANCE = 3f
        private const val FULL_FOOD_LEVEL = 20
        private const val STARTING_SATURATION = 5f
    }
}
