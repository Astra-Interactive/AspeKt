package ru.astrainteractive.aspekt.module.duel.fight.event

import kotlinx.coroutines.CoroutineScope
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerGameModeChangeEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.util.isOver
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class FightGameModeListener(
    private val fightCache: FightCache,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-FightGameModeListener"
) {

    private fun onGameModeChange(event: PlayerGameModeChangeEvent) {
        val fight = fightCache.findByFighter(PlayerId(event.player.uniqueId)) ?: return
        if (!fight.stage.isOver()) event.isCancelled = true
    }

    override fun subscribe() {
        launchHandler(
            eventClass = PlayerGameModeChangeEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onGameModeChange
        )
    }
}
