package ru.astrainteractive.aspekt.module.duel.queue.api

import ru.astrainteractive.aspekt.module.duel.queue.model.DuelQueue
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal interface QueueCache {
    val queue: DuelQueue

    fun add(id: PlayerId)

    fun remove(id: PlayerId)

    fun clear()
}
