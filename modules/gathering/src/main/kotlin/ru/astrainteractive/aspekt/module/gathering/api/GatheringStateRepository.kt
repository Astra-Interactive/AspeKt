package ru.astrainteractive.aspekt.module.gathering.api

import ru.astrainteractive.aspekt.module.gathering.model.GatheringState

internal interface GatheringStateRepository {
    suspend fun loadState(): Result<GatheringState>

    suspend fun saveState(state: GatheringState): Result<Unit>
}
