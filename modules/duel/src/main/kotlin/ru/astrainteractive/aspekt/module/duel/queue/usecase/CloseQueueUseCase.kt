package ru.astrainteractive.aspekt.module.duel.queue.usecase

import ru.astrainteractive.aspekt.module.duel.api.DuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.api.DuelNotifier
import ru.astrainteractive.aspekt.module.duel.api.WinRepository
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.duel.queue.api.QueueCache
import ru.astrainteractive.aspekt.module.duel.util.findArena

internal class CloseQueueUseCase(
    private val duelConfigurationRepository: DuelConfigurationRepository,
    private val winRepository: WinRepository,
    private val queueCache: QueueCache,
    private val duelNotifier: DuelNotifier
) {

    operator fun invoke() {
        val waiting = queueCache.queue.waiting
        if (waiting.isEmpty()) return
        if (duelConfigurationRepository.find()?.findArena() != null && winRepository.isReady()) return
        queueCache.clear()
        waiting.forEach { id -> duelNotifier.send(id, DuelNotice.QueueClosed) }
    }
}
