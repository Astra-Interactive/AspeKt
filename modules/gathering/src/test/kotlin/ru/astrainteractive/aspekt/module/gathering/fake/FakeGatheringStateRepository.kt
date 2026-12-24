package ru.astrainteractive.aspekt.module.gathering.fake

import ru.astrainteractive.aspekt.module.gathering.api.GatheringStateRepository
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState

internal class FakeGatheringStateRepository(
    var state: GatheringState = GatheringState()
) : GatheringStateRepository {
    var isSaveFailing: Boolean = false

    override suspend fun loadState(): Result<GatheringState> {
        return Result.success(state)
    }

    override suspend fun saveState(state: GatheringState): Result<Unit> {
        if (isSaveFailing) return Result.failure(IllegalStateException("Disk is full"))
        this.state = state
        return Result.success(Unit)
    }
}
