package ru.astrainteractive.aspekt.module.duel.fight.event

import kotlinx.coroutines.CoroutineScope
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.event.player.PlayerArmorStandManipulateEvent
import org.bukkit.event.player.PlayerInteractAtEntityEvent
import org.bukkit.event.player.PlayerInteractEntityEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.util.canUseItems
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class FightInteractionListener(
    private val fightCache: FightCache,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-FightInteractionListener"
) {

    private fun findFight(entity: Entity): Fight? = fightCache.findByFighter(PlayerId(entity.uniqueId))

    private fun onInteract(event: PlayerInteractEvent) {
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

    private fun onEntityInteract(event: PlayerInteractEntityEvent) {
        if (event.rightClicked !is Player && findFight(event.player) != null) event.isCancelled = true
    }

    private fun onEntityInteractAt(event: PlayerInteractAtEntityEvent) {
        if (event.rightClicked !is Player && findFight(event.player) != null) event.isCancelled = true
    }

    private fun onArmorStandManipulate(event: PlayerArmorStandManipulateEvent) {
        if (findFight(event.player) != null) event.isCancelled = true
    }

    private fun onInventoryOpen(event: InventoryOpenEvent) {
        if (findFight(event.player) != null) event.isCancelled = true
    }

    override fun subscribe() {
        launchHandler(
            eventClass = PlayerInteractEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = false,
            handle = ::onInteract
        )
        launchHandler(
            eventClass = PlayerInteractEntityEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onEntityInteract
        )
        launchHandler(
            eventClass = PlayerInteractAtEntityEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onEntityInteractAt
        )
        launchHandler(
            eventClass = PlayerArmorStandManipulateEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onArmorStandManipulate
        )
        launchHandler(
            eventClass = InventoryOpenEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onInventoryOpen
        )
    }
}
