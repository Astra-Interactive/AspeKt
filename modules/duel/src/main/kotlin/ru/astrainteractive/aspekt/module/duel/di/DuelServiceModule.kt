package ru.astrainteractive.aspekt.module.duel.di

import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.duel.service.FightServiceTask
import ru.astrainteractive.aspekt.module.duel.service.RecoveryServiceTask
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.service.IntervalService
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

internal class DuelServiceModule(
    coreModule: CoreModule,
    duelUseCaseModule: DuelUseCaseModule
) {
    private val fightService = IntervalService(
        interval = FIGHT_INTERVAL,
        scope = coreModule.mainScope,
        logger = JUtiltLogger("AspeKt-DuelFightService"),
        task = FightServiceTask(
            holdFightersUseCase = duelUseCaseModule.holdFightersUseCase,
            advanceFightUseCase = duelUseCaseModule.advanceFightUseCase,
            endFightUseCase = duelUseCaseModule.endFightUseCase,
            closeQueueUseCase = duelUseCaseModule.closeQueueUseCase,
            selectNextPairUseCase = duelUseCaseModule.selectNextPairUseCase,
            startFightUseCase = duelUseCaseModule.startFightUseCase
        )
    )
    private val recoveryService = IntervalService(
        interval = RECOVERY_INTERVAL,
        scope = coreModule.mainScope,
        logger = JUtiltLogger("AspeKt-DuelRecoveryService"),
        task = RecoveryServiceTask(duelUseCaseModule.recoverPlayersUseCase)
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            fightService.onEnable()
            recoveryService.onEnable()
        },
        onDisable = {
            recoveryService.onDisable()
            fightService.onDisable()
        }
    )

    companion object {
        private val FIGHT_INTERVAL = 50.milliseconds
        private val RECOVERY_INTERVAL = 1.seconds
    }
}
