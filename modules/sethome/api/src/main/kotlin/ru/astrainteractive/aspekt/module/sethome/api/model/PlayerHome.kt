package ru.astrainteractive.aspekt.module.sethome.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.astralibs.server.location.KLocation

@Serializable
internal data class PlayerHome(
    @SerialName("name")
    val name: String,
    @SerialName("location")
    val location: KLocation
)
