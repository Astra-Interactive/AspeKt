package ru.astrainteractive.aspekt.module.duel.ticket.event

import org.bukkit.entity.EnderPearl
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.entity.Trident
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDropItemEvent
import org.bukkit.event.entity.EntityRemoveEvent
import org.bukkit.event.entity.ItemMergeEvent
import org.bukkit.event.entity.ProjectileLaunchEvent
import org.bukkit.event.inventory.InventoryPickupItemEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.ForgetStrayItemUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.TrackStrayItemUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.util.bindToFight
import ru.astrainteractive.aspekt.module.duel.ticket.util.toStrayItem
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class StrayItemListener(
    private val ticketRepository: TicketRepository,
    private val trackStrayItemUseCase: TrackStrayItemUseCase,
    private val forgetStrayItemUseCase: ForgetStrayItemUseCase
) : EventListener {

    private fun isStray(entity: Entity): Boolean = ticketRepository.findStrayItemOwner(entity.uniqueId) != null

    private fun track(
        player: Player,
        entity: Entity,
        itemStack: ItemStack
    ): Boolean {
        val strayItem = itemStack.toStrayItem(entity.uniqueId)
        if (!trackStrayItemUseCase.invoke(PlayerId(player.uniqueId), strayItem)) return false
        entity.isPersistent = false
        entity.isInvulnerable = true
        return true
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onDropped(event: PlayerDropItemEvent) {
        val isTracked = track(
            player = event.player,
            entity = event.itemDrop,
            itemStack = event.itemDrop.itemStack
        )
        if (!isTracked) return
        event.itemDrop.isUnlimitedLifetime = true
        event.itemDrop.owner = event.player.uniqueId
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onThrown(event: ProjectileLaunchEvent) {
        val trident = event.entity.tryCast<Trident>() ?: return
        val player = trident.shooter?.tryCast<Player>() ?: return
        track(
            player = player,
            entity = trident,
            itemStack = trident.itemStack
        )
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPearlThrown(event: ProjectileLaunchEvent) {
        val enderPearl = event.entity.tryCast<EnderPearl>() ?: return
        val player = enderPearl.shooter?.tryCast<Player>() ?: return
        if (ticketRepository.hasTicket(PlayerId(player.uniqueId))) enderPearl.bindToFight()
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onHopperPickUp(event: InventoryPickupItemEvent) {
        if (isStray(event.item)) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onMerge(event: ItemMergeEvent) {
        if (isStray(event.entity) || isStray(event.target)) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onEntityDrop(event: EntityDropItemEvent) {
        if (isStray(event.entity)) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.MONITOR)
    fun onRemove(event: EntityRemoveEvent) {
        if (event.cause == EntityRemoveEvent.Cause.PICKUP) forgetStrayItemUseCase.invoke(event.entity.uniqueId)
    }
}
