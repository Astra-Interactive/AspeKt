package ru.astrainteractive.aspekt.module.claims.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.klibs.mikro.extensions.serialization.JUuidSerializer
import java.util.UUID

@Serializable
data class ClaimPlayer(
    @Serializable(JUuidSerializer::class)
    @SerialName("uuid")
    val uuid: UUID,
    @SerialName("username")
    val username: String
)
