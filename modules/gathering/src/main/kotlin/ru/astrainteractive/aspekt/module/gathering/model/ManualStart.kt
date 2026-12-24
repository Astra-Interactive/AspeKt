package ru.astrainteractive.aspekt.module.gathering.model

internal data class ManualStart(
    val running: RunningGathering,
    val countedOccurrence: GatheringOccurrence?
)
