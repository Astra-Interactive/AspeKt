package ru.astrainteractive.aspekt.module.gathering.command.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.gathering.command.GatheringLiteralArgumentBuilder
import ru.astrainteractive.aspekt.module.gathering.command.StartLiteralArgumentBuilder
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.usecase.FindGatheringStatusUseCase
import ru.astrainteractive.aspekt.module.gathering.usecase.StartGatheringUseCase
import ru.astrainteractive.aspekt.module.gathering.usecase.StopGatheringUseCase
import ru.astrainteractive.astralibs.command.api.registrar.registerWhenReady
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.klibs.kstorage.api.CachedKrate

internal class GatheringCommandModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule,
    settingsKrate: CachedKrate<GatheringSettings?>,
    findGatheringStatusUseCase: FindGatheringStatusUseCase,
    startGatheringUseCase: StartGatheringUseCase,
    stopGatheringUseCase: StopGatheringUseCase
) {
    private val moduleIoScope = coreModule.ioScope.coroutineContext.job
        .let(::SupervisorJob)
        .let(coreModule.ioScope.coroutineContext::plus)
        .let(::CoroutineScope)
    private val moduleUnconfinedScope = coreModule.unconfinedScope.coroutineContext.job
        .let(::SupervisorJob)
        .let(coreModule.unconfinedScope.coroutineContext::plus)
        .let(::CoroutineScope)

    private val nodes = buildList {
        GatheringLiteralArgumentBuilder(
            translationKrate = coreModule.translationKrate,
            scope = moduleIoScope,
            findGatheringStatusUseCase = findGatheringStatusUseCase,
            stopGatheringUseCase = stopGatheringUseCase,
            startLiteralArgumentBuilder = StartLiteralArgumentBuilder(
                translationKrate = coreModule.translationKrate,
                settingsKrate = settingsKrate,
                scope = moduleIoScope,
                startGatheringUseCase = startGatheringUseCase,
                multiplatformCommand = coreModule.multiplatformCommand,
                commandExceptionHandler = coreModule.commandExceptionHandler
            ),
            multiplatformCommand = coreModule.multiplatformCommand,
            commandExceptionHandler = coreModule.commandExceptionHandler
        ).create().run(::add)
    }

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            bukkitCoreModule.commandRegistrarContext.registerWhenReady(nodes, moduleUnconfinedScope)
        },
        onDisable = {
            moduleUnconfinedScope.cancel()
            moduleIoScope.cancel()
        }
    )
}
