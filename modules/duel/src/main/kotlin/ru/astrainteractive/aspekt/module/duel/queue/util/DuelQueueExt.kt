package ru.astrainteractive.aspekt.module.duel.queue.util

import ru.astrainteractive.aspekt.module.duel.queue.model.DuelQueue
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerPair

internal fun DuelQueue.withPlayer(id: PlayerId): DuelQueue = if (id in waiting) this else copy(waiting = waiting + id)

internal fun DuelQueue.withoutPlayer(id: PlayerId): DuelQueue = copy(waiting = waiting - id)

internal fun DuelQueue.findNextPair(): PlayerPair? {
    val first = waiting.firstOrNull() ?: return null
    val second = waiting.firstOrNull { id -> id != first } ?: return null
    return PlayerPair(first = first, second = second)
}
