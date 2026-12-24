package ru.astrainteractive.aspekt.module.duel.fight.event

import kotlinx.coroutines.CoroutineScope
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.DamageVerdict
import ru.astrainteractive.aspekt.module.duel.fight.model.DuelDamage
import ru.astrainteractive.aspekt.module.duel.fight.util.concede
import ru.astrainteractive.aspekt.module.duel.fight.util.isUnstoppable
import ru.astrainteractive.aspekt.module.duel.fight.util.judgeDamage
import ru.astrainteractive.aspekt.module.duel.fight.util.toOrigin
import ru.astrainteractive.aspekt.module.duel.ticket.api.StrayItemGateway
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class FightDamageListener(
    private val fightCache: FightCache,
    private val ticketRepository: TicketRepository,
    private val strayItemGateway: StrayItemGateway,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-FightDamageListener"
) {

    private fun onDamage(event: EntityDamageEvent) {
        val player = event.entity.tryCast<Player>() ?: return
        val id = PlayerId(player.uniqueId)
        val fight = fightCache.findByFighter(id)
        if (fight == null) {
            if (!event.cause.isUnstoppable() && ticketRepository.hasTicket(id)) event.isCancelled = true
            return
        }
        val damage = DuelDamage(
            targetId = id,
            origin = event.toOrigin(),
            amount = event.finalDamage,
            health = player.health
        )
        val verdict = judgeDamage(fight, damage)
        event.isCancelled = verdict != DamageVerdict.PASS
        if (verdict != DamageVerdict.LETHAL) return
        info { "The hit of cause ${event.cause} on ${player.uniqueId} is lethal and is cancelled" }
        fightCache.save(fight.concede(id))
    }

    private fun onDeath(event: PlayerDeathEvent) {
        val id = PlayerId(event.entity.uniqueId)
        if (!ticketRepository.hasTicket(id)) return
        warn { "${id.uuid} died in a duel, the items and the experience are kept" }
        strayItemGateway.collectHeldItems(id)
        event.keepInventory = true
        event.keepLevel = true
        event.drops.clear()
        event.droppedExp = 0
        event.setShouldDropExperience(false)
        fightCache.findByFighter(id)?.let { fight -> fightCache.save(fight.concede(id)) }
    }

    override fun subscribe() {
        launchHandler(
            eventClass = EntityDamageEvent::class,
            eventPriority = EventPriority.HIGHEST,
            ignoreCancelled = true,
            handle = ::onDamage
        )
        launchHandler(
            eventClass = PlayerDeathEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = false,
            handle = ::onDeath
        )
    }
}
