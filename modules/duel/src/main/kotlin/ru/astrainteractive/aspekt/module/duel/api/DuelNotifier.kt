package ru.astrainteractive.aspekt.module.duel.api

import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal interface DuelNotifier {
    fun send(id: PlayerId, notice: DuelNotice)
}
