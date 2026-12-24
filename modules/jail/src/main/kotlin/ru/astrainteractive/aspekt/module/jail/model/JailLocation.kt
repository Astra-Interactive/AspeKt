package ru.astrainteractive.aspekt.module.jail.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class JailLocation(
    @SerialName("world")
    val world: String,
    @SerialName("x")
    val x: Double,
    @SerialName("y")
    val y: Double,
    @SerialName("z")
    val z: Double
)
