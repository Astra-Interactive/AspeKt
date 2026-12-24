package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringNotice

internal fun GatheringNotice.toLogDescription(): String {
    return when (this) {
        is GatheringNotice.Approaching -> "'${gathering.id.value}' starts in $timeLeft"
        is GatheringNotice.Started -> "'${gathering.id.value}' started, $timeLeft left"
        is GatheringNotice.Ended -> "'${id.value}' ended"
        is GatheringNotice.Skipped -> "'${id.value}' is skipped, '${runningId.value}' is running"

        is GatheringNotice.FinishedStartIgnored -> {
            "'${id.value}' has a finished start $finishedStart, a week or more ahead, " +
                "it is ignored: the server clock was wrong"
        }

        is GatheringNotice.ImpossibleRunningEnded -> {
            "'${id.value}' is ended, its start $startedAt is still ahead: the server clock was wrong"
        }
    }
}
