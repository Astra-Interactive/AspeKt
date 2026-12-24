package ru.astrainteractive.aspekt.module.antiswear.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AntiSwearStorage(
    @SerialName("playerName")
    val playerName: String,
    @SerialName("uuid")
    val uuid: String,
    @SerialName("isSwearFilterEnabled")
    val isSwearFilterEnabled: Boolean = true
)
