package ru.astrainteractive.aspekt.module.duel.fight.event

import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.event.player.PlayerArmorStandManipulateEvent
import org.bukkit.event.player.PlayerInteractAtEntityEvent
import org.bukkit.event.player.PlayerInteractEntityEvent
import org.bukkit.event.player.PlayerInteractEvent
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.util.canUseItems
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.event.EventListener

internal class FightInteractionListener(private val fightCache: FightCache) : EventListener {

    private fun findFight(entity: Entity): Fight? = fightCache.findByFighter(PlayerId(entity.uniqueId))

    @EventHandler(priority = EventPriority.LOWEST)
    fun onInteract(event: PlayerInteractEvent) {
        val fight = findFight(event.player) ?: return
        val isBlockClicked = event.clickedBlock != null
        if (isBlockClicked) event.setUseInteractedBlock(Event.Result.DENY)
        when {
            !fight.canUseItems() -> event.setUseItemInHand(Event.Result.DENY)
            isBlockClicked && event.useItemInHand() == Event.Result.DEFAULT -> {
                event.setUseItemInHand(Event.Result.ALLOW)
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    fun onEntityInteract(event: PlayerInteractEntityEvent) {
        if (event.rightClicked !is Player && findFight(event.player) != null) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    fun onEntityInteractAt(event: PlayerInteractAtEntityEvent) {
        if (event.rightClicked !is Player && findFight(event.player) != null) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    fun onArmorStandManipulate(event: PlayerArmorStandManipulateEvent) {
        if (findFight(event.player) != null) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onInventoryOpen(event: InventoryOpenEvent) {
        if (findFight(event.player) != null) event.isCancelled = true
    }
}
