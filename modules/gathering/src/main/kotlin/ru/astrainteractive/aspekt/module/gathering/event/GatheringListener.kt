package ru.astrainteractive.aspekt.module.gathering.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.job
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.module.gathering.api.GatheringBarDisplay
import ru.astrainteractive.astralibs.event.flowEvent
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class GatheringListener(
    private val plugin: Plugin,
    private val barDisplay: GatheringBarDisplay,
    mainScope: CoroutineScope
) : Logger by JUtiltLogger("AspeKt-GatheringListener") {
    private val listenerScope = mainScope.coroutineContext.job
        .let(::SupervisorJob)
        .let(mainScope.coroutineContext::plus)
        .let(::CoroutineScope)

    private fun updateViewers(event: Event) {
        when (event) {
            is PlayerJoinEvent -> barDisplay.showTo(event.player.uniqueId)
            is PlayerQuitEvent -> barDisplay.forget(event.player.uniqueId)
        }
    }

    fun onEnable() {
        merge(
            flowEvent<PlayerJoinEvent>(plugin, EventPriority.MONITOR),
            flowEvent<PlayerQuitEvent>(plugin, EventPriority.MONITOR)
        )
            .onEach { event ->
                runCatching { updateViewers(event) }
                    .onFailure { t -> error(t) { "The bar is not updated on ${event.eventName}" } }
            }
            .launchIn(listenerScope)
    }

    fun onDisable() {
        listenerScope.cancel()
    }
}
