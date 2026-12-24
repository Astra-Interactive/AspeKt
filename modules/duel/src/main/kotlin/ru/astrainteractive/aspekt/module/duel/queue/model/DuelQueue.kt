package ru.astrainteractive.aspekt.module.duel.queue.model

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal data class DuelQueue(val waiting: List<PlayerId>) {
    init {
        require(waiting.distinct().size == waiting.size) { "A player waits in the queue once" }
    }
}
