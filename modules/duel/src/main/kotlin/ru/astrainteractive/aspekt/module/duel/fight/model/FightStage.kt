package ru.astrainteractive.aspekt.module.duel.fight.model

import kotlin.time.Instant

internal sealed interface FightStage {
    data class Countdown(val endsAt: Instant, val announcedSeconds: Int?) : FightStage

    data class Active(val endsAt: Instant) : FightStage

    data class Finished(val outcome: FightOutcome) : FightStage
}
