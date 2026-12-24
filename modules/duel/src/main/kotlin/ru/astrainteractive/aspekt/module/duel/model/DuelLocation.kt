package ru.astrainteractive.aspekt.module.duel.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class DuelLocation(
    @SerialName("world")
    val world: String,
    @SerialName("x")
    val x: Double,
    @SerialName("y")
    val y: Double,
    @SerialName("z")
    val z: Double,
    @SerialName("yaw")
    val yaw: Float,
    @SerialName("pitch")
    val pitch: Float
)
