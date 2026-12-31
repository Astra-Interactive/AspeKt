package ru.astrainteractive.aspekt.module.street.command.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.street.command.StreetLiteralArgumentBuilder
import ru.astrainteractive.aspekt.module.street.npc.api.StreetNpcGateway
import ru.astrainteractive.aspekt.module.street.npc.usecase.PlaceStreetNpcUseCase
import ru.astrainteractive.aspekt.module.street.plot.usecase.ClaimPlotUseCase
import ru.astrainteractive.astralibs.command.api.registrar.registerWhenReady
import ru.astrainteractive.astralibs.lifecycle.Lifecycle

internal class StreetCommandModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule,
    claimPlotUseCase: ClaimPlotUseCase,
    placeStreetNpcUseCase: PlaceStreetNpcUseCase,
    npcGateway: StreetNpcGateway
) {
    private val moduleUnconfinedScope = coreModule.unconfinedScope.coroutineContext.job
        .let(::SupervisorJob)
        .let(coreModule.unconfinedScope.coroutineContext::plus)
        .let(::CoroutineScope)

    private val nodes = buildList {
        StreetLiteralArgumentBuilder(
            translationKrate = coreModule.translationKrate,
            claimPlotUseCase = claimPlotUseCase,
            placeStreetNpcUseCase = placeStreetNpcUseCase,
            npcGateway = npcGateway,
            multiplatformCommand = coreModule.multiplatformCommand,
            commandExceptionHandler = coreModule.commandExceptionHandler
        ).build().run(::add)
    }

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            bukkitCoreModule.commandRegistrarContext.registerWhenReady(nodes, moduleUnconfinedScope)
        },
        onDisable = {
            moduleUnconfinedScope.cancel()
        }
    )
}
