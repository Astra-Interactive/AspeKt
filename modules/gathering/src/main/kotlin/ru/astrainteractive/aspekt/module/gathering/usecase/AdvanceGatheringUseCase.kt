package ru.astrainteractive.aspekt.module.gathering.usecase

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.astrainteractive.aspekt.module.gathering.api.GatheringBarDisplay
import ru.astrainteractive.aspekt.module.gathering.api.GatheringNotifier
import ru.astrainteractive.aspekt.module.gathering.api.GatheringStateRepository
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.util.advanceState
import ru.astrainteractive.aspekt.module.gathering.util.findGatheringBar
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import kotlin.time.Clock
import kotlin.time.Instant

internal class AdvanceGatheringUseCase(
    private val settingsKrate: CachedKrate<GatheringSettings?>,
    private val stateRepository: GatheringStateRepository,
    private val notifier: GatheringNotifier,
    private val barDisplay: GatheringBarDisplay,
    private val clock: Clock,
    private val mutex: Mutex
) {
    private suspend fun displayBar(state: GatheringState, settings: GatheringSettings, now: Instant) {
        val bar = findGatheringBar(
            state = state,
            settings = settings,
            now = now
        )
        if (bar == null) barDisplay.hide() else barDisplay.show(bar)
    }

    private suspend fun advance(settings: GatheringSettings): Result<Unit> {
        val state = stateRepository.loadState().getOrElse { t ->
            barDisplay.hide()
            return Result.failure(t)
        }
        val now = clock.now()
        val step = advanceState(
            state = state,
            settings = settings,
            now = now,
            hasRecipients = notifier.hasRecipients()
        )
        if (step.state != state) {
            stateRepository.saveState(step.state).onFailure { t ->
                displayBar(
                    state = state,
                    settings = settings,
                    now = now
                )
                return Result.failure(t)
            }
        }
        step.notices.forEach { notice -> notifier.send(notice) }
        displayBar(
            state = step.state,
            settings = settings,
            now = now
        )
        return Result.success(Unit)
    }

    suspend operator fun invoke(): Result<Unit> {
        return mutex.withLock {
            val settings = settingsKrate.cachedValue
            if (settings == null) {
                barDisplay.hide()
                Result.success(Unit)
            } else {
                advance(settings)
            }
        }
    }
}
