package ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase

import ru.astrainteractive.aspekt.module.pvpguard.api.api.AllowedPairCache
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.PlayerHarm
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.PvpGuardConfiguration
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.util.isProtectedFrom
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class CheckHarmForbiddenUseCase(
    configKrate: CachedKrate<PvpGuardConfiguration>,
    private val allowedPairCache: AllowedPairCache
) {
    private val config by configKrate

    operator fun invoke(harm: PlayerHarm): Boolean {
        if (harm.attackerId == harm.victimId) return false
        if (!config.protection.isProtectedFrom(harm.source)) return false
        return !allowedPairCache.isAllowed(PlayerPair(harm.attackerId, harm.victimId))
    }
}
