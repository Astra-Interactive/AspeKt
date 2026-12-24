package ru.astrainteractive.aspekt.module.gathering.usecase

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.astrainteractive.aspekt.module.gathering.api.GatheringBarDisplay
import ru.astrainteractive.aspekt.module.gathering.api.GatheringNotifier
import ru.astrainteractive.aspekt.module.gathering.api.GatheringStateRepository
import ru.astrainteractive.aspekt.module.gathering.model.GatheringNotice
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.StopGatheringResult
import ru.astrainteractive.aspekt.module.gathering.util.findGathering
import ru.astrainteractive.aspekt.module.gathering.util.withStopped
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.time.Clock

internal class StopGatheringUseCase(
    private val settingsKrate: CachedKrate<GatheringSettings?>,
    private val stateRepository: GatheringStateRepository,
    private val notifier: GatheringNotifier,
    private val barDisplay: GatheringBarDisplay,
    private val clock: Clock,
    private val mutex: Mutex
) : Logger by JUtiltLogger("AspeKt-StopGatheringUseCase") {
    private suspend fun stop(settings: GatheringSettings?): StopGatheringResult {
        val state = stateRepository.loadState().getOrElse { _ -> return StopGatheringResult.Unavailable }
        val running = state.running ?: return StopGatheringResult.NothingRunning
        val stopped = state.withStopped(now = clock.now(), isRestarted = settings?.isRestartedAfterStop == true)
        stateRepository.saveState(stopped).onFailure { t ->
            error(t) { "Gathering '${running.id.value}' is not stopped" }
            return StopGatheringResult.Unavailable
        }
        val notice = GatheringNotice.Ended(
            id = running.id,
            gathering = settings?.findGathering(running.id),
            isLate = false
        )
        notifier.send(notice)
        barDisplay.hide()
        return StopGatheringResult.Stopped(running.id)
    }

    suspend operator fun invoke(): StopGatheringResult {
        return mutex.withLock { stop(settingsKrate.cachedValue) }
    }
}
