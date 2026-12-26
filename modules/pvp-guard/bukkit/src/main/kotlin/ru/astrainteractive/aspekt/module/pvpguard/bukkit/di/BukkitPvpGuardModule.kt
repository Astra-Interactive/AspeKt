package ru.astrainteractive.aspekt.module.pvpguard.bukkit.di

import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.core.util.krateOf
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
import ru.astrainteractive.klibs.kstorage.api.asCachedMutableKrate
import java.io.File

class BukkitPvpGuardModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule,
    pvpGuardModule: PvpGuardModule
) {
    private val configKrate = coreModule.yamlFormat
        .krateOf(file = resolveConfigurationFile(coreModule.dataFolder), factory = ::PvpGuardConfiguration)
        .asCachedMutableKrate()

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
        crystalHitCache = crystalHitCache,
        mainScope = coreModule.mainScope,
        plugin = bukkitCoreModule.plugin
    )

    private val playerHarmListener = PlayerHarmListener(
        checkHarmForbiddenUseCase = checkHarmForbiddenUseCase,
        findCulpritUseCase = findCulpritUseCase,
        mainScope = coreModule.mainScope,
        plugin = bukkitCoreModule.plugin
    )

    private val respawnBlockListener = RespawnBlockListener(
        checkHarmForbiddenUseCase = checkHarmForbiddenUseCase,
        findCulpritUseCase = findCulpritUseCase,
        respawnBlockUseCache = respawnBlockUseCache,
        mainScope = coreModule.mainScope,
        plugin = bukkitCoreModule.plugin
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            igniterListener.onEnable()
            playerHarmListener.onEnable()
            respawnBlockListener.onEnable()
        },
        onReload = {
            configKrate.getValue()
            igniterListener.onEnable()
            playerHarmListener.onEnable()
            respawnBlockListener.onEnable()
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
