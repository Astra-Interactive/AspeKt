package ru.astrainteractive.aspekt.module.gathering.fake

import ru.astrainteractive.aspekt.module.gathering.api.GatheringNotifier
import ru.astrainteractive.aspekt.module.gathering.model.GatheringNotice

internal class FakeGatheringNotifier : GatheringNotifier {
    var notices: List<GatheringNotice> = emptyList()
        private set
    var hasAnyRecipient: Boolean = true

    override fun hasRecipients(): Boolean {
        return hasAnyRecipient
    }

    override suspend fun send(notice: GatheringNotice) {
        notices += notice
    }
}
