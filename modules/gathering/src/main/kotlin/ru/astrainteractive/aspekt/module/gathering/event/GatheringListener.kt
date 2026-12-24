package ru.astrainteractive.aspekt.module.gathering.event

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import ru.astrainteractive.aspekt.module.gathering.api.GatheringBarDisplay
import ru.astrainteractive.astralibs.event.EventListener

internal class GatheringListener(
    private val barDisplay: GatheringBarDisplay
) : EventListener {
    @EventHandler(priority = EventPriority.MONITOR)
    fun onJoin(e: PlayerJoinEvent) {
        barDisplay.showTo(e.player.uniqueId)
    }

    @EventHandler(priority = EventPriority.MONITOR)
    fun onQuit(e: PlayerQuitEvent) {
        barDisplay.forget(e.player.uniqueId)
    }
}
