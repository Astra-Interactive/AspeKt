package ru.astrainteractive.aspekt.module.gathering.usecase

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.astrainteractive.aspekt.module.gathering.api.GatheringBarDisplay
import ru.astrainteractive.aspekt.module.gathering.api.GatheringNotifier
import ru.astrainteractive.aspekt.module.gathering.api.GatheringStateRepository
import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringNotice
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.GatheringState
import ru.astrainteractive.aspekt.module.gathering.model.OverlapPolicy
import ru.astrainteractive.aspekt.module.gathering.model.RunningGathering
import ru.astrainteractive.aspekt.module.gathering.model.StartGatheringResult
import ru.astrainteractive.aspekt.module.gathering.util.computeRunningEnd
import ru.astrainteractive.aspekt.module.gathering.util.findGathering
import ru.astrainteractive.aspekt.module.gathering.util.findGatheringBar
import ru.astrainteractive.aspekt.module.gathering.util.findOverlappedOccurrence
import ru.astrainteractive.aspekt.module.gathering.util.findReplacement
import ru.astrainteractive.aspekt.module.gathering.util.formatStart
import ru.astrainteractive.aspekt.module.gathering.util.planManualStart
import ru.astrainteractive.aspekt.module.gathering.util.settleState
import ru.astrainteractive.aspekt.module.gathering.util.withFinished
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

internal class StartGatheringUseCase(
    private val settingsKrate: CachedKrate<GatheringSettings?>,
    private val stateRepository: GatheringStateRepository,
    private val notifier: GatheringNotifier,
    private val barDisplay: GatheringBarDisplay,
    private val clock: Clock,
    private val mutex: Mutex
) : Logger by JUtiltLogger("AspeKt-StartGatheringUseCase") {
    private fun findRefusal(
        running: RunningGathering,
        state: GatheringState,
        settings: GatheringSettings,
        now: Instant
    ): StartGatheringResult.Overlapped? {
        if (settings.overlap != OverlapPolicy.REFUSE) return null
        val overlapped = findOverlappedOccurrence(
            running = running,
            settings = settings,
            state = state,
            now = now
        ) ?: return null
        return StartGatheringResult.Overlapped(
            name = overlapped.gathering.name,
            start = formatStart(
                occurrence = overlapped,
                settings = settings,
                now = now
            )
        )
    }

    private fun findPlannedReplacement(
        running: RunningGathering,
        state: GatheringState,
        settings: GatheringSettings,
        now: Instant
    ): StartGatheringResult.Replacement? {
        val replacement = findReplacement(
            running = running,
            state = state,
            settings = settings,
            now = now
        ) ?: return null
        return StartGatheringResult.Replacement(
            name = replacement.gathering.name,
            start = formatStart(
                occurrence = replacement,
                settings = settings,
                now = now
            )
        )
    }

    private suspend fun present(
        notices: List<GatheringNotice>,
        state: GatheringState,
        settings: GatheringSettings,
        now: Instant
    ) {
        notices.forEach { notice -> notifier.send(notice) }
        findGatheringBar(
            state = state,
            settings = settings,
            now = now
        )?.let { bar -> barDisplay.show(bar) }
    }

    private suspend fun start(
        gathering: Gathering,
        settings: GatheringSettings,
        requestedDuration: Duration?
    ): StartGatheringResult {
        val state = stateRepository.loadState().getOrElse { _ -> return StartGatheringResult.Unavailable }
        val now = clock.now()
        val settled = settleState(
            state = state,
            settings = settings,
            now = now
        )
        settled.state.running?.let { running -> return StartGatheringResult.AlreadyRunning(running.id) }

        val plan = planManualStart(
            gathering = gathering,
            requestedDuration = requestedDuration,
            settings = settings,
            state = settled.state,
            now = now
        )
        findRefusal(
            running = plan.running,
            state = settled.state,
            settings = settings,
            now = now
        )?.let { refusal -> return refusal }

        val counted = plan.countedOccurrence
        val marked = counted?.let { occurrence -> settled.state.withFinished(gathering.id, occurrence.start) }
            ?: settled.state
        val started = marked.copy(running = plan.running)
        stateRepository.saveState(started).onFailure { t ->
            error(t) { "Gathering '${gathering.id.value}' is not started" }
            return StartGatheringResult.Unavailable
        }
        val end = computeRunningEnd(
            running = plan.running,
            state = started,
            settings = settings,
            now = now
        )
        present(
            notices = settled.notices + GatheringNotice.Started(gathering, end - now),
            state = started,
            settings = settings,
            now = now
        )
        return StartGatheringResult.Started(
            name = gathering.name,
            timeLeft = end - now,
            countedStart = counted?.let { occurrence ->
                formatStart(
                    occurrence = occurrence,
                    settings = settings,
                    now = now
                )
            },
            replacement = findPlannedReplacement(
                running = plan.running,
                state = started,
                settings = settings,
                now = now
            )
        )
    }

    suspend operator fun invoke(id: GatheringId, requestedDuration: Duration?): StartGatheringResult {
        return mutex.withLock {
            val settings = settingsKrate.cachedValue ?: return@withLock StartGatheringResult.Unavailable
            val gathering = settings.findGathering(id)
            if (gathering == null) {
                StartGatheringResult.NotFound(id = id, knownIds = settings.catalog.gatherings.map(Gathering::id))
            } else {
                start(
                    gathering = gathering,
                    settings = settings,
                    requestedDuration = requestedDuration
                )
            }
        }
    }
}
