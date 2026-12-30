package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import kotlin.time.Duration

internal fun GatheringSettings.findGathering(id: GatheringId): Gathering? {
    return catalog.gatherings.firstOrNull { gathering -> gathering.id == id }
}

internal fun GatheringSettings.isLate(lateness: Duration): Boolean = lateness > missedAfter + tickInterval
