package ru.astrainteractive.aspekt.module.gathering.model

import java.time.ZoneId
import kotlin.time.Instant

internal data class GatheringOccurrence(
    val gathering: Gathering,
    val start: Instant,
    val timeZone: ZoneId
)
