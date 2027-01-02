package ru.astrainteractive.aspekt.core.di

import kotlinx.coroutines.CoroutineScope
import ru.astrainteractive.aspekt.core.economy.vault.CurrencyEconomyFacadeResolver
import ru.astrainteractive.astralibs.command.api.registrar.PaperCommandRegistrarContext
import ru.astrainteractive.astralibs.economy.EconomyFacadeResolver
import ru.astrainteractive.astralibs.economy.VaultEconomyFacadeResolver
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.lifecycle.LifecyclePlugin
import ru.astrainteractive.astralibs.menu.event.DefaultInventoryClickEvent
import ru.astrainteractive.astralibs.server.plugin.PluginStatusProvider
import ru.astrainteractive.astralibs.server.plugin.asPluginStatusProvider
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger

class BukkitCoreModule(
    val plugin: LifecyclePlugin,
    mainScope: CoroutineScope
) {
    private val eventListener = EventListener.Default()
    private val inventoryClickEventListener = DefaultInventoryClickEvent()
    val pluginStatusProvider: PluginStatusProvider = plugin.server.pluginManager.asPluginStatusProvider()
    val economyFacadeResolver: EconomyFacadeResolver = CurrencyEconomyFacadeResolver(
        plugin = plugin,
        pluginStatusProvider = pluginStatusProvider,
        fallback = VaultEconomyFacadeResolver(
            plugin = plugin,
            pluginStatusProvider = pluginStatusProvider,
            logger = JUtiltLogger("VaultEconomyFacadeResolver")
        )
    )
    val commandRegistrarContext = PaperCommandRegistrarContext(mainScope = mainScope, plugin = plugin)

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            inventoryClickEventListener.onEnable(plugin)
            eventListener.onEnable(plugin)
        },
        onDisable = {
            eventListener.onDisable()
            inventoryClickEventListener.onDisable()
        }
    )
}
