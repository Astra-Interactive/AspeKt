package ru.astrainteractive.aspekt.module.street.model

internal data class StreetPosition(
    val worldName: String,
    val x: Double,
    val y: Double,
    val z: Double,
    val yaw: Float,
    val pitch: Float
)
