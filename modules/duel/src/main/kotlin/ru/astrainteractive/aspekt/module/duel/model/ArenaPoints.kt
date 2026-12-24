package ru.astrainteractive.aspekt.module.duel.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ArenaPoints(
    @SerialName("pos1")
    val firstCorner: DuelLocation? = null,
    @SerialName("pos2")
    val secondCorner: DuelLocation? = null,
    @SerialName("start1")
    val firstStart: DuelLocation? = null,
    @SerialName("start2")
    val secondStart: DuelLocation? = null,
    @SerialName("exit")
    val exit: DuelLocation? = null
)
