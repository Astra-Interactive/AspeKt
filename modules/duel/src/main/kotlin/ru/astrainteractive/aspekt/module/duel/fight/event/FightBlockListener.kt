package ru.astrainteractive.aspekt.module.duel.fight.event

import kotlinx.coroutines.CoroutineScope
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.entity.EntityPlaceEvent
import org.bukkit.event.player.PlayerBucketEmptyEvent
import org.bukkit.event.player.PlayerBucketFillEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class FightBlockListener(
    private val fightCache: FightCache,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-FightBlockListener"
) {

    private fun isFighter(player: Player?): Boolean {
        return player != null && fightCache.findByFighter(PlayerId(player.uniqueId)) != null
    }

    private fun onBlockPlace(event: BlockPlaceEvent) {
        if (isFighter(event.player)) event.isCancelled = true
    }

    private fun onBlockBreak(event: BlockBreakEvent) {
        if (isFighter(event.player)) event.isCancelled = true
    }

    private fun onEntityPlace(event: EntityPlaceEvent) {
        if (isFighter(event.player)) event.isCancelled = true
    }

    private fun onBucketEmpty(event: PlayerBucketEmptyEvent) {
        if (isFighter(event.player)) event.isCancelled = true
    }

    private fun onBucketFill(event: PlayerBucketFillEvent) {
        if (isFighter(event.player)) event.isCancelled = true
    }

    override fun subscribe() {
        launchHandler(
            eventClass = BlockPlaceEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onBlockPlace
        )
        launchHandler(
            eventClass = BlockBreakEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onBlockBreak
        )
        launchHandler(
            eventClass = EntityPlaceEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onEntityPlace
        )
        launchHandler(
            eventClass = PlayerBucketEmptyEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onBucketEmpty
        )
        launchHandler(
            eventClass = PlayerBucketFillEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onBucketFill
        )
    }
}
