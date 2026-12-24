package ru.astrainteractive.aspekt.module.duel.fight.event

import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent
import kotlinx.coroutines.CoroutineScope
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Entity
import org.bukkit.entity.Trident
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityPickupItemEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerItemDamageEvent
import org.bukkit.event.player.PlayerPickupArrowEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.util.canTakeBack
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class FightItemListener(
    private val fightCache: FightCache,
    private val ticketRepository: TicketRepository,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-FightItemListener"
) {

    private fun findRules(entity: Entity): DuelConfiguration.Items? {
        val id = PlayerId(entity.uniqueId)
        val fight = fightCache.findByFighter(id)
        return when {
            fight != null -> fight.rules.items
            ticketRepository.hasTicket(id) -> DuelConfiguration.Items()
            else -> null
        }
    }

    private fun canPickUp(
        collector: Entity,
        item: Entity,
        remaining: Int
    ): Boolean {
        val ownerId = ticketRepository.findStrayItemOwner(item.uniqueId)
            ?: return findRules(collector)?.canPickUp ?: true
        return ownerId.uuid == collector.uniqueId && remaining == 0
    }

    private fun onDrop(event: PlayerDropItemEvent) {
        val rules = findRules(event.player) ?: return
        val canCancel = event.player.inventory.canTakeBack(event.itemDrop.itemStack)
        if (!rules.canDrop && canCancel) event.isCancelled = true
    }

    private fun onThrow(event: PlayerLaunchProjectileEvent) {
        val rules = findRules(event.player) ?: return
        if (event.projectile !is Trident || rules.canThrowTridentWithoutLoyalty) return
        if (event.itemStack.getEnchantmentLevel(Enchantment.LOYALTY) == 0) event.isCancelled = true
    }

    private fun onPickUp(event: EntityPickupItemEvent) {
        val isAllowed = canPickUp(
            collector = event.entity,
            item = event.item,
            remaining = event.remaining
        )
        if (!isAllowed) event.isCancelled = true
    }

    private fun onPickUpArrow(event: PlayerPickupArrowEvent) {
        val isAllowed = canPickUp(
            collector = event.player,
            item = event.arrow,
            remaining = event.remaining
        )
        if (!isAllowed) event.isCancelled = true
    }

    private fun onItemDamage(event: PlayerItemDamageEvent) {
        val rules = findRules(event.player) ?: return
        if (!rules.shouldSpendDurability) event.isCancelled = true
    }

    override fun subscribe() {
        launchHandler(
            eventClass = PlayerDropItemEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onDrop
        )
        launchHandler(
            eventClass = PlayerLaunchProjectileEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onThrow
        )
        launchHandler(
            eventClass = EntityPickupItemEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onPickUp
        )
        launchHandler(
            eventClass = PlayerPickupArrowEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onPickUpArrow
        )
        launchHandler(
            eventClass = PlayerItemDamageEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onItemDamage
        )
    }
}
