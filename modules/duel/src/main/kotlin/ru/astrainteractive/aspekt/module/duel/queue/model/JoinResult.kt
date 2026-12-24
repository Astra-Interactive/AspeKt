package ru.astrainteractive.aspekt.module.duel.queue.model

internal sealed interface JoinResult {
    data class Queued(val position: Int) : JoinResult

    data class Refused(val obstacle: JoinObstacle) : JoinResult

    data object AlreadyQueued : JoinResult

    data object AlreadyFighting : JoinResult

    data object NotReady : JoinResult
}
