package ru.astrainteractive.aspekt.module.duel.event

import kotlinx.coroutines.CoroutineScope
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.module.duel.fight.usecase.DisconnectPlayerUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.AdmitPlayerUseCase
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class DuelSessionListener(
    private val admitPlayerUseCase: AdmitPlayerUseCase,
    private val disconnectPlayerUseCase: DisconnectPlayerUseCase,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-DuelSessionListener"
) {

    private fun onJoin(event: PlayerJoinEvent) {
        admitPlayerUseCase.invoke(PlayerId(event.player.uniqueId))
    }

    private fun onQuit(event: PlayerQuitEvent) {
        disconnectPlayerUseCase.invoke(PlayerId(event.player.uniqueId))
    }

    override fun subscribe() {
        launchHandler(
            eventClass = PlayerJoinEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = false,
            handle = ::onJoin
        )
        launchHandler(
            eventClass = PlayerQuitEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = false,
            handle = ::onQuit
        )
    }
}
