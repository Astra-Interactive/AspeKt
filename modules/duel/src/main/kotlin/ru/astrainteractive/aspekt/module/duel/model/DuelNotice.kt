package ru.astrainteractive.aspekt.module.duel.model

import ru.astrainteractive.aspekt.module.duel.queue.model.JoinObstacle
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal sealed interface DuelNotice {
    data class Countdown(val opponentId: PlayerId, val seconds: Int) : DuelNotice

    data class Victory(val opponentId: PlayerId) : DuelNotice

    data class Defeat(val opponentId: PlayerId) : DuelNotice

    data class Refused(val obstacle: JoinObstacle) : DuelNotice

    data object Started : DuelNotice

    data object Draw : DuelNotice

    data object NoResult : DuelNotice

    data object StartFailed : DuelNotice

    data object QueueClosed : DuelNotice

    data object CommandBlocked : DuelNotice
}
