package ru.astrainteractive.aspekt.module.jail.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class Jail(
    @SerialName("name")
    val name: String,
    @SerialName("location")
    val location: JailLocation,
)
