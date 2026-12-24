package ru.astrainteractive.aspekt.module.duel.fake

import ru.astrainteractive.aspekt.module.duel.api.DuelNotifier
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class FakeDuelNotifier : DuelNotifier {
    val sent = mutableListOf<SentNotice>()

    override fun send(id: PlayerId, notice: DuelNotice) {
        sent += SentNotice(id = id, notice = notice)
    }

    data class SentNotice(
        val id: PlayerId,
        val notice: DuelNotice
    )
}
