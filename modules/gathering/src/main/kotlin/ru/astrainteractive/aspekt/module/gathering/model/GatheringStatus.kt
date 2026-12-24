package ru.astrainteractive.aspekt.module.gathering.model

import ru.astrainteractive.astralibs.localization.text.LocalizedText
import java.time.ZoneId
import kotlin.time.Duration

internal sealed interface GatheringStatus {
    data class Known(
        val current: Current?,
        val next: Next?
    ) : GatheringStatus

    data class Current(
        val name: LocalizedText,
        val timeLeft: Duration
    )

    data class Next(
        val name: LocalizedText,
        val start: String,
        val timeZone: ZoneId,
        val timeLeft: Duration
    )

    data object Unavailable : GatheringStatus
}
