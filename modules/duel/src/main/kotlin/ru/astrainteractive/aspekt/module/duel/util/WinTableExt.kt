package ru.astrainteractive.aspekt.module.duel.util

import ru.astrainteractive.aspekt.module.duel.model.WinTable
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal fun WinTable.countWins(id: PlayerId): Int = wins[id.uuid.toString()] ?: 0

internal fun WinTable.withWin(id: PlayerId): WinTable {
    return copy(wins = wins + mapOf(id.uuid.toString() to countWins(id) + 1))
}
