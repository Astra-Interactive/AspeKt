package ru.astrainteractive.aspekt.module.gathering.model

internal data class GatheringOverlap(
    val firstId: GatheringId,
    val secondId: GatheringId
) {
    companion object {
        const val CHECKED_WEEKS = 53
    }
}
