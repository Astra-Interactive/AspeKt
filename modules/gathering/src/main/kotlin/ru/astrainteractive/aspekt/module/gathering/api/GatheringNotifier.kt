package ru.astrainteractive.aspekt.module.gathering.api

import ru.astrainteractive.aspekt.module.gathering.model.GatheringNotice

internal interface GatheringNotifier {
    fun hasRecipients(): Boolean

    suspend fun send(notice: GatheringNotice)
}
