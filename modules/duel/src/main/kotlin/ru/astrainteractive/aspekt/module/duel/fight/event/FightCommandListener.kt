package ru.astrainteractive.aspekt.module.duel.fight.event

import kotlinx.coroutines.CoroutineScope
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerCommandPreprocessEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.module.duel.api.DuelNotifier
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.util.isCommandAllowed
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class FightCommandListener(
    private val fightCache: FightCache,
    private val duelNotifier: DuelNotifier,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-FightCommandListener"
) {

    private fun onCommand(event: PlayerCommandPreprocessEvent) {
        val id = PlayerId(event.player.uniqueId)
        val fight = fightCache.findByFighter(id) ?: return
        if (isCommandAllowed(event.message, fight.rules.commands.allowed)) return
        event.isCancelled = true
        duelNotifier.send(id, DuelNotice.CommandBlocked)
    }

    override fun subscribe() {
        launchHandler(
            eventClass = PlayerCommandPreprocessEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onCommand
        )
    }
}
