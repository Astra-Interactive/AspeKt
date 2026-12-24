package ru.astrainteractive.aspekt.module.moneydrop.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
internal data class MoneyDropLocation(
    @SerialName("x")
    val x: Int,
    @SerialName("y")
    val y: Int,
    @SerialName("z")
    val z: Int,
    @SerialName("world")
    val world: String,
    @SerialName("additionalConstraint")
    val additionalConstraint: String? = null,
    @Serializable(InstantSerializer::class)
    @SerialName("instant")
    val instant: Instant
)
