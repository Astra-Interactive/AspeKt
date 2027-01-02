package ru.astrainteractive.aspekt.module.duel.di

import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.pvpguard.api.di.PvpGuardModule
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.io.File

class DuelModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule,
    pvpGuardModule: PvpGuardModule
) : Logger by JUtiltLogger("AspeKt-DuelModule") {
    private val duelDataModule = DuelDataModule(coreModule)
    private val duelUseCaseModule = DuelUseCaseModule(
        coreModule = coreModule,
        duelDataModule = duelDataModule,
        pvpGuardModule = pvpGuardModule
    )
    private val duelEventModule = DuelEventModule(
        coreModule = coreModule,
        bukkitCoreModule = bukkitCoreModule,
        duelDataModule = duelDataModule,
        duelUseCaseModule = duelUseCaseModule
    )
    private val duelCommandModule = DuelCommandModule(
        coreModule = coreModule,
        bukkitCoreModule = bukkitCoreModule,
        duelDataModule = duelDataModule,
        duelUseCaseModule = duelUseCaseModule
    )
    private val papiIntegrationModule = PapiIntegrationModule(
        duelDataModule = duelDataModule,
        pluginStatusProvider = bukkitCoreModule.pluginStatusProvider
    )
    private val duelTaskModule = DuelTaskModule(coreModule, duelUseCaseModule)

    private val disableSteps = listOf(
        duelTaskModule.lifecycle,
        Lifecycle.Lambda(onDisable = { duelUseCaseModule.stopDuelsUseCase.invoke() }),
        Lifecycle.Lambda(onDisable = { duelUseCaseModule.endFightUseCase.invoke() }),
        Lifecycle.Lambda(onDisable = { duelUseCaseModule.recoverPlayersUseCase.invoke() }),
        duelEventModule.lifecycle,
        duelDataModule.lifecycle,
        duelCommandModule.lifecycle,
        papiIntegrationModule.lifecycle
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            duelUseCaseModule.reloadDuelsUseCase.invoke()
            duelEventModule.lifecycle.onEnable()
            duelCommandModule.lifecycle.onEnable()
            papiIntegrationModule.lifecycle.onEnable()
            duelTaskModule.lifecycle.onEnable()
        },
        onReload = {
            duelUseCaseModule.reloadDuelsUseCase.invoke()
            duelUseCaseModule.endFightUseCase.invoke()
            duelUseCaseModule.closeQueueUseCase.invoke()
        },
        onDisable = {
            disableSteps.forEach { step ->
                runCatching(step::onDisable)
                    .onFailure { t -> error(t) { "A step of switching the duels off failed" } }
            }
        }
    )

    companion object {
        fun resolveConfigurationFile(dataFolder: File): File = dataFolder.resolve("duel.yml")
    }
}
