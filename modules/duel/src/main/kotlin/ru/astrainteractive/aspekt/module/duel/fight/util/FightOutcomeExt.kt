package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal fun FightOutcome.findLoserId(): PlayerId? = tryCast<FightOutcome.Victory>()?.loser

internal fun FightOutcome.selectNotice(id: PlayerId): DuelNotice {
    return when (this) {
        is FightOutcome.Victory -> if (winner == id) DuelNotice.Victory(loser) else DuelNotice.Defeat(winner)
        FightOutcome.Draw -> DuelNotice.Draw
        FightOutcome.NoResult -> DuelNotice.NoResult
    }
}
