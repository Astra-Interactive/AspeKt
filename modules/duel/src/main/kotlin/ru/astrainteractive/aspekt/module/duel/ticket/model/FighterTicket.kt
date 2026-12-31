package ru.astrainteractive.aspekt.module.duel.ticket.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaBounds
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation

@Serializable
internal data class FighterTicket(
    @SerialName("return_point")
    val returnPoint: DuelLocation,
    @SerialName("exit")
    val exit: DuelLocation,
    @SerialName("bounds")
    val bounds: ArenaBounds,
    @SerialName("removed_effects")
    val removedEffects: List<RemovedEffect>? = null,
    @SerialName("has_kept_effects")
    val hasKeptEffects: Boolean = false,
    @SerialName("absorption")
    val absorption: Double = 0.0,
    @SerialName("clipped_health")
    val clippedHealth: Double = 0.0,
    @SerialName("condition")
    val condition: PlayerCondition? = null,
    @SerialName("stray_items")
    val strayItems: List<StrayItem> = emptyList()
)
