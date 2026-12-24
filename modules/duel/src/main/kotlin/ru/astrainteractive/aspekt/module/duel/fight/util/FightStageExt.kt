package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal fun FightStage.isOver(): Boolean = this is FightStage.Finished

internal fun FightStage.findOutcome(): FightOutcome? = tryCast<FightStage.Finished>()?.outcome

internal fun FightStage.findNotice(opponentId: PlayerId): DuelNotice? {
    return when (this) {
        is FightStage.Countdown -> announcedSeconds?.let { seconds ->
            DuelNotice.Countdown(opponentId = opponentId, seconds = seconds)
        }

        is FightStage.Active -> DuelNotice.Started
        is FightStage.Finished -> null
    }
}
