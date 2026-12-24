package ru.astrainteractive.aspekt.module.duel.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class WinTable(
    @SerialName("wins")
    val wins: Map<String, Int> = emptyMap()
)
