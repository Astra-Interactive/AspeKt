package ru.astrainteractive.aspekt.module.duel.service

import ru.astrainteractive.aspekt.module.duel.fight.usecase.AdvanceFightUseCase
import ru.astrainteractive.aspekt.module.duel.fight.usecase.EndFightUseCase
import ru.astrainteractive.aspekt.module.duel.fight.usecase.HoldFightersUseCase
import ru.astrainteractive.aspekt.module.duel.fight.usecase.StartFightUseCase
import ru.astrainteractive.aspekt.module.duel.queue.usecase.CloseQueueUseCase
import ru.astrainteractive.aspekt.module.duel.queue.usecase.SelectNextPairUseCase
import ru.astrainteractive.astralibs.service.ServiceTask

internal class FightServiceTask(
    private val holdFightersUseCase: HoldFightersUseCase,
    private val advanceFightUseCase: AdvanceFightUseCase,
    private val endFightUseCase: EndFightUseCase,
    private val closeQueueUseCase: CloseQueueUseCase,
    private val selectNextPairUseCase: SelectNextPairUseCase,
    private val startFightUseCase: StartFightUseCase
) : ServiceTask {
    override suspend fun execute() {
        holdFightersUseCase.invoke()
        advanceFightUseCase.invoke()
        endFightUseCase.invoke()
        closeQueueUseCase.invoke()
        selectNextPairUseCase.invoke()?.let(startFightUseCase::invoke)
    }
}
