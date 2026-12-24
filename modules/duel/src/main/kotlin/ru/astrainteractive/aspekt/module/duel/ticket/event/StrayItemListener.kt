package ru.astrainteractive.aspekt.module.duel.ticket.event

import kotlinx.coroutines.CoroutineScope
import org.bukkit.entity.EnderPearl
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.entity.Trident
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDropItemEvent
import org.bukkit.event.entity.EntityRemoveEvent
import org.bukkit.event.entity.ItemMergeEvent
import org.bukkit.event.entity.ProjectileLaunchEvent
import org.bukkit.event.inventory.InventoryPickupItemEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.ForgetStrayItemUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.TrackStrayItemUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.util.bindToFight
import ru.astrainteractive.aspekt.module.duel.ticket.util.toStrayItem
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class StrayItemListener(
    private val ticketRepository: TicketRepository,
    private val trackStrayItemUseCase: TrackStrayItemUseCase,
    private val forgetStrayItemUseCase: ForgetStrayItemUseCase,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-StrayItemListener"
) {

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

    private fun onDropped(event: PlayerDropItemEvent) {
        val isTracked = track(
            player = event.player,
            entity = event.itemDrop,
            itemStack = event.itemDrop.itemStack
        )
        if (!isTracked) return
        event.itemDrop.isUnlimitedLifetime = true
        event.itemDrop.owner = event.player.uniqueId
    }

    private fun onThrown(event: ProjectileLaunchEvent) {
        val trident = event.entity.tryCast<Trident>() ?: return
        val player = trident.shooter?.tryCast<Player>() ?: return
        track(
            player = player,
            entity = trident,
            itemStack = trident.itemStack
        )
    }

    private fun onPearlThrown(event: ProjectileLaunchEvent) {
        val enderPearl = event.entity.tryCast<EnderPearl>() ?: return
        val player = enderPearl.shooter?.tryCast<Player>() ?: return
        if (ticketRepository.hasTicket(PlayerId(player.uniqueId))) enderPearl.bindToFight()
    }

    private fun onHopperPickUp(event: InventoryPickupItemEvent) {
        if (isStray(event.item)) event.isCancelled = true
    }

    private fun onMerge(event: ItemMergeEvent) {
        if (isStray(event.entity) || isStray(event.target)) event.isCancelled = true
    }

    private fun onEntityDrop(event: EntityDropItemEvent) {
        if (isStray(event.entity)) event.isCancelled = true
    }

    private fun onRemove(event: EntityRemoveEvent) {
        if (event.cause == EntityRemoveEvent.Cause.PICKUP) forgetStrayItemUseCase.invoke(event.entity.uniqueId)
    }

    override fun subscribe() {
        launchHandler(
            eventClass = PlayerDropItemEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = true,
            handle = ::onDropped
        )
        launchHandler(
            eventClass = ProjectileLaunchEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = true,
            handle = ::onThrown
        )
        launchHandler(
            eventClass = ProjectileLaunchEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = true,
            handle = ::onPearlThrown
        )
        launchHandler(
            eventClass = InventoryPickupItemEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onHopperPickUp
        )
        launchHandler(
            eventClass = ItemMergeEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onMerge
        )
        launchHandler(
            eventClass = EntityDropItemEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onEntityDrop
        )
        launchHandler(
            eventClass = EntityRemoveEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = false,
            handle = ::onRemove
        )
    }
}
