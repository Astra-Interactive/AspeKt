package ru.astrainteractive.aspekt.module.duel.api

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal interface WinRepository {
    fun isReady(): Boolean

    fun findWins(id: PlayerId): Int?

    fun addWin(id: PlayerId): Result<Unit>

    fun reload()
}
