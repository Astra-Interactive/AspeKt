package ru.astrainteractive.aspekt.module.economy.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class EconomyPlayer(
    @SerialName("name")
    val name: String,
    @SerialName("uuid")
    val uuid: String
)
