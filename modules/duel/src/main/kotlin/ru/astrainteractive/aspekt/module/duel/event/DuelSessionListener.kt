package ru.astrainteractive.aspekt.module.duel.event

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import ru.astrainteractive.aspekt.module.duel.fight.usecase.DisconnectPlayerUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.AdmitPlayerUseCase
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.event.EventListener

internal class DuelSessionListener(
    private val admitPlayerUseCase: AdmitPlayerUseCase,
    private val disconnectPlayerUseCase: DisconnectPlayerUseCase
) : EventListener {

    @EventHandler(priority = EventPriority.HIGHEST)
    fun onJoin(event: PlayerJoinEvent) {
        admitPlayerUseCase.invoke(PlayerId(event.player.uniqueId))
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onQuit(event: PlayerQuitEvent) {
        disconnectPlayerUseCase.invoke(PlayerId(event.player.uniqueId))
    }
}
