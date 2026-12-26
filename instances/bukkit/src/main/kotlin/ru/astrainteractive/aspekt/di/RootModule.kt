@file:Suppress("RootModuleConstruction")

package ru.astrainteractive.aspekt.di

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import ru.astrainteractive.aspekt.command.api.di.CommandsModule
import ru.astrainteractive.aspekt.command.bukkit.di.BukkitCommandsModule
import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.api.brigadier.command.PaperMultiplatformCommands
import ru.astrainteractive.astralibs.command.api.registrar.PaperCommandRegistrarContext
import ru.astrainteractive.astralibs.coroutines.DefaultBukkitDispatchers
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.lifecycle.LifecyclePlugin
import ru.astrainteractive.astralibs.server.bridge.BukkitPlatformServer

internal class RootModule(plugin: LifecyclePlugin) {
    private val coreModule: CoreModule = CoreModule(
        dataFolder = plugin.dataFolder,
        dispatchers = DefaultBukkitDispatchers(plugin),
        platformServer = BukkitPlatformServer(),
        multiplatformCommand = MultiplatformCommand(PaperMultiplatformCommands()),
        commandRegistrarContextFactory = { coroutineScope -> PaperCommandRegistrarContext(coroutineScope, plugin) }
    )
    private val bukkitCoreModule: BukkitCoreModule = BukkitCoreModule(plugin = plugin, mainScope = coreModule.mainScope)

    private val bukkitCommandsModule by lazy {
        BukkitCommandsModule(bukkitCoreModule = bukkitCoreModule, coreModule = coreModule)
    }
    private val commandModule by lazy {
        CommandsModule(coreModule = coreModule, lifecyclePlugin = plugin)
    }
    private val featureModules = FeatureModules(coreModule = coreModule, bukkitCoreModule = bukkitCoreModule)

    private val lifecycles: List<Lifecycle>
        get() = listOf(
            coreModule.lifecycle,
            bukkitCoreModule.lifecycle,
            bukkitCommandsModule.lifecycle,
            commandModule.lifecycle,
            featureModules.lifecycle
        )

    val lifecycle = Lifecycle.Lambda(
        onEnable = {
            lifecycles.forEach(Lifecycle::onEnable)
        },
        onReload = {
            lifecycles.forEach(Lifecycle::onReload)
            Bukkit.getOnlinePlayers().forEach(Player::closeInventory)
        },
        onDisable = {
            lifecycles.reversed().forEach(Lifecycle::onDisable)
            HandlerList.unregisterAll(bukkitCoreModule.plugin)
            Bukkit.getOnlinePlayers().forEach(Player::closeInventory)
        }
    )
}
