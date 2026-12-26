@file:Suppress("RootModuleConstruction")

package ru.astrainteractive.aspekt.di

import net.minecraftforge.fml.loading.FMLPaths
import ru.astrainteractive.aspekt.command.api.di.CommandsModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.brigadier.command.MinecraftMultiplatformCommands
import ru.astrainteractive.astralibs.command.registrar.ForgeCommandRegistrarContext
import ru.astrainteractive.astralibs.coroutines.MinecraftDispatchers
import ru.astrainteractive.astralibs.lifecycle.ForgeLifecycleServer
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.server.bridge.MinecraftPlatformServer
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.io.File

internal class RootModule(
    forgeLifecycleServer: ForgeLifecycleServer
) : Logger by JUtiltLogger("AspeKt-RootModuleImpl") {
    private val dataFolder by lazy {
        FMLPaths.CONFIGDIR.get()
            .resolve("AspeKt")
            .toAbsolutePath()
            .toFile()
            .also(File::mkdirs)
    }

    private val coreModule = CoreModule(
        dataFolder = dataFolder,
        dispatchers = MinecraftDispatchers(),
        platformServer = MinecraftPlatformServer,
        multiplatformCommand = MultiplatformCommand(MinecraftMultiplatformCommands()),
        commandRegistrarContextFactory = ::ForgeCommandRegistrarContext
    )
    private val commandModule by lazy {
        CommandsModule(coreModule = coreModule, lifecyclePlugin = forgeLifecycleServer)
    }
    private val featureModules = FeatureModules(coreModule = coreModule)

    private val lifecycles: List<Lifecycle>
        get() = listOf(
            coreModule.lifecycle,
            commandModule.lifecycle,
            featureModules.lifecycle
        )

    val lifecycle = Lifecycle.Lambda(
        onEnable = {
            lifecycles.forEach(Lifecycle::onEnable)
        },
        onReload = {
            lifecycles.forEach(Lifecycle::onReload)
        },
        onDisable = {
            lifecycles.reversed().forEach(Lifecycle::onDisable)
        }
    )
}
