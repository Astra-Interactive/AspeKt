package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.OverlapPolicy
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering

internal fun isReplacedBySchedule(running: RunningGathering, settings: GatheringSettings): Boolean {
    return !running.isScheduled && settings.overlap == OverlapPolicy.REPLACE
}
