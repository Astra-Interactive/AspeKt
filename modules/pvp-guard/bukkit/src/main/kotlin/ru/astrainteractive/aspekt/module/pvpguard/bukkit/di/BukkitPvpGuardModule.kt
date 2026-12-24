package ru.astrainteractive.aspekt.module.pvpguard.bukkit.di

import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.pvpguard.api.di.PvpGuardModule
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.event.IgniterListener
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.event.PlayerHarmListener
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.event.RespawnBlockListener
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory.InMemoryCrystalHitCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory.InMemoryIgniterCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory.InMemoryRespawnBlockUseCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.memory.InMemoryTntPrimingCache
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.model.PvpGuardConfiguration
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase.CheckHarmForbiddenUseCase
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.usecase.FindCulpritUseCase
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.util.parseOrWriteIntoDefault
import ru.astrainteractive.klibs.kstorage.api.asCachedMutableKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import java.io.File

class BukkitPvpGuardModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule,
    pvpGuardModule: PvpGuardModule
) {
    private val configKrate = DefaultMutableKrate(
        factory = ::PvpGuardConfiguration,
        loader = {
            coreModule.yamlFormat.parseOrWriteIntoDefault(
                file = resolveConfigurationFile(coreModule.dataFolder),
                logger = JUtiltLogger("AspeKt-PvpGuard"),
                default = ::PvpGuardConfiguration
            )
        }
    ).asCachedMutableKrate()

    private val checkHarmForbiddenUseCase = CheckHarmForbiddenUseCase(
        configKrate = configKrate,
        allowedPairCache = pvpGuardModule.allowedPairCache
    )

    private val igniterCache = InMemoryIgniterCache()
    private val crystalHitCache = InMemoryCrystalHitCache()
    private val respawnBlockUseCache = InMemoryRespawnBlockUseCache()

    private val findCulpritUseCase = FindCulpritUseCase(
        igniterCache = igniterCache,
        crystalHitCache = crystalHitCache,
        respawnBlockUseCache = respawnBlockUseCache
    )

    private val igniterListener = IgniterListener(
        findCulpritUseCase = findCulpritUseCase,
        igniterCache = igniterCache,
        tntPrimingCache = InMemoryTntPrimingCache(),
        crystalHitCache = crystalHitCache
    )

    private val playerHarmListener = PlayerHarmListener(
        checkHarmForbiddenUseCase = checkHarmForbiddenUseCase,
        findCulpritUseCase = findCulpritUseCase
    )

    private val respawnBlockListener = RespawnBlockListener(
        checkHarmForbiddenUseCase = checkHarmForbiddenUseCase,
        findCulpritUseCase = findCulpritUseCase,
        respawnBlockUseCache = respawnBlockUseCache
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            igniterListener.onEnable(bukkitCoreModule.plugin)
            playerHarmListener.onEnable(bukkitCoreModule.plugin)
            respawnBlockListener.onEnable(bukkitCoreModule.plugin)
        },
        onReload = {
            configKrate.getValue()
        },
        onDisable = {
            respawnBlockListener.onDisable()
            playerHarmListener.onDisable()
            igniterListener.onDisable()
        }
    )

    companion object {
        fun resolveConfigurationFile(dataFolder: File): File = dataFolder.resolve("pvp_guard.yml")
    }
}
