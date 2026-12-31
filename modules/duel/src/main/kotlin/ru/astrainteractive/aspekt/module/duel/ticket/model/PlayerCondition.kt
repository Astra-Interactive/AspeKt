package ru.astrainteractive.aspekt.module.duel.ticket.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PlayerCondition(
    @SerialName("health")
    val health: Double = 0.0,
    @SerialName("food_level")
    val foodLevel: Int = 20,
    @SerialName("saturation")
    val saturation: Float = 5f,
    @SerialName("exhaustion")
    val exhaustion: Float = 0f,
    @SerialName("fire_ticks")
    val fireTicks: Int = 0
)
