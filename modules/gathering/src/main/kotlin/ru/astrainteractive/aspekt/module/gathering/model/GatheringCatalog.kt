package ru.astrainteractive.aspekt.module.gathering.model

internal data class GatheringCatalog(
    val gatherings: List<Gathering>,
    val errorById: Map<GatheringId, GatheringError>
)
