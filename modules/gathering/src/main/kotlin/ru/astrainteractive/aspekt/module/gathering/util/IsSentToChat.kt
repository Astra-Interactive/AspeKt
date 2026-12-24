package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringNotice
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings

internal fun isSentToChat(notice: GatheringNotice, settings: GatheringSettings): Boolean {
    return when (notice) {
        is GatheringNotice.Approaching -> true
        is GatheringNotice.Started -> settings.isStartMessageSent
        is GatheringNotice.Ended -> settings.isEndMessageSent && !notice.isLate
        is GatheringNotice.Skipped -> false
        is GatheringNotice.FinishedStartIgnored -> false
        is GatheringNotice.ImpossibleRunningEnded -> false
    }
}
