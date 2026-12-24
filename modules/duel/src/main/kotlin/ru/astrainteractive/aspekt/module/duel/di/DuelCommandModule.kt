package ru.astrainteractive.aspekt.module.duel.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.duel.command.DuelLiteralArgumentBuilder
import ru.astrainteractive.aspekt.module.duel.command.SetPointCommandExecutor
import ru.astrainteractive.astralibs.command.api.registrar.registerWhenReady
import ru.astrainteractive.astralibs.lifecycle.Lifecycle

internal class DuelCommandModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule,
    duelDataModule: DuelDataModule,
    duelUseCaseModule: DuelUseCaseModule
) {
    private val moduleUnconfinedScope = CoroutineScope(
        coreModule.unconfinedScope.coroutineContext + SupervisorJob()
    )
    private val moduleMainScope = coreModule.mainScope.coroutineContext.job
        .let(::SupervisorJob)
        .let(coreModule.mainScope.coroutineContext::plus)
        .let(::CoroutineScope)
    private val setPointCommandExecutor = SetPointCommandExecutor(
        translationKrate = coreModule.translationKrate,
        setArenaPointUseCase = duelUseCaseModule.setArenaPointUseCase,
        fighterGateway = duelDataModule.fighterGateway,
        mainScope = moduleMainScope
    )
    private val nodes = listOf(
        DuelLiteralArgumentBuilder(
            translationKrate = coreModule.translationKrate,
            joinQueueUseCase = duelUseCaseModule.joinQueueUseCase,
            leaveDuelUseCase = duelUseCaseModule.leaveDuelUseCase,
            setPointCommandExecutor = setPointCommandExecutor,
            multiplatformCommand = coreModule.multiplatformCommand,
            commandExceptionHandler = coreModule.commandExceptionHandler
        ).create()
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            bukkitCoreModule.commandRegistrarContext.registerWhenReady(nodes, moduleUnconfinedScope)
        },
        onDisable = {
            moduleUnconfinedScope.cancel()
            moduleMainScope.cancel()
        }
    )
}
