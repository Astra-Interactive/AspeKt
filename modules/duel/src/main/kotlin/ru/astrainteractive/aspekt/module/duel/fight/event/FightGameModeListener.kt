package ru.astrainteractive.aspekt.module.duel.fight.event

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerGameModeChangeEvent
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.util.isOver
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.event.EventListener

internal class FightGameModeListener(private val fightCache: FightCache) : EventListener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onGameModeChange(event: PlayerGameModeChangeEvent) {
        val fight = fightCache.findByFighter(PlayerId(event.player.uniqueId)) ?: return
        if (!fight.stage.isOver()) event.isCancelled = true
    }
}
