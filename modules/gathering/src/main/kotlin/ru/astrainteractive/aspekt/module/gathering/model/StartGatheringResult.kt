package ru.astrainteractive.aspekt.module.gathering.model

import ru.astrainteractive.astralibs.localization.text.LocalizedText
import kotlin.time.Duration

internal sealed interface StartGatheringResult {
    data class Started(
        val name: LocalizedText,
        val timeLeft: Duration,
        val countedStart: String?,
        val replacement: Replacement?
    ) : StartGatheringResult

    data class AlreadyRunning(val id: GatheringId) : StartGatheringResult

    data class NotFound(
        val id: GatheringId,
        val knownIds: List<GatheringId>
    ) : StartGatheringResult

    data class Overlapped(
        val name: LocalizedText,
        val start: String
    ) : StartGatheringResult

    data class Replacement(
        val name: LocalizedText,
        val start: String
    )

    data object Unavailable : StartGatheringResult
}
