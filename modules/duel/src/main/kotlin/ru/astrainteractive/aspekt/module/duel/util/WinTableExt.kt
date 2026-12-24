package ru.astrainteractive.aspekt.module.duel.util

import ru.astrainteractive.aspekt.module.duel.model.WinTable
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal fun WinTable.countWins(id: PlayerId): Int = wins[id.uuid.toString()] ?: 0

internal fun WinTable.withWin(id: PlayerId): WinTable {
    val countBefore = countWins(id).coerceAtMost(Int.MAX_VALUE - 1)
    return copy(wins = wins + mapOf(id.uuid.toString() to countBefore + 1))
}

internal fun WinTable.findProblems(): List<String> {
    return wins.flatMap { (key, count) ->
        listOfNotNull(
            "wins.$key must be keyed by a player uuid".takeIf { key.findUuid() == null },
            "wins.$key must not be negative, it is $count".takeIf { count < 0 }
        )
    }
}
