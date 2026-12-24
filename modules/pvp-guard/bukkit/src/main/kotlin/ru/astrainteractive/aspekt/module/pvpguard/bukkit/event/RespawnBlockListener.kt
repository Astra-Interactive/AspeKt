package ru.astrainteractive.aspekt.module.pvpguard.bukkit.event

import io.papermc.paper.event.entity.EntityKnockbackEvent
import io.papermc.paper.event.player.PlayerBedFailEnterEvent
import kotlinx.coroutines.CoroutineScope
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDamageByBlockEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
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
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class RespawnBlockListener(
    private val checkHarmForbiddenUseCase: CheckHarmForbiddenUseCase,
    private val findCulpritUseCase: FindCulpritUseCase,
    private val respawnBlockUseCache: RespawnBlockUseCache,
    mainScope: CoroutineScope,
    plugin: Plugin
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-PvpGuard"
) {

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
        val use = RespawnBlockUse(playerId = PlayerId(player.uniqueId), tick = Bukkit.getCurrentTick())
        respawnBlockUseCache.saveLast(use)
    }

    private fun onAnchorUse(event: PlayerInteractEvent) {
        if (event.willExplodeRespawnAnchor()) saveUse(event.player)
    }

    private fun onBedUse(event: PlayerBedFailEnterEvent) {
        if (event.willExplode) saveUse(event.player)
    }

    private fun onRespawnBlockExplosion(event: EntityDamageByBlockEvent) {
        val victim = event.entity.tryCast<Player>() ?: return
        val explodedType = event.damagerBlockState?.type ?: return
        if (!explodedType.isRespawnBlock()) return
        if (isForbidden(HarmSource.BED_AND_ANCHOR, victim)) event.isCancelled = true
    }

    private fun onRespawnBlockPush(event: EntityKnockbackEvent) {
        if (!event.isExplosionWithoutEntity()) return
        val isForbidden = event.entity.selectPlayersAboard().any { victim ->
            isForbidden(HarmSource.BED_AND_ANCHOR, victim) || isForbidden(HarmSource.WIND_CHARGE, victim)
        }
        if (isForbidden) event.isCancelled = true
    }

    override fun subscribe() {
        launchHandler(
            eventClass = PlayerInteractEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = true,
            handle = ::onAnchorUse
        )
        launchHandler(
            eventClass = PlayerBedFailEnterEvent::class,
            eventPriority = EventPriority.MONITOR,
            ignoreCancelled = true,
            handle = ::onBedUse
        )
        launchHandler(
            eventClass = EntityDamageByBlockEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onRespawnBlockExplosion
        )
        launchHandler(
            eventClass = EntityKnockbackEvent::class,
            eventPriority = EventPriority.LOWEST,
            ignoreCancelled = true,
            handle = ::onRespawnBlockPush
        )
    }
}
