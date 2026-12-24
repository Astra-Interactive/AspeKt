package ru.astrainteractive.aspekt.module.duel.arena.model

internal sealed interface SetPointResult {
    data class Saved(val resolution: ArenaResolution) : SetPointResult

    data object ConfigurationUnreadable : SetPointResult

    data object NotSaved : SetPointResult
}
