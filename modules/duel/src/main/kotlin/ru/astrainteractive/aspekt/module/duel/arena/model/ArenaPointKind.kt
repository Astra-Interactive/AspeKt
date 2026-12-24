package ru.astrainteractive.aspekt.module.duel.arena.model

internal enum class ArenaPointKind(val label: String) {
    FIRST_CORNER("pos1"),
    SECOND_CORNER("pos2"),
    FIRST_START("start1"),
    SECOND_START("start2"),
    EXIT("exit")
}
