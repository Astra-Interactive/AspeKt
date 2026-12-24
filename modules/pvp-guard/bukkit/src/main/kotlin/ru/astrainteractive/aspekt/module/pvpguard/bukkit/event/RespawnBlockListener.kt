package ru.astrainteractive.aspekt.module.pvpguard.bukkit.event

import io.papermc.paper.event.entity.EntityKnockbackEvent
import io.papermc.paper.event.player.PlayerBedFailEnterEvent
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDamageByBlockEvent
import org.bukkit.event.player.PlayerInteractEvent
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.api.RespawnBlockUseCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmOrigin
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmSource
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.PlayerHarm
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.RespawnBlockUse
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase.CheckHarmForbiddenUseCase
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase.FindCulpritUseCase
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.isExplosionWithoutEntity
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.isRespawnBlock
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.selectPlayersAboard
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.willExplodeRespawnAnchor
import ru.astrainteractive.astralibs.event.EventListener

internal class RespawnBlockListener(
    private val checkHarmForbiddenUseCase: CheckHarmForbiddenUseCase,
    private val findCulpritUseCase: FindCulpritUseCase,
    private val respawnBlockUseCache: RespawnBlockUseCache
) : EventListener {

    private fun isForbidden(source: HarmSource, victim: Player): Boolean {
        val attackerId = findCulpritUseCase.invoke(HarmOrigin.RespawnBlock, Bukkit.getCurrentTick()) ?: return false
        val harm = PlayerHarm(
            source = source,
            attackerId = attackerId,
            victimId = PlayerId(victim.uniqueId)
        )
        return checkHarmForbiddenUseCase.invoke(harm)
    }

    private fun saveUse(player: Player) {
        val use = RespawnBlockUse(
            playerId = PlayerId(player.uniqueId),
            tick = Bukkit.getCurrentTick()
        )
        respawnBlockUseCache.saveLast(use)
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onAnchorUse(event: PlayerInteractEvent) {
        if (event.willExplodeRespawnAnchor()) saveUse(event.player)
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBedUse(event: PlayerBedFailEnterEvent) {
        if (event.willExplode) saveUse(event.player)
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    fun onRespawnBlockExplosion(event: EntityDamageByBlockEvent) {
        val victim = event.entity as? Player ?: return
        val explodedType = event.damagerBlockState?.type ?: return
        if (!explodedType.isRespawnBlock()) return
        if (isForbidden(HarmSource.BED_AND_ANCHOR, victim)) event.isCancelled = true
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    fun onRespawnBlockPush(event: EntityKnockbackEvent) {
        if (!event.isExplosionWithoutEntity()) return
        val isForbidden = event.entity.selectPlayersAboard().any { victim ->
            isForbidden(HarmSource.BED_AND_ANCHOR, victim) || isForbidden(HarmSource.WIND_CHARGE, victim)
        }
        if (isForbidden) event.isCancelled = true
    }
}
