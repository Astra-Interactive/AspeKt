package ru.astrainteractive.aspekt.module.gathering.model

internal data class GatheringStep(
    val state: GatheringState,
    val notices: List<GatheringNotice>
)
