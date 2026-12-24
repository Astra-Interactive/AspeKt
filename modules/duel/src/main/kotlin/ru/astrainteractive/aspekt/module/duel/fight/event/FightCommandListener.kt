package ru.astrainteractive.aspekt.module.duel.fight.event

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerCommandPreprocessEvent
import ru.astrainteractive.aspekt.module.duel.api.DuelNotifier
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.util.isCommandAllowed
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.event.EventListener

internal class FightCommandListener(
    private val fightCache: FightCache,
    private val duelNotifier: DuelNotifier
) : EventListener {

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    fun onCommand(event: PlayerCommandPreprocessEvent) {
        val id = PlayerId(event.player.uniqueId)
        val fight = fightCache.findByFighter(id) ?: return
        if (isCommandAllowed(event.message, fight.rules.commands.allowed)) return
        event.isCancelled = true
        duelNotifier.send(id, DuelNotice.CommandBlocked)
    }
}
