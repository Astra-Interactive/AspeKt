package ru.astrainteractive.aspekt.module.duel.fight.event

import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Entity
import org.bukkit.entity.Trident
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityPickupItemEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerItemDamageEvent
import org.bukkit.event.player.PlayerPickupArrowEvent
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.util.canTakeBack
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.event.EventListener

internal class FightItemListener(
    private val fightCache: FightCache,
    private val ticketRepository: TicketRepository
) : EventListener {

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

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onDrop(event: PlayerDropItemEvent) {
        val rules = findRules(event.player) ?: return
        val canCancel = event.player.inventory.canTakeBack(event.itemDrop.itemStack)
        if (!rules.canDrop && canCancel) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onThrow(event: PlayerLaunchProjectileEvent) {
        val rules = findRules(event.player) ?: return
        if (event.projectile !is Trident || rules.canThrowTridentWithoutLoyalty) return
        if (event.itemStack.getEnchantmentLevel(Enchantment.LOYALTY) == 0) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onPickUp(event: EntityPickupItemEvent) {
        val isAllowed = canPickUp(
            collector = event.entity,
            item = event.item,
            remaining = event.remaining
        )
        if (!isAllowed) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onPickUpArrow(event: PlayerPickupArrowEvent) {
        val isAllowed = canPickUp(
            collector = event.player,
            item = event.arrow,
            remaining = event.remaining
        )
        if (!isAllowed) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onItemDamage(event: PlayerItemDamageEvent) {
        val rules = findRules(event.player) ?: return
        if (!rules.shouldSpendDurability) event.isCancelled = true
    }
}
