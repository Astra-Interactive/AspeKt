package ru.astrainteractive.aspekt.module.duel.util

import ru.astrainteractive.aspekt.module.duel.arena.model.Arena
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaResolution
import ru.astrainteractive.aspekt.module.duel.arena.util.resolveArena
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal fun DuelConfiguration.findArena(): Arena? {
    return arena.resolveArena(bounds.minHeight)
        .tryCast<ArenaResolution.Ready>()
        ?.arena
}

internal fun DuelConfiguration.Finish.isLoserHealed(): Boolean {
    return shouldRestoreLoserHealth && !shouldRestoreCondition
}

internal fun DuelConfiguration.findProblems(): List<String> {
    val pointProblems = listOfNotNull(
        arena.firstCorner?.findProblems("arena.pos1"),
        arena.secondCorner?.findProblems("arena.pos2"),
        arena.firstStart?.findProblems("arena.start1"),
        arena.secondStart?.findProblems("arena.start2"),
        arena.exit?.findProblems("arena.exit")
    ).flatten()
    val countdownSeconds = 0..DuelConfiguration.Countdown.MAX_DURATION_SECONDS
    val limitSeconds = 1..DuelConfiguration.TimeLimit.MAX_DURATION_SECONDS
    val minWinSeconds = 0..DuelConfiguration.TimeLimit.MAX_DURATION_SECONDS
    val lowestHeight = DuelConfiguration.Bounds.LOWEST_MIN_HEIGHT
    val hasEmptyCommand = commands.allowed.any { command -> command.trim().removePrefix("/").isBlank() }
    return pointProblems + listOfNotNull(
        "countdown.duration_seconds must be in $countdownSeconds, it is ${countdown.durationSeconds}"
            .takeIf { countdown.durationSeconds !in countdownSeconds },
        "time_limit.duration_seconds must be in $limitSeconds, it is ${timeLimit.durationSeconds}"
            .takeIf { timeLimit.durationSeconds !in limitSeconds },
        "finish.min_win_duration_seconds must be in $minWinSeconds, it is ${finish.minWinDurationSeconds}"
            .takeIf { finish.minWinDurationSeconds !in minWinSeconds },
        "bounds.min_height must be $lowestHeight or more, it is ${bounds.minHeight}"
            .takeIf { bounds.minHeight < lowestHeight },
        "commands.allowed must not hold an entry without a command".takeIf { hasEmptyCommand }
    )
}
