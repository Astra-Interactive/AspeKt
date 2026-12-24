package ru.astrainteractive.aspekt.module.duel.fight.usecase

import ru.astrainteractive.aspekt.module.duel.api.DuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.api.WinRepository
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.util.finish

internal class ReloadDuelsUseCase(
    private val duelConfigurationRepository: DuelConfigurationRepository,
    private val winRepository: WinRepository,
    private val fightCache: FightCache
) {

    operator fun invoke() {
        duelConfigurationRepository.reload()
        winRepository.reload()
        val isReadable = duelConfigurationRepository.find() != null && winRepository.isReady()
        val fight = fightCache.find()
        if (isReadable || fight == null) return
        fightCache.save(fight.finish(FightOutcome.NoResult))
    }
}
