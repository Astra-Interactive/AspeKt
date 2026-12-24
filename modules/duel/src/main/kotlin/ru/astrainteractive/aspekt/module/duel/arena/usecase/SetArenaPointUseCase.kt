package ru.astrainteractive.aspekt.module.duel.arena.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import ru.astrainteractive.aspekt.module.duel.api.DuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaPointKind
import ru.astrainteractive.aspekt.module.duel.arena.model.SetPointResult
import ru.astrainteractive.aspekt.module.duel.arena.util.resolveArena
import ru.astrainteractive.aspekt.module.duel.arena.util.withPoint
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation
import ru.astrainteractive.aspekt.module.duel.util.findProblems
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class SetArenaPointUseCase(
    private val duelConfigurationRepository: DuelConfigurationRepository,
    private val ioDispatcher: CoroutineDispatcher
) : Logger by JUtiltLogger("AspeKt-SetArenaPointUseCase") {
    private val pointMutex = Mutex()

    private suspend fun savePoint(kind: ArenaPointKind, location: DuelLocation): SetPointResult {
        val problems = location.findProblems("arena.${kind.label}")
        if (problems.isNotEmpty()) {
            error { "Could not save the arena point ${kind.label}: ${problems.joinToString()}" }
            return SetPointResult.NotSaved
        }
        duelConfigurationRepository.reload()
        val configuration = duelConfigurationRepository.find() ?: return SetPointResult.ConfigurationUnreadable
        val points = configuration.arena.withPoint(kind, location)
        val isWritten = withContext(ioDispatcher) {
            duelConfigurationRepository.write(configuration.copy(arena = points))
        }
            .onFailure { t -> error(t) { "Could not save the arena point ${kind.label}" } }
            .isSuccess
        if (!isWritten) return SetPointResult.NotSaved
        duelConfigurationRepository.reload()
        return SetPointResult.Saved(points.resolveArena(configuration.bounds.minHeight))
    }

    suspend operator fun invoke(kind: ArenaPointKind, location: DuelLocation): SetPointResult {
        return pointMutex.withLock { savePoint(kind, location) }
    }
}
