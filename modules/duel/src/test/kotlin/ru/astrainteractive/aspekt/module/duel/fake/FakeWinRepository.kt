package ru.astrainteractive.aspekt.module.duel.fake

import ru.astrainteractive.aspekt.module.duel.api.WinRepository
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal class FakeWinRepository : WinRepository {
    val wins = mutableListOf<PlayerId>()

    override fun isReady(): Boolean = true

    override fun findWins(id: PlayerId): Int? = wins.count { win -> win == id }

    override fun addWin(id: PlayerId): Result<Unit> {
        wins += id
        return Result.success(Unit)
    }

    override fun reload() = Unit
}
