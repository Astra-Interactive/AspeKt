package ru.astrainteractive.aspekt.module.duel.fight.model

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal sealed interface FightOutcome {
    data class Victory(val winner: PlayerId, val loser: PlayerId) : FightOutcome

    data object Draw : FightOutcome

    data object NoResult : FightOutcome
}
