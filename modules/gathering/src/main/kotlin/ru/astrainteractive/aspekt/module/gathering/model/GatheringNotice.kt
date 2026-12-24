package ru.astrainteractive.aspekt.module.gathering.model

import kotlin.time.Duration
import kotlin.time.Instant

internal sealed interface GatheringNotice {
    data class Approaching(
        val gathering: Gathering,
        val timeLeft: Duration
    ) : GatheringNotice

    data class Started(
        val gathering: Gathering,
        val timeLeft: Duration
    ) : GatheringNotice

    data class Ended(
        val id: GatheringId,
        val gathering: Gathering?,
        val isLate: Boolean
    ) : GatheringNotice

    data class Skipped(
        val id: GatheringId,
        val runningId: GatheringId
    ) : GatheringNotice

    data class FinishedStartIgnored(
        val id: GatheringId,
        val finishedStart: Instant
    ) : GatheringNotice

    data class ImpossibleRunningEnded(
        val id: GatheringId,
        val startedAt: Instant
    ) : GatheringNotice
}
