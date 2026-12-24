package ru.astrainteractive.aspekt.module.duel.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
internal data class WinTable(
    @SerialName("wins")
    val wins: Map<String, Int> = emptyMap()
) {
    init {
        require(wins.values.none { count -> count < 0 }) { "wins must not be negative" }
        require(wins.keys.all { key -> UUID.fromString(key).toString() == key }) { "wins must be keyed by player uuid" }
    }
}
