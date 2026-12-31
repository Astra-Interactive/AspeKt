package ru.astrainteractive.aspekt.module.street.di

import org.bukkit.Bukkit
import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger

class StreetModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule
) {
    private val logger = JUtiltLogger("AspeKt-StreetModule")
    private val missingPlugins = listOf("HuskTowns", "FancyNpcs")
        .filterNot { name -> Bukkit.getPluginManager().isPluginEnabled(name) }

    val lifecycle: Lifecycle = if (missingPlugins.isEmpty()) {
        StreetPluginModule(coreModule, bukkitCoreModule).lifecycle
    } else {
        Lifecycle.Lambda(onEnable = { logger.warn { "The street module does nothing, not enabled: $missingPlugins" } })
    }
}
