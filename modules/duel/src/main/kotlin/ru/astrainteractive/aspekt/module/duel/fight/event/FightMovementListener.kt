package ru.astrainteractive.aspekt.module.duel.fight.event

import org.bukkit.entity.Entity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityMountEvent
import org.bukkit.event.player.PlayerKickEvent
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerPortalEvent
import org.bukkit.event.player.PlayerTeleportEvent
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.model.MoveVerdict
import ru.astrainteractive.aspekt.module.duel.fight.util.canTeleport
import ru.astrainteractive.aspekt.module.duel.fight.util.concede
import ru.astrainteractive.aspekt.module.duel.fight.util.findTeleportItem
import ru.astrainteractive.aspekt.module.duel.fight.util.judgeMove
import ru.astrainteractive.aspekt.module.duel.util.toDuelLocation
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.event.EventListener

internal class FightMovementListener(private val fightCache: FightCache) : EventListener {

    private fun findFight(entity: Entity): Fight? = fightCache.findByFighter(PlayerId(entity.uniqueId))

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onMove(event: PlayerMoveEvent) {
        if (!event.hasChangedPosition()) return
        val fight = findFight(event.player) ?: return
        val verdict = judgeMove(
            fight = fight,
            from = event.from.toDuelLocation(),
            to = event.to.toDuelLocation()
        )
        when (verdict) {
            MoveVerdict.PASS -> Unit
            MoveVerdict.CANCEL -> event.isCancelled = true
            MoveVerdict.DEFEAT -> {
                event.isCancelled = true
                fightCache.save(fight.concede(PlayerId(event.player.uniqueId)))
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onTeleport(event: PlayerTeleportEvent) {
        val fight = findFight(event.player) ?: return
        val isAllowed = canTeleport(
            fight = fight,
            item = event.cause.findTeleportItem(),
            to = event.to.toDuelLocation()
        )
        if (!isAllowed) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onPortal(event: PlayerPortalEvent) {
        if (findFight(event.player) != null) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onMount(event: EntityMountEvent) {
        val fight = findFight(event.entity) ?: findFight(event.mount)
        if (fight != null) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onKick(event: PlayerKickEvent) {
        if (event.cause != PlayerKickEvent.Cause.FLYING_PLAYER) return
        if (findFight(event.player) != null) event.isCancelled = true
    }
}
