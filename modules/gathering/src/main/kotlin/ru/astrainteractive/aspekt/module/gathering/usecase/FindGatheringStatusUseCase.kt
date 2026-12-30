package ru.astrainteractive.aspekt.module.gathering.usecase

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.astrainteractive.aspekt.module.gathering.api.GatheringStateRepository
import ru.astrainteractive.aspekt.module.gathering.model.GatheringOccurrence
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.GatheringStatus
import ru.astrainteractive.aspekt.module.gathering.util.computeRunningEnd
import ru.astrainteractive.aspekt.module.gathering.util.findGathering
import ru.astrainteractive.aspekt.module.gathering.util.findNextOccurrence
import ru.astrainteractive.aspekt.module.gathering.util.formatStart
import ru.astrainteractive.aspekt.module.gathering.util.settleState
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import kotlin.time.Clock
import kotlin.time.Instant

internal class FindGatheringStatusUseCase(
    private val settingsKrate: CachedKrate<GatheringSettings?>,
    private val stateRepository: GatheringStateRepository,
    private val clock: Clock,
    private val mutex: Mutex
) {
    private fun findCurrent(
        state: GatheringState,
        settings: GatheringSettings,
        now: Instant
    ): GatheringStatus.Current? {
        val running = state.running ?: return null
        val name = settings.findGathering(running.id)?.name ?: LocalizedText.shared(running.id.value)
        val end = computeRunningEnd(
            running = running,
            state = state,
            settings = settings,
            now = now
        )
        return GatheringStatus.Current(name = name, timeLeft = end - now)
    }

    private fun findNext(state: GatheringState, settings: GatheringSettings, now: Instant): GatheringStatus.Next? {
        val occurrence = settings.catalog.gatherings
            .mapNotNull { gathering ->
                findNextOccurrence(
                    gathering = gathering,
                    state = state,
                    settings = settings,
                    now = now
                )
            }
            .minByOrNull(GatheringOccurrence::start)
            ?: return null
        return GatheringStatus.Next(
            name = occurrence.gathering.name,
            start = formatStart(
                occurrence = occurrence,
                settings = settings,
                now = now
            ),
            timeZone = occurrence.timeZone,
            timeLeft = occurrence.start - now
        )
    }

    private suspend fun loadStatus(settings: GatheringSettings): GatheringStatus {
        val state = stateRepository.loadState().getOrElse { _ -> return GatheringStatus.Unavailable }
        val now = clock.now()
        val settled = settleState(
            state = state,
            settings = settings,
            now = now
        ).state
        return GatheringStatus.Known(
            current = findCurrent(
                state = settled,
                settings = settings,
                now = now
            ),
            next = findNext(
                state = settled,
                settings = settings,
                now = now
            )
        )
    }

    suspend operator fun invoke(): GatheringStatus {
        return mutex.withLock {
            val settings = settingsKrate.cachedValue ?: return@withLock GatheringStatus.Unavailable
            loadStatus(settings)
        }
    }
}
