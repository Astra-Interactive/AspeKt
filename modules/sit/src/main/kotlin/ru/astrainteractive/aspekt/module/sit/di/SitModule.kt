package ru.astrainteractive.aspekt.module.sit.di

import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.sit.api.PlayerSeats
import ru.astrainteractive.aspekt.module.sit.bukkit.BukkitPlayerSeats
import ru.astrainteractive.aspekt.module.sit.command.di.SitCommandModule
import ru.astrainteractive.aspekt.module.sit.event.SitEvent
import ru.astrainteractive.astralibs.lifecycle.Lifecycle

class SitModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule
) {
    private val playerSeats: PlayerSeats = BukkitPlayerSeats(translation = coreModule.translationKrate)

    private val sitEvent: SitEvent = SitEvent(playerSeats = playerSeats)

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
        onReload = { playerSeats.onDisable() },
        onDisable = {
            sitCommandModule.lifecycle.onDisable()
            sitEvent.onDisable()
            playerSeats.onDisable()
        }
    )
}
