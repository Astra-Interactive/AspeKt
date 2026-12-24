package ru.astrainteractive.aspekt.module.sit.di

import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.core.util.krateOf
import ru.astrainteractive.aspekt.module.sit.api.PlayerSeats
import ru.astrainteractive.aspekt.module.sit.bukkit.BukkitPlayerSeats
import ru.astrainteractive.aspekt.module.sit.command.di.SitCommandModule
import ru.astrainteractive.aspekt.module.sit.event.SitEvent
import ru.astrainteractive.aspekt.module.sit.model.SitConfiguration
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.klibs.kstorage.api.asCachedMutableKrate
import java.io.File

class SitModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule
) {
    private val sitConfigKrate = coreModule.yamlFormat
        .krateOf(file = resolveConfigurationFile(coreModule.dataFolder), factory = ::SitConfiguration)
        .asCachedMutableKrate()
    private val playerSeats: PlayerSeats = BukkitPlayerSeats(
        sitKrate = sitConfigKrate,
        translation = coreModule.translationKrate
    )

    private val sitEvent: SitEvent = SitEvent(sitKrate = sitConfigKrate, playerSeats = playerSeats)

    private val sitCommandModule = SitCommandModule(
        bukkitCoreModule = bukkitCoreModule,
        playerSeats = playerSeats,
        coreModule = coreModule
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            sitEvent.onEnable(bukkitCoreModule.plugin)
            sitCommandModule.lifecycle.onEnable()
        },
        onReload = {
            playerSeats.onDisable()
            sitConfigKrate.getValue()
        },
        onDisable = {
            sitCommandModule.lifecycle.onDisable()
            sitEvent.onDisable()
            playerSeats.onDisable()
        }
    )

    companion object {
        fun resolveConfigurationFile(dataFolder: File): File = dataFolder.resolve("sit.yml")
    }
}
