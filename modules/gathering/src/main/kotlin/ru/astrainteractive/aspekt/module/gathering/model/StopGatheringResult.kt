package ru.astrainteractive.aspekt.module.gathering.model

internal sealed interface StopGatheringResult {
    data class Stopped(val id: GatheringId) : StopGatheringResult

    data object NothingRunning : StopGatheringResult

    data object Unavailable : StopGatheringResult
}
