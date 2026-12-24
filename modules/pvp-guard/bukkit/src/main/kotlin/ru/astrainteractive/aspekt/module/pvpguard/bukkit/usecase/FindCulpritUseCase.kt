package ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.api.CrystalHitCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.api.IgniterCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.api.RespawnBlockUseCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.HarmOrigin

internal class FindCulpritUseCase(
    private val igniterCache: IgniterCache,
    private val crystalHitCache: CrystalHitCache,
    private val respawnBlockUseCache: RespawnBlockUseCache
) {
    operator fun invoke(origin: HarmOrigin, tick: Int): PlayerId? {
        return when (origin) {
            is HarmOrigin.Damager -> {
                val crystalHit = crystalHitCache.findLast()?.takeIf { hit -> hit.tick == tick }
                origin.ownerId
                    ?: igniterCache.find(origin.id)
                    ?: crystalHit?.takeIf { hit -> hit.crystalId == origin.id }?.playerId
            }

            HarmOrigin.RespawnBlock -> {
                respawnBlockUseCache.findLast()?.takeIf { use -> use.tick == tick }?.playerId
            }
        }
    }
}
