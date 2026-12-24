package ru.astrainteractive.aspekt.module.duel.arena.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ArenaBounds(
    @SerialName("world")
    val world: String,
    @SerialName("min_x")
    val minX: Double,
    @SerialName("min_y")
    val minY: Double,
    @SerialName("min_z")
    val minZ: Double,
    @SerialName("max_x")
    val maxX: Double,
    @SerialName("max_y")
    val maxY: Double,
    @SerialName("max_z")
    val maxZ: Double
) {
    companion object {
        const val MIN_HEIGHT = 3
    }
}
