package ru.astrainteractive.aspekt.module.duel.queue.memory

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import ru.astrainteractive.aspekt.module.duel.queue.api.QueueCache
import ru.astrainteractive.aspekt.module.duel.queue.model.DuelQueue
import ru.astrainteractive.aspekt.module.duel.queue.util.withPlayer
import ru.astrainteractive.aspekt.module.duel.queue.util.withoutPlayer
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class InMemoryQueueCache : QueueCache {
    private val queueState = MutableStateFlow(DuelQueue(waiting = emptyList()))

    override val queue: DuelQueue
        get() = queueState.value

    override fun add(id: PlayerId) {
        queueState.update { queue -> queue.withPlayer(id) }
    }

    override fun remove(id: PlayerId) {
        queueState.update { queue -> queue.withoutPlayer(id) }
    }

    override fun clear() {
        queueState.value = DuelQueue(waiting = emptyList())
    }
}
