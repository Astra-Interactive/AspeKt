package ru.astrainteractive.aspekt.command.api.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.core.plugin.model.PluginPermission
import ru.astrainteractive.astralibs.command.api.registrar.registerWhenReady
import ru.astrainteractive.astralibs.command.api.reload.reloadCommand
import ru.astrainteractive.astralibs.lifecycle.Lifecycle

class CommandsModule(
    coreModule: CoreModule,
    lifecyclePlugin: Lifecycle
) {
    private val moduleUnconfinedScope = coreModule.unconfinedScope.coroutineContext
        .plus(SupervisorJob())
        .let(::CoroutineScope)

    private val nodes = listOf(
        coreModule.multiplatformCommand.reloadCommand(
            alias = "aesreload",
            permission = PluginPermission.RELOAD,
            lifecycle = lifecyclePlugin,
            messagesProvider = { coreModule.translationKrate.cachedValue.reload }
        )
    )

    @Suppress("TrivialLambdaReference")
    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            coreModule.commandRegistrarContext.registerWhenReady(nodes, moduleUnconfinedScope)
        },
        onDisable = {
            moduleUnconfinedScope.cancel()
        }
    )
}
