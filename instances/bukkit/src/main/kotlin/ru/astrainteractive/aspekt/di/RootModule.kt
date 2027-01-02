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
import ru.astrainteractive.astralibs.lifecycle.asLifecycle
import ru.astrainteractive.astralibs.server.bridge.BukkitPlatformServer
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class RootModule(plugin: LifecyclePlugin) : Logger by JUtiltLogger("AspeKt-RootModule") {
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

    private val composite: Lifecycle by lazy {
        listOf(
            coreModule.lifecycle,
            bukkitCoreModule.lifecycle,
            bukkitCommandsModule.lifecycle,
            commandModule.lifecycle,
            featureModules.lifecycle
        ).asLifecycle(logger = this)
    }

    val lifecycle = Lifecycle.Lambda(
        onEnable = {
            composite.onEnable()
        },
        onReload = {
            composite.onReload()
            Bukkit.getOnlinePlayers().forEach(Player::closeInventory)
        },
        onDisable = {
            composite.onDisable()
            HandlerList.unregisterAll(bukkitCoreModule.plugin)
            Bukkit.getOnlinePlayers().forEach(Player::closeInventory)
        }
    )
}
